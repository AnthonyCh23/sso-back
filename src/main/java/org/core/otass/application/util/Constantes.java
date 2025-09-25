package org.core.otass.application.util;

import java.util.Map;

public class Constantes {

    private Constantes() {

    }

    public static final String ORDEN_TRABAJO_CREACION = "CREACION";
    public static final String ORDEN_TRABAJO_ANULACION = "ANULACION";
    public static final String RESPUESTA_SIN_CONTENIDO = "SIN_CONTENIDO";
    public static final Integer ID_ESTADO_REGISTRADO = 1;
    public static final Integer ID_ESTADO_ASIGNADO = 2;
    public static final Integer ID_ESTADO_CANCELADO_SEDAPAR = 4;
    public static final Integer ID_ESTADO_CANCELADO_ALN = 17;
    public static final Integer ID_ESTADO_FINALIZADO_SEDAPAR = 6;
    public static final Integer ID_ESTADO_FINALIZADO_ALN = 19;
    public static final Integer ID_ESTADO_CIERRE_SEDAPAR = 7;
    public static final Integer ID_ESTADO_CIERRE_ALN = 20;
    public static final Integer ID_EPS_SEDAPAR = 2;
    public static final Integer ID_EPS_ALN = 3;
    public static final Integer ID_TIPO_ORDEN_MANTENIMIENTO_SEDAPAR = 3;
    public static final Integer ID_TIPO_ORDEN_MANTENIMIENTO_ALN = 279;
    public static final Integer ID_PRIORIDAD_NORMAL_SEDAPAR = 245;
    public static final Integer ID_PRIORIDAD_NORMAL_ALN = 248;
    public static final Integer TIPO_MENSAJE_ORDEN_TRABAJO = 173;
    public static final String MENSAJE_WHATSAPP_NO_ENVIADO = "No se pudo enviar el mensaje de WhatsApp: {}";
    public static final String MENSAJE_CORREO_NO_ENVIADO = "No se pudo enviar el correo de notificación para la orden {}: {}";
    public static final Integer ID_ESTADO_ACTIVADO_SEDAPAR = 9;
    public static final Integer ID_ESTADO_ACTIVADO_ALN = 22;
    public static final String SEPARADOR_COMA = ",";


    public static final Map<Integer, DatosEmpresa> EMPRESAS = Map.of(
        2, new DatosEmpresa("#00ABBD","sedapar-logo"),
        3, new DatosEmpresa("#0D6EFD", "aln-logo")
    );


    // === Identificadores generales ===
    public static final String IDENTIFICADOR_MODULO = "10";
    public static final String IDENTIFICADOR_ACCION = "9";

    // === Códigos de módulos ===
    public static final String MODULO_PARAMETROSEPS = "0001";
    public static final String MODULO_MONITOREO = "0002";
    public static final String MODULO_GESTIONCUADRILLAS = "0003";
    public static final String MODULO_INCIDENCIAS = "0004";
    public static final String MODULO_ORDENESTRABAJO = "0005";
    public static final String MODULO_GEORREFERENCIA = "0006";
    public static final String MODULO_ASIGNACION = "0007";
    public static final String MODULO_REASIGNACION = "0008";
    public static final String MODULO_GESTIONALARMAS = "0009";
    public static final String MODULO_AUDITORIA = "0010";
    public static final String MODULO_FORMULARIOS = "0011";
    public static final String MODULO_CIERREMANUAL = "0012";
    public static final String MODULO_GESTIONPERSONAL = "0013";
    public static final String MODULO_SEGURIDAD = "0014";
    public static final String MODULO_TIPOSERVICIO="0015";
    public static final String MODULO_MANTENIMIENTO = "0016";
    public static final String MODULO_MANTENEDOR = "0017";
    public static final String MODULO_PARAMETRIZACION_COLORES = "0018";
    public static final String MODULO_CATASTROTECNICO = "0019";
    public static final String MODULO_ALMACEN_ITINERANTE = "0020";


