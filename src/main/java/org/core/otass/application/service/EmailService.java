package org.core.otass.application.service;

import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.core.otass.application.dto.EmailRequestDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.application.util.DatosEmpresa;
import org.core.otass.domain.exception.EmailException;
import org.core.otass.infrastructure.persistence.entity.EpsEntity;
import org.core.otass.infrastructure.persistence.entity.HistorialEnvioCorreo;
import org.core.otass.infrastructure.persistence.repository.JpaEpsRepository;
import org.core.otass.infrastructure.persistence.repository.JpaHistorialEnvioCorreoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamSource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import com.fasterxml.jackson.databind.ObjectMapper;

import brevo.ApiClient;
import brevo.Configuration;
import brevo.auth.ApiKeyAuth;
import brevoApi.TransactionalEmailsApi;
import brevoModel.CreateSmtpEmail;
import brevoModel.SendSmtpEmail;
import brevoModel.SendSmtpEmailCc;
import brevoModel.SendSmtpEmailSender;
import brevoModel.SendSmtpEmailTo;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.util.ByteArrayDataSource;
import javassist.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final PlantillaCorreoService plantillaCorreoService;

    @Autowired
    private SpringTemplateEngine templateEngine;
    private final JpaEpsRepository jpaEpsRepository;
    private final EpsService epsService;

    private final ObjectMapper objectMapper;
    private final JpaHistorialEnvioCorreoRepository historialEnvioCorreoRepository;

    @Value("${brevo.api.key}")
    private String brevoKey;

    @Value("${brevo.es.envio}")
    private boolean brevoActivo;

    public String enviarcodigoverificacion(String email, String codigo, Integer epsId, String nombre) {
        try {
            EpsEntity eps = jpaEpsRepository.findById(epsId)
                    .orElseThrow(() -> new NotFoundException("EPS no encontrada"));

            DatosEmpresa datos = Constantes.EMPRESAS.getOrDefault(epsId, new DatosEmpresa("#FFFFFF", ""));
            String color = datos.getColor();
            String empresaNombre = eps.getNombre();

            String base64Image = epsService.recuperarArchivoBase64(eps.getLogo()).getArchivoBase64();

            Context context = new Context();
            context.setVariable(Constantes.NOMBRE_USUARIO, nombre);
            context.setVariable(Constantes.COLOR, color);
            context.setVariable(Constantes.EMPRESA_NOMBRE, empresaNombre);
            context.setVariable(Constantes.CODIGO_CHARS,
                    codigo.chars().mapToObj(c -> String.valueOf((char) c)).toList());
            context.setVariable(Constantes.EMPRESA_ICON, base64Image != null && !base64Image.isBlank()
                    ? "data:image/png;base64," + base64Image
                    : "");

            String htmlContent = templateEngine.process("codigo-verificacion", context);
            String asunto = "Código de Verificación";

            if (brevoActivo) {
                enviarConBrevo(List.of(email), null, asunto, htmlContent);
            } else {
                enviarCodigoVerificacionConSpring(email, asunto, htmlContent, base64Image);
            }

            return Constantes.CORREO_ENVIADO;
        } catch (Exception e) {
            throw new EmailException(Constantes.CORREO_NO_ENVIADO + e.getMessage(), e);
        }
    }

    private void enviarCodigoVerificacionConSpring(String email, String asunto, String htmlContent, String base64Image)
            throws EmailException {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, Constantes.UTF_8);

            helper.setTo(email);
            helper.setSubject(asunto);
            helper.setText(htmlContent, true);

            if (base64Image != null && !base64Image.isBlank()) {
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                ByteArrayDataSource imageDataSource = new ByteArrayDataSource(imageBytes, Constantes.IMAGE_PNG);
                helper.addInline(Constantes.EMPRESA_ICON, imageDataSource);
            }

            mailSender.send(message);
        } catch (MessagingException ex) {
            throw new EmailException(Constantes.ERROR_ENVIO_CORREO_SPRING, ex);
        }
    }

    public String enviarcorreoRegistro(String correo, String nombre, String nombreUsuario, String contrasenia,
            String urlValidacion, String empresaNombre, String colorEmpresa, String empresaImagen) {
        try {
            Context context = new Context();
            context.setVariable(Constantes.EMPRESA_IMAGEN, empresaImagen);
            context.setVariable(Constantes.COLOR, colorEmpresa);
            context.setVariable(Constantes.NOMBRE, nombre);
            context.setVariable(Constantes.NOMBRE_USUARIO, nombreUsuario);
            context.setVariable("contrasenia", contrasenia);
            context.setVariable(Constantes.EMPRESA_NOMBRE, empresaNombre);
            context.setVariable("urlValidacion", urlValidacion);

            String htmlContent = templateEngine.process("registro-Usuario", context);
            String asunto = "Registro de Usuario " + empresaNombre;

            if (brevoActivo) {

                enviarConBrevo(
                        List.of(correo),
                        null,
                        asunto,
                        htmlContent);
            } else {

                enviarRegistroConSpring(correo, asunto, htmlContent, empresaImagen);
            }

            return Constantes.CORREO_ENVIADO;
        } catch (Exception e) {
            throw new EmailException(Constantes.CORREO_NO_ENVIADO + e.getMessage(), e);
        }
    }

    private void enviarRegistroConSpring(String correo, String asunto, String htmlContent, String empresaImagen)
            throws EmailException {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, Constantes.UTF_8);

            helper.setTo(correo);
            helper.setSubject(asunto);
            helper.setText(htmlContent, true);

            if (empresaImagen != null && empresaImagen.startsWith("data:image/")) {
                String base64Image = empresaImagen.split(",")[1];
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                ByteArrayDataSource imageDataSource = new ByteArrayDataSource(imageBytes, Constantes.IMAGE_PNG);
                helper.addInline(Constantes.EMPRESA_IMAGEN, imageDataSource);
            }

            mailSender.send(message);
        } catch (MessagingException ex) {
            throw new EmailException(Constantes.ERROR_ENVIO_CORREO_SPRING, ex);
        }
    }

    @Async
    public void enviarCorreo(EmailRequestDTO dto) {
        String asunto = dto.getAsuntoPersonalizado() != null
                ? dto.getAsuntoPersonalizado()
                : obtenerAsunto(dto);
        String cuerpo = procesarCuerpoCorreo(dto);
        boolean exitoso = false;
        String detalleError = null;

        try {
            if (brevoActivo) {
                enviarConBrevo(dto.getTo(), dto.getCc(), asunto, cuerpo);
            } else {
                enviarConMailSender(dto, asunto, cuerpo);
            }
            exitoso = true;
        } catch (Exception ex) {
            detalleError = ex.getMessage();
            exitoso = false;
        }

        guardarLogEnvioCorreo(dto, asunto, exitoso, detalleError);
    }

    private String obtenerAsunto(EmailRequestDTO dto) {
        return plantillaCorreoService.obtenerAsuntoPlantilla(dto.getCodigoPlantilla(), dto.getEpsId());
    }

    private String procesarCuerpoCorreo(EmailRequestDTO dto) {
        return plantillaCorreoService.procesarPlantilla(dto.getCodigoPlantilla(), dto.getEpsId(),
                dto.getVariablesPlantilla());
    }

    private void enviarConMailSender(EmailRequestDTO dto, String asunto, String cuerpo) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, Constantes.UTF_8);

        helper.setTo(dto.getTo().toArray(new String[0]));
        if (dto.getCc() != null && !dto.getCc().isEmpty()) {
            helper.setCc(dto.getCc().toArray(new String[0]));
        }
        helper.setSubject(asunto);
        helper.setText(cuerpo, true);

        agregarAdjuntosSiExisten(dto, helper);
        mailSender.send(message);
    }

    private void agregarAdjuntosSiExisten(EmailRequestDTO dto, MimeMessageHelper helper) throws MessagingException {
        if (dto.getAdjuntos() != null) {
            for (MultipartFile file : dto.getAdjuntos()) {
                if (file != null && !file.isEmpty()) {
                    helper.addAttachment(
                            Objects.requireNonNull(file.getOriginalFilename()),
                            (InputStreamSource) file::getInputStream);
                }
            }
        }
    }

    private void guardarLogEnvioCorreo(EmailRequestDTO dto, String asunto, boolean exitoso, String detalleError) {
        HistorialEnvioCorreo objLog = new HistorialEnvioCorreo();
        objLog.setEpsId(dto.getEpsId());
        objLog.setCodigoPlantilla(dto.getCodigoPlantilla());
        objLog.setDestinatarios(String.join(",", dto.getTo()));
        objLog.setAsunto(asunto);
        objLog.setEstatus(exitoso ? "SENT" : "FAILED");
        objLog.setDetalleError(detalleError);
        objLog.setFechaEnvio(LocalDateTime.now());
        objLog.setVariablesJson(serializarVariables(dto.getVariablesPlantilla()));

        try {
            historialEnvioCorreoRepository.save(objLog);
        } catch (Exception ex) {
            log.error("No se pudo guardar el log del correo: {}", ex.getMessage(), ex);
        }
    }

    private String serializarVariables(Map<String, Object> variables) {
        try {
            return objectMapper.writeValueAsString(variables != null ? variables : new HashMap<>());
        } catch (Exception ex) {
            return "{\"error\":\"No se pudo serializar\"}";
        }
    }

    public String enviarcontraseniacorreo(String email, String codigo, String nombre, String usuario, Integer epsId) {
        try {
            EpsEntity eps = jpaEpsRepository.findById(epsId)
                    .orElseThrow(() -> new NotFoundException("EPS no encontrada"));

            DatosEmpresa datos = Constantes.EMPRESAS.getOrDefault(epsId, new DatosEmpresa("#FFFFFF", ""));
            String color = datos.getColor();

            String base64Image = epsService.recuperarArchivoBase64(eps.getLogo()).getArchivoBase64();

            Context context = new Context();
            context.setVariable(Constantes.COLOR, color);
            context.setVariable(Constantes.NOMBRE, nombre);
            context.setVariable(Constantes.NOMBRE_USUARIO, usuario);
            context.setVariable("contraseniaTemporal", codigo);
            context.setVariable(Constantes.EMPRESA_NOMBRE, eps.getNombre());
            context.setVariable(Constantes.EMPRESA_ICON,
                    base64Image != null && !base64Image.isBlank() ? base64Image : "");

            String htmlContent = templateEngine.process("enviar-contrasenia", context);
            String asunto = "Actualización Contraseña";

            if (brevoActivo) {
                enviarConBrevo(
                        List.of(email),
                        null,
                        asunto,
                        htmlContent);
            } else {
                enviarCorreoContraseniaConSpring(email, asunto, htmlContent, base64Image);
            }

            return Constantes.CORREO_ENVIADO;
        } catch (Exception e) {
            throw new EmailException(Constantes.CORREO_NO_ENVIADO + e.getMessage(), e);
        }
    }

    private void enviarCorreoContraseniaConSpring(
            String email, String asunto, String htmlContent, String base64Image) throws EmailException {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, Constantes.UTF_8);

            helper.setTo(email);
            helper.setSubject(asunto);
            helper.setText(htmlContent, true);

            if (base64Image != null && !base64Image.isBlank()) {
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                ByteArrayDataSource imageDataSource = new ByteArrayDataSource(imageBytes, Constantes.IMAGE_PNG);
                helper.addInline(Constantes.EMPRESA_ICON, imageDataSource);
            }

            mailSender.send(message);

        } catch (MessagingException ex) {
            throw new EmailException(Constantes.ERROR_ENVIO_CORREO_SPRING, ex);
        }
    }

    // Editar usuario
    public String enviarcorreoEditar(String correo, String nombre, String nombreUsuario, String urlValidacion,
            String empresaNombre, String colorEmpresa, String empresaImagen) {
        try {
            Context context = new Context();
            context.setVariable(Constantes.EMPRESA_IMAGEN, empresaImagen);
            context.setVariable(Constantes.COLOR, colorEmpresa);
            context.setVariable(Constantes.NOMBRE, nombre);
            context.setVariable(Constantes.NOMBRE_USUARIO, nombreUsuario);
            context.setVariable(Constantes.EMPRESA_NOMBRE, empresaNombre);
            context.setVariable("urlValidacion", urlValidacion);

            String htmlContent = templateEngine.process("editar-usuario", context);
            String asunto = "Actualización de Usuario " + empresaNombre;

            if (brevoActivo) {
                enviarConBrevo(List.of(correo), null, asunto, htmlContent);
            } else {
                enviarCorreoEditarConSpring(correo, asunto, htmlContent, empresaImagen);
            }

            return Constantes.CORREO_ENVIADO;

        } catch (Exception e) {
            throw new EmailException(Constantes.CORREO_NO_ENVIADO + e.getMessage(), e);
        }
    }

    private void enviarCorreoEditarConSpring(String correo, String asunto, String htmlContent, String empresaImagen)
            throws EmailException {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, Constantes.UTF_8);

            helper.setTo(correo);
            helper.setSubject(asunto);
            helper.setText(htmlContent, true);

            if (empresaImagen != null && empresaImagen.startsWith("data:image/")) {
                String base64Image = empresaImagen.split(",")[1];
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                ByteArrayDataSource imageDataSource = new ByteArrayDataSource(imageBytes, Constantes.IMAGE_PNG);
                helper.addInline(Constantes.EMPRESA_IMAGEN, imageDataSource);
            }

            mailSender.send(message);
        } catch (MessagingException ex) {
            throw new EmailException(Constantes.ERROR_ENVIO_CORREO_SPRING, ex);
        }
    }

    private void enviarConBrevo(List<String> to, List<String> cc, String asunto, String cuerpoHtml) {
        ApiClient defaultClient = Configuration.getDefaultApiClient();
        ApiKeyAuth apiKey = (ApiKeyAuth) defaultClient.getAuthentication("api-key");
        apiKey.setApiKey(brevoKey);

        TransactionalEmailsApi apiInstance = new TransactionalEmailsApi();

        SendSmtpEmail sendSmtpEmail = new SendSmtpEmail();
        sendSmtpEmail.setSubject(asunto);
        sendSmtpEmail.setHtmlContent(cuerpoHtml);
        sendSmtpEmail
                .setSender(new SendSmtpEmailSender().email("diaz@aguasdelimanorte.com").name("Aguas de Lima Norte"));

        List<SendSmtpEmailTo> listaTo = to.stream()
                .map(email -> new SendSmtpEmailTo().email(email).name("Destinatario"))
                .toList();

        sendSmtpEmail.setTo(listaTo);

        if (cc != null && !cc.isEmpty()) {
            List<SendSmtpEmailCc> listaCc = cc.stream()
                    .map(email -> new SendSmtpEmailCc().email(email).name("CC"))
                    .toList();
            sendSmtpEmail.setCc(listaCc);
        }

        try {
            CreateSmtpEmail result = apiInstance.sendTransacEmail(sendSmtpEmail);
            log.info("Correo envido por Brevo correctamente. ID: " + result.getMessageId());
        } catch (Exception e) {
            throw new EmailException("Error al enviar correo por Brevo", e);
        }
    }

}
