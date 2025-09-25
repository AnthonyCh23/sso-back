package org.core.otass.application.service;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Base64;
import java.util.Objects;
import java.util.stream.Collectors;

import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class FtpService {

    @Value("${ftp.server}")
    private String server;

    @Value("${ftp.port}")
    private int port;

    @Value("${ftp.user}")
    private String user;

    @Value("${ftp.password}")
    private String password;

    public void uploadFile(String path, String filename, InputStream inputStream) throws IOException {
        FTPClient ftpClient = new FTPClient();
        try {
            ftpClient.connect(server, port);
            ftpClient.login(user, password);
            ftpClient.enterLocalPassiveMode();
            ftpClient.setFileType(FTP.BINARY_FILE_TYPE);

            if (!directoryExists(ftpClient, path)) {
                throw new IOException("El directorio no existe en el servidor FTP: " + path);
            }

            boolean success = ftpClient.storeFile(filename, inputStream);
            if (!success) {
                throw new IOException("Error subiendo el archivo al FTP: " + ftpClient.getReplyString());
            }
        } finally {
            inputStream.close();
            ftpClient.logout();
            ftpClient.disconnect();
        }
    }

    public String downloadFileAsBase64(String path, String filename) throws IOException {
        FTPClient ftpClient = new FTPClient();

        try {

            ftpClient.connect(server, port);
            ftpClient.login(user, password);
            ftpClient.enterLocalPassiveMode();
            ftpClient.setFileType(FTP.BINARY_FILE_TYPE);

            if (!directoryExists(ftpClient, path)) {
                throw new IOException("El directorio no existe en el servidor FTP: " + path);
            }

            String fullPath = joinFtpPath(path, filename);
            log.info(fullPath);

            try (InputStream inputStream = ftpClient.retrieveFileStream(fullPath);
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

                if (inputStream == null || ftpClient.getReplyCode() == 550) {
                    String reply = ftpClient.getReplyString();
                    throw new IOException("No se pudo encontrar o leer el archivo en el FTP: " + fullPath +
                        ". Respuesta del servidor: " + reply);
                }

                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }

                // Importante para completar la operación de descarga
                if (!ftpClient.completePendingCommand()) {
                    throw new IOException("No se pudo completar la descarga del archivo: " + fullPath);
                }

                byte[] fileBytes = outputStream.toByteArray();
                return Base64.getEncoder().encodeToString(fileBytes);
            }

        } finally {
            if (ftpClient.isConnected()) {
                try {
                    ftpClient.logout();
                    ftpClient.disconnect();
                } catch (IOException ex) {
                    // Registrar problemas al cerrar conexión, si ocurren
                    log.warn("Error cerrando conexión FTP: {}", ex.getMessage(), ex);
                }
            }
        }
    }

    public static String joinFtpPath(String... parts) {
        String path = Arrays.stream(parts)
            .filter(Objects::nonNull)
            .map(part -> part.replaceAll("^/+", "").replaceAll("/+$", ""))
            .collect(Collectors.joining("/"));

        return "/" + path;
    }

    public boolean deleteFile(String path, String filename) {
        FTPClient ftpClient = new FTPClient();
        try {
            ftpClient.connect(server, port);
            ftpClient.login(user, password);
            ftpClient.enterLocalPassiveMode();
            ftpClient.setFileType(FTP.BINARY_FILE_TYPE);
    
            if (!directoryExists(ftpClient, path)) {
                return false;
            }
    
            String filePath = new File(path, filename).getPath();
            return ftpClient.deleteFile(filePath);
    
        } catch (IOException e) {
            // Puedes loguear el error si lo deseas
            return false;
        } finally {
            if (ftpClient.isConnected()) {
                try {
                    ftpClient.logout();
                    ftpClient.disconnect();
                } catch (IOException e) {
                    // Ignorado
                }
            }
        }
    }

    private boolean directoryExists(FTPClient ftpClient, String dirPath) throws IOException {
        return ftpClient.changeWorkingDirectory(dirPath);
    }
    
    
}