    // === Códigos de acciones ===
    public static final String ACCION_CONFIGURACION = "0001";
    public static final String ACCION_CREACION = "0002";
    public static final String ACCION_ACTUALIZACION = "0003";
    public static final String ACCION_ELIMINACION = "0004";
    public static final String ACCION_CONSULTA = "0005";
    public static final String ACCION_WHATSAPP = "0006";
    public static final String ACCION_DESCARGA = "0007";
    public static final String ACCION_GENERACION_PDF= "0008";
    public static final String ACCION_ACCESO_OPERACIONES="0009";


    // === Identificadores generales Seguridad ===
    public static final String IDENTIFICADOR_SEG_MODULO = "0004";
    public static final String IDENTIFICADOR_SEG_ACCION = "0003";

    // === Códigos de módulos Seguridad ===
    public static final String MODULO_SEG_USUARIOS = "0001";
    public static final String MODULO_SEG_SISTEMAS = "0002";
    public static final String MODULO_SEG_PERFILES = "0003";
    public static final String MODULO_SEG_ROLES = "0004";
    public static final String MODULO_SEG_MAESTROS = "0005";
    public static final String MODULO_SEG_MENUS = "0006";
    public static final String MODULO_SEG_EMPRESAS = "0007";
    public static final String MODULO_SEG_AUDITORIA = "0008";

    // === Códigos de acciones Seguridad ===
    public static final String ACCION_SEG_CREACION = "0001";
    public static final String ACCION_SEG_ACTUALIZACION = "0002";
    public static final String ACCION_SEG_ELIMINACION = "0003";
    public static final String ACCION_SEG_CONFIGURACION = "0004";
    public static final String ACCION_SEG_DESCARGA = "0005";
    public static final String ACCION_SEG_CONSULTA = "0006";


    public static final String RESPUESTAS_NO_ENCONTRADAS = "No se encontraron respuestas para la orden de trabajo y formulario especificados";
    public static final String ARCHIVO_NULO_O_VACIO = "Archivo vacío o nulo: ";
    public static final String ERROR_SUBIR_ARCHIVO = "Error al subir archivo: ";

    public static final String LABEL_EPSID = "epsId";
    public static final String LABEL_CUADRILLAID = "cuadrillaId";
    public static final String LABEL_NOMBRE = "nombre";
    public static final String LABEL_APELLIDOPATERNO = "apellidoPaterno";
    public static final String LABEL_APELLIDOMATERNO = "apellidoMaterno";
    public static final String LABEL_DNI = "dni";
    public static final String LABEL_EMAIL = "email";
    public static final String LABEL_NOMBREUSUARIO = "nombreUsuario";
    public static final String LABEL_ORDEN_PRINCIPAL = "ordenPrincipal";

    public static final String ESTADO_ACTIVADO = "Activado";

    public static final String LABEL_ESTADO_ORDEN_TRABAJO = "estadoOrdenTrabajo";

    public static final String IDENTIFICADOR_ESTADO_ORDENES = "O001";
    public static final String CODIGO_ESTADO_FINALIZADO = "0006";
    public static final String CODIGO_ESTADO_CERRADO = "0007";
    public static final String CODIGO_ESTADO_CANCELADO = "0004";
    public static final String CODIGO_ESTADO_DERIVADO = "0003";
    public static final String ORDEN_TRABAJO_ACTUALIZACION = "ACTUALIZACION";

    public static final String CODIGO_EVENTO_MOVIL_REGISTRO_GEOREFERENCIA = "E002";

    public static final String IDENTIFICADOR_MAESTROTIPO_TIPO_MOVIMIENTO = "21";
    public static final String IDENTIFICADOR_MAESTROTIPO_UNIDAD_MEDIDA = "22";
    public static final String CODIGO_TIPO_MOVIMIENTO_ENTRADA = "0001";
    public static final String CODIGO_TIPO_MOVIMIENTO_SALIDA = "0002";

    public static final String CODIGO_EPS_ALN = "EPS2";

    public static final String NOMBRE = "nombre";
    public static final String NOMBRE_USUARIO = "nombreUsuario";
    public static final String COLOR = "color";
    public static final String EMPRESA_NOMBRE = "empresaNombre";
    public static final String CODIGO_CHARS = "codigoChars";
    public static final String EMPRESA_ICON = "empresaIcon";
    public static final String CORREO_ENVIADO = "Correo enviado correctamente";
    public static final String CORREO_NO_ENVIADO = "Error al enviar correo";
    public static final String UTF_8 = "UTF-8";
    public static final String IMAGE_PNG = "image/png";
    public static final String EMPRESA_IMAGEN = "empresaImagen";
    
    public static final String IDENTIFICADOR_TIPO_MENSAJE = "7";
    public static final String CODIGO_TIPO_MENSAJE_EMAIL = "002";
    public static final String CODIGO_PLANTILLA_CORREO_STOCK_MATERIAL = "STOCK_MATERIAL";

    public static final String CODIGO_MAESTRO_GENERAL_TIPO_MATERIAL = "M01";
    public static final String CODIGO_MAESTRO_GENERAL_LISTADO_ALMACEN = "D07";

     // --------- REPORTES ALN ---------
    public static final String REPORTE_TRABAJOS_ALN = "classpath:/reports/reporte_trabajos_aln.jasper";
    public static final String REPORTE_TRABAJOS_CANCELADOS_ALN = "classpath:/reports/reporte_trabajos_cancelados_aln.jasper";
    public static final String REPORTE_CIERRE_ORDEN_ALN = "classpath:/reports/reporte_cierre_orden_aln.jasper";
    public static final String REPORTE_TIEMPO_ATENCION_ALN = "classpath:/reports/reporte_tiempo_atencion_aln.jasper";
    public static final String REPORTE_ORDENES_PENDIENTES_TURNO = "classpath:/reports/reporte_ordenes_pendientes_turno.jasper";
    public static final String REPORTE_RESOLUCION_AVERIAS_ALN = "classpath:/reports/reporte_resolucion_averias_aln.jasper";

    // --------- LOGOS ---------
    public static final String LOGO_ALN = "classpath:/reports/ALN.png";
    public static final String LOGO_SEDAPAR = "classpath:/reports/SEDAPAR.png";
    public static final String LOGO_GENERICO = "classpath:/reports/GENERICA.png";

    // --------- REPORTES SEDAPAR ---------
    public static final String REPORTE_RESOLUCION_AVERIAS_SEDAPAR = "classpath:/reports/reporte_resolucion_averias.jasper";

    // --------- NOMBRES DE ARCHIVOS ---------
    public static final String ARCHIVO_REPORTE_RESOLUCION_AVERIAS_ALN = "ReporteResolucionAveriasALN.pdf";
    public static final String ARCHIVO_REPORTE_RESOLUCION_AVERIAS_SEDAPAR = "ReporteResolucionAveriasSEDAPAR.pdf";
    public static final String ARCHIVO_REPORTE_RESOLUCION_AVERIAS = "ReporteResolucionAverias.pdf";

    // === REPORTES Y PATHS (NUEVOS) ===
    public static final String PLANTILLA_PRUEBA_JASPER = "/reports/prueba.jasper";
    public static final String PLANTILLA_ANEXO_FORMATO1_SEDAPAR_JRXML = "classpath:/reports/Formato1.jrxml";
    public static final String PLANTILLA_ANEXO6_SEDAPAR_JRXML = "classpath:/reports/Anexo6.jrxml";
    public static final String PLANTILLA_ANEXO_FORMATO1_ALN_JRXML = "classpath:/reports/Formato1-ALN.jrxml";
    public static final String PLANTILLA_ANEXO6_ALN_JRXML = "classpath:/reports/Anexo6-ALN.jrxml";
    public static final String PLANTILLA_REPORTE_DETALLADO_JASPER = "classpath:/reports/reporte_detallado.jasper";
    public static final String PLANTILLA_REPORTE_ORDEN_TRABAJO_JASPER = "classpath:/reports/Reporte_OrdenTrabajo.jasper";
    public static final String PLANTILLA_REPORTE_TRABAJOS_SEDAPAR_JASPER = "classpath:/reports/Reporte_Trabajos_Sedapar.jasper";
    public static final String PLANTILLA_REPORTE_TRABAJOS_ALN_JASPER = "classpath:/reports/reporte_trabajos_aln.jasper";
    public static final String PLANTILLA_REPORTE_RESOLUCION_AVERIAS = "classpath:/reports/reporte_resolucion_averias.jasper";
    public static final String PLANTILLA_REPORTE_EFICIENCIA_CUADRILLA_SEDAPAR_JASPER = "classpath:/reports/reporte_eficiencia_cuadrilla.jasper";
    public static final String PLANTILLA_REPORTE_EFICIENCIA_CUADRILLA_ALN_JASPER = "classpath:/reports/reporte_eficiencia_cuadrilla_aln.jasper";
    public static final String PLANTILLA_REPORTE_ALARMAS_GESTIONADAS = "classpath:/reports/reporte_alarmas_gestionadas.jasper";
    public static final String PLANTILLA_REPORTE_CIERRE_ORDEN = "classpath:/reports/reporte_cierre_orden.jasper";
    public static final String PLANTILLA_INFORME_VALORACION_ORDENES_JASPER = "classpath:/reports/informe_valoracion_ordenes.jasper";
    public static final String PLANTILLA_REPORTE_TRABAJOS_CANCELADOS_SEDAPAR_JASPER = "classpath:/reports/Reporte_Trabajos_Cancelados_Sedapar.jasper";
    public static final String PLANTILLA_REPORTE_TRABAJOS_CANCELADOS_ALN_JASPER = "classpath:/reports/reporte_trabajos_cancelados_aln.jasper";
    public static final String PLANTILLA_REPORTE_TRABAJOS_TIEMPO_ATENCION_JASPER = "classpath:/reports/Reporte_TiempoAtencionOrden.jasper";
    public static final String PLANTILLA_REPORTE_TRASLADO_UNIDADES_JASPER="classpath:/reports/Reporte_TrasladoUnidad.jasper";
    public static final String PLANTILLA_REPORTE_ORDENES_TRABAJOS_CANCELADOS_JASPER="classpath:/reports/Reporte_OrdenTrabajoCancelado.jasper";
    public static final String REPORTE_ORDENES_PENDIENTES_TURNO_ALN="classpath:/reports/reporte_ordenes_pendientes_turno.jasper";
    public static final String PLANTILLA_REPORTE_VALOR_ORDENES_DETALLADO="classpath:/reports/reporte_valoracion_detalle.jasper";
    public static final String PLANTILLA_REPORTE_VALOR_ORDENES_PERIODOS="classpath:/reports/reporte_valoracion_tiempos.jasper";
    public static final String PLANTILLA_CATASTRO_ACTIVO_EXCEL="classpath:/reports/Reporte_CatastroActivos.jasper";



    
    public static final String ARCHIVO_ANEXO_FORMATO1_SEDAPAR = "Formato1_SEDAPAR_%s.pdf";
    public static final String ARCHIVO_ANEXO6_SEDAPAR = "Anexo6_SEDAPAR_%s.pdf";
    public static final String ARCHIVO_ANEXO_FORMATO1_ALN = "Formato1_ALN_%s.pdf";
    public static final String ARCHIVO_ANEXO6_ALN = "Anexo6_ALN_%s.pdf";
    public static final String ARCHIVO_REPORTE_DETALLADO = "ReporteDetallado.pdf";

    // === FORMATO ANEXOS (NUEVOS) ===
    public static final String FORMATO_ANEXO_01 = "01";
    public static final String FORMATO_ANEXO_06 = "06";

    // === CÓDIGOS EPS PARA REPORTES (NUEVOS) ===
    public static final String CODIGO_EPS_SEDAPAR_REPORTES = "EPS1";
    public static final String CODIGO_EPS_ALN_REPORTES = "EPS2";

    // === CÓDIGOS FORMATO DE CEROS MAESTRO GENERAL PARA EPS (NUEVOS) ===
    public static final String FORMATO_CEROS_CONEXION = "R01";

    // === EVENTOS Y ESTADOS ESPECÍFICOS (NUEVOS) ===
    public static final String EVENTO_LLEGADA_CAMPO = "Llegada a Campo";
    public static final String MOTIVO_REASIGNADA = "Reasignada";
    public static final String ESTADO_ORDEN_CERRADO = "Cerrado";
    public static final String IDENTIFICADOR_EVENTO_MOVIL="002";
    public static final String CODIGO_EVENTO_MOVIL_LLEGADA_CAMPO="0001";
    public static final String CODIGO_EVENTO_MOVIL_INICIO_CAMPO="0002";
    public static final String CODIGO_EVENTO_MOVIL_ATENDIDO_CAMPO="0003";
    public static final String CODIGO_EVENTO_MOVIL_CERRADO_CAMPO = "0004";
    public static final String ESTADO_ORDEN_CURSO_LEYENDA="En Curso";
    public static final String ESTADO_COLOR_CERRADO_LEYENDA="#7E57C2";
    public static final String ESTADO_COLOR_CURSO_LEYENDA="#42A5F5";

    // === CÓDIGOS DE ESTADOS ===
    public static final String IDENTIFICADOR_ESTADO_ORDEN = "25";
    public static final String CODIGO_ESTADO_NO_ASIGNADO = "0001";
    public static final String CODIGO_ESTADO_ASIGNADO = "0002";
    public static final String CODIGO_ESTADO_ENCURSO = "0003";
    public static final String CODIGO_ESTADO_CERRADO_MT = "0004";
    public static final String CODIGO_ESTADO_INICIAL = "No Asignado";
    public static final String CODIGO_ESTADO_REASIGNADO = "0008";
    public static final String ESTADO_DESCRIPCION_ASIGNADO = "Asignado";
    public static final String ESTADO_INICIAL_REPORTE_MAPACALOR="Registrado";
    public static final String ESTADO_INICIAL_COLOR_MAPACALOR="#B0BEC5";


    // === FORMATO FECHA/HORA REPORTES (NUEVOS) ===
    public static final String FORMATO_FECHA_REPORTE = "dd/MM/yyyy";
    public static final String FORMATO_HORA_REPORTE = "HH:mm:ss";
    public static final String FORMATO_FECHA_HORA_REPORTE = "dd/MM/yyyy HH:mm";
    public static final String FORMATO_FECHA_DIA_MES = "dd/MM";
    public static final String FORMATO_FECHA_MES_ANNIO = "MM/yyyy";



    // === PARÁMETROS COMUNES JASPER (NUEVOS) ===
    public static final String PARAM_LOGO = "logo";
    public static final String PARAM_NOMBRE_SOLICITANTE = "nombreSolicitante";
    public static final String PARAM_NUMERO_DOCUMENTO = "numeroDocumento";
    public static final String PARAM_RAZON_SOCIAL = "razonSocial";
    public static final String PARAM_DIRECCION = "direccion";
    public static final String PARAM_DISTRITO = "distrito";
    public static final String PARAM_PROVINCIA = "provincia";
    public static final String PARAM_TELEFONO = "telefono";
    public static final String PARAM_CELULAR = "celular";
    public static final String PARAM_CORREO_ELECTRONICO = "correoElectronico";
    public static final String PARAM_CIRCUITO = "circuito";
    public static final String PARAM_MODALIDAD_ATENCION = "modalidadAtencion";
    public static final String PARAM_RECEPCIONADO_POR = "recepcionadoPor";
    public static final String PARAM_TELEFONO_CELULAR = "telefonoCelular";
    public static final String PARAM_MOMENTO_REGISTRO = "momentoRegistro";
    public static final String PARAM_HORA_REGISTRO = "horaRegistro";
    public static final String PARAM_FECHA_REPORTE = "fechaReporte";
    public static final String PARAM_HORA_REPORTE = "horaReporte";
    public static final String PARAM_CODIGO_SOLICITUD = "codigoSolicitud";
    public static final String PARAM_NUMERO_SUMINISTRO = "numeroSuministro";
    public static final String PARAM_NUMERO_MEDIDOR = "numeroMedidor";
    public static final String PARAM_INFORMACION_SOLICITUD = "informacionSolicitud";
    public static final String PARAM_SERVICIO = "servicio";
    public static final String PARAM_USUARIO_REPORTE = "usuarioReporte";
    public static final String PARAM_TITULO_CIRCUITO = "titCircuito";
    public static final String PARAM_FECHA_DESDE = "fechaDesde";
    public static final String PARAM_FECHA_HASTA = "fechaHasta";
    public static final String PARAM_TIPO_TRABAJO = "tipoTrabajo";
    public static final String PARAM_CUADRILLA = "cuadrilla";
    public static final String PARAM_ZONA_GEOGRAFICA = "zonaGeografica";
    public static final String PARAM_ESTADO = "estado";
    public static final String PARAM_EPS = "eps";
    public static final String PARAM_TIPO_SERVICIO = "tipoServicio";
    public static final String PARAM_TIEMPO_MEDIO_RESOLUCION = "tiempoMedioResolucion";

    // === MENSAJES DE ERROR Y LOGS REPORTES (NUEVOS) ===
    public static final String ERROR_CARGA_PLANTILLA_PRUEBA = "No se pudo cargar el archivo prueba.jasper desde /reports";
    public static final String ERROR_LLENAR_REPORTE = "Error al llenar el reporte: {}";
    public static final String LOG_CARGA_REPORTE_ORDENES = "Cargando reporte de órdenes de trabajo";
    public static final String LOG_REPORTE_CARGADO = "Reporte cargado exitosamente";
    public static final String LOG_REPORTE_LLENADO = "Reporte lleno exitosamente";
    public static final String ERROR_GENERAR_REPORTE = "Error al generar el reporte: {}";
    public static final String ERROR_GENERAR_EXCEL = "Error al generar el Excel: %s";
    public static final String ERROR_CARGAR_LOGO = "No se pudo cargar el logo: {}";
    public static final String ERROR_DETERMINAR_LOGO_EPS = "Error al determinar logo y plantilla para la EPS: {}";
    public static final String EPS_NO_RECONOCIDA = "EPS no reconocida: {}";
    public static final String FORMATO_NO_RECONOCIDO = "Formato no reconocido: {}";
    public static final String ORDEN_TRABAJO_NO_ENCONTRADA_REPORTE = "No se encontró la orden de trabajo ";
    
    public static final String EPS_NO_SOPORTADA_REPORTE = "EPS no soportada para este reporte.";
    public static final String CODIGO_EPS_NO_RECONOCIDO = "No se reconoce el código EPS: {}. No se puede generar el reporte.";
    public static final String USUARIO_REPORTE_NO_DISPONIBLE = "No disponible";

    public static final String MENSAJE_LABEL = "Mensaje";
    public static final String REGISTRO_VALOR_DETALLE = "Detalle registrado exitosamente";


    // === OTROS VALORES COMUNES (NUEVOS) ===
    public static final String VALOR_DEFECTO_GUION = "-";
    public static final String VALOR_DEFECTO_ESPACIO = " ";
    public static final String ID_NO_ENCONTRADO = "ID: {} (no encontrado)";
    public static final String TELEFONO_CELULAR_SEPARADOR = "/";
    public static final String MODULO_FORMULARIOS_AUDITORIA = "Copia de formulario: {} -> {}";
    public static final String VALOR_SI = "SI";
    public static final String VALOR_NO = "NO";
    public static final String USER_CAJERO = "CAJERO";
    public static final String PASS_CAJERO = "VENECO69$";
    public static final String VALOR_DEFECTO_FINALIZADO = "Finalizados";
    public static final String QUINCENAL = "Q";
    public static final String MENSUAL = "M";
    public static final String TRIMESTRAL = "T";
    public static final String SEMESTRAL = "S";
    public static final String ANUAL = "A";
    public static final String QUINCENAL_COMPLETO = "Quincenal";
    public static final String MENSUAL_COMPLETO = "Mensual";
    public static final String TRIMESTRAL_COMPLETO = "Trimestral";
    public static final String SEMESTRAL_COMPLETO = "Semestral";
    public static final String ANUAL_COMPLETO = "Anual";



    // HTTP Headers
    public static final String HEADER_USER = "user";
    public static final String HEADER_PASS = "pass";

    // Order States
    public static final Integer ESTADO_ORDEN_CERRADO_INTEGER = 4;
    public static final Integer ESTADO_ORDEN_CANCELADO_INTEGER = 6;
    public static final Integer ESTADO_ORDEN_FINALIZADO_INTEGER = 7;

    // Messages
    public static final String MSG_ORDEN_EN_PROCESO = "Ya existe una orden de trabajo en proceso para la conexión: %s";

    // Logging Messages
    public static final String LOG_CONSULTA_CLIENTE = "Consultando datos de cliente con código: %s";
    public static final String LOG_URL_CONSULTA = "URL de consulta: %s";
    public static final String WARN_RESPUESTA_INVALIDA = "Respuesta inválida de servicio externo para código: %s";
    public static final String INFO_NO_DATOS = "No se encontraron datos para el código: %s";
    public static final String ERROR_HTTP_CONSULTA = "Error HTTP al consultar servicio externo para código %s: %s";
    public static final String ERROR_JSON_PARSING = "Error de parsing JSON para código %s: %s";
    public static final String ERROR_COORDENADAS_PARSING = "Error parsing coordenadas para código %s: %s";
    public static final String ERROR_INESPERADO = "Error inesperado al obtener datos para código %s: %s";
    public static final String WARN_COORDENADAS_INVALIDAS = "No se pudo parsear valor '%s': %s";
    public static final String ELIMINADO_CORRECTAMENTE = "Eliminado correctamente";

    
    // ENTIDADES NO ENCONTRADAS
    public static final String ICONO_NO_ENCONTRADO = "Icono no encontrado";
    public static final String CORRELATIVO_NO_ENCONTRADO = "Correlativo no encontrado";
    public static final String EPS_NO_ENCONTRADA_ID = "Eps no encontrado";
    public static final String TIPO_SERVICIO_NO_ENCONTRADO_ID = "Tipo de Servicio no encontrado";
    public static final String MENSAJE_ENCARGADO_NO_ENCONTRADO = "Encargado no encontrado";
    public static final String ORDEN_TRABAJO_NO_ENCONTRADA = "Orden de trabajo no encontrada";
    public static final String FORMULARIO_NO_ENCONTRADO = "Formulario no encontrado";
    public static final String USUARIO_NO_ENCONTRADO = "Usuario no encontrado";
    public static final String FORMULARIO_ORDEN_NO_ENCONTRADO = "Formulario de Orden de Trabajo no encontrado";
    public static final String ESTADO_NO_ENCONTRADO = "Estado no encontrado";
    public static final String MENSAJE_CUADRILLA_NO_ENCONTRADA = "Cuadrilla no encontrada o pertenece a otra EPS";
    public static final String UBIGEO_NO_ENCONTRADO = "Ubigeo no encontrado";
    public static final String SERVICIO_NO_ENCONTRADO = "Servicio no encontrado";
    public static final String PLANTILLA_NO_ENCONTRADA = "Plantilla no encontrada";
    public static final String VALOR_ORDEN_NO_ENCONTRADO = "Valor orden no encontrado";
    public static final String CARGO_NO_ENCONTRADO = "Cargo no encontrado";
    public static final String MATERIAL_NO_ENCONTRADO = "Material no encontrado";
    public static final String PERSONAL_NO_ENCONTRADO = "Personal no encontrado";


    // WhatsApp API URLs
    public static final String WHATSAPP_API_URL_MESSAGE = "https://mywhatsapp.jca.ec:5433/chat/sendmessage/%s?number=%s";
    public static final String WHATSAPP_API_URL_MEDIA = "https://mywhatsapp.jca.ec:5433/chat/sendmedia/%s?number=%s";

    // WhatsApp API request body parameters
    public static final String WHATSAPP_PARAM_MESSAGE = "message";
    public static final String WHATSAPP_PARAM_TYPING = "typing";
    public static final String WHATSAPP_PARAM_NOWAIT = "nowait";
    public static final String WHATSAPP_PARAM_TYPE = "type";
    public static final String WHATSAPP_PARAM_TITLE = "title";
    public static final String WHATSAPP_PARAM_MEDIA = "media";
    public static final String WHATSAPP_PARAM_CAPTION = "caption";

    // WhatsApp API request body values
    public static final String WHATSAPP_VALUE_TYPING = "1";
    public static final String WHATSAPP_VALUE_TRUE = "true";

    // Error messages
    public static final String ERROR_ENVIAR_MENSAJE = "Error al enviar mensaje: ";
    public static final String ERROR_ENVIAR_ARCHIVO = "Error al enviar archivo: ";

    public static final String PAGINACION = "paginacion";
    public static final String PAGINA_ACTUAL = "pagina_actual";
    public static final String POR_PAGINA = "por_pagina";
    public static final String TOTAL_ITEMS = "total_items";
    public static final String TOTAL_PAGINAS = "total_paginas";
    public static final String TIENE_PAGINA_SIGUIENTE = "tiene_pagina_siguiente";
    public static final String TIENE_PAGINA_ANTERIOR = "tiene_pagina_anterior";
    public static final String REGISTROS_NO_ENCONTRADO_CON_FILTRO = "No se encontraron registros con los filtros seleccionados.";


    // Content Types
    public static final String CONTENT_TYPE_EXCEL = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    // Content-Disposition Headers
    public static final String HEADER_ORDENES_PDF = "attachment; filename=ordenes.pdf";
    public static final String HEADER_ANEXO_UNIFICADO = "attachment; filename=%s";
    public static final String HEADER_REPORTE_DETALLADO = "attachment; filename=%s";
    public static final String HEADER_REPORTE_DETALLADO_EXCEL = "attachment; filename=ReporteDetallado.xlsx";
    public static final String HEADER_RESOLUCION_AVERIAS = "attachment; filename=%s";
    public static final String HEADER_RESOLUCION_AVERIAS_EXCEL = "attachment; filename=ReporteResolucionAverias.xlsx";
    public static final String HEADER_EFICIENCIA_CUADRILLA_PDF = "attachment; filename=ReporteEficienciaCuadrilla.pdf";
    public static final String HEADER_EFICIENCIA_CUADRILLA_EXCEL = "attachment; filename=ReporteEficienciaCuadrilla.xlsx";
    public static final String HEADER_ALARMAS_GESTIONADAS_PDF = "attachment; filename=ReporteAlarmasGestionadas.pdf";
    public static final String HEADER_ALARMAS_GESTIONADAS_EXCEL = "attachment; filename=ReporteAlarmasGestionadas.xlsx";
    public static final String HEADER_CIERRE_ORDEN_PDF = "attachment; filename=ReporteCierreOrden.pdf";
    public static final String HEADER_CIERRE_ORDEN_EXCEL = "attachment; filename=ReporteCierreOrden.xlsx";
    public static final String HEADER_TRABAJOS_PDF = "attachment; filename=ReporteTrabajos.pdf";
    public static final String HEADER_TRABAJOS_EXCEL = "attachment; filename=ReporteTrabajos.xlsx";
    public static final String HEADER_TRABAJOS_CANCELADOS_PDF = "attachment; filename=ReporteTrabajosCancelados.pdf";
    public static final String HEADER_TRABAJOS_CANCELADOS_EXCEL = "attachment; filename=ReporteTrabajosCancelados.xlsx";
    public static final String HEADER_TIEMPO_ATENCION_PDF = "attachment; filename=ReporteTrabajosTiempoAtencion.pdf";
    public static final String HEADER_TIEMPO_ATENCION_EXCEL = "attachment; filename=ReporteTrabajosTiempoAtencion.xlsx";
    public static final String HEADER_TRASLADO_UNIDAD_PDF = "attachment; filename=ReporteTrasladoUnidad.pdf";
    public static final String HEADER_TRASLADO_UNIDAD_EXCEL = "attachment; filename=ReporteTrasladoUnidad.xlsx";
    public static final String HEADER_VALORACION_PDF = "attachment; filename=InformeValoracionOrdenes.pdf";
    public static final String HEADER_VALORACION_EXCEL = "attachment; filename=ReporteValoracion.xlsx";
    public static final String HEADER_ORDENES_PENDIENTES_TURNO_PDF = "attachment; filename=ReporteOrdenesPendientesTurno.pdf";
    public static final String HEADER_ORDENES_PENDIENTES_TURNO_EXCEL = "attachment; filename=ReporteOrdenesPendientesTurno.xlsx";
    public static final String HEADER_VALORACION_DETALLE_PDF = "attachment; filename=ReporteValoracionDetalle.pdf";
    public static final String HEADER_VALORACION_DETALLE_EXCEL = "attachment; filename=ReporteValoracionDetalle.xlsx";
    public static final String HEADER_VALORACION_PERIODOS_PDF = "attachment; filename=ReporteValoracionPeriodos.pdf";
    public static final String HEADER_VALORACION_PERIODOS_EXCEL = "attachment; filename=ReporteValoracionPeriodos.xlsx";
    
    // Error Messages
    public static final String ERROR_ENVIO_CORREO_SPRING = "Error al enviar correo con Spring";
}