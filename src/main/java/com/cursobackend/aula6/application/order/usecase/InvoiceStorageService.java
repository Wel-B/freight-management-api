package com.cursobackend.aula6.application.order.usecase;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cursobackend.aula6.config.AppProperties;
import com.cursobackend.aula6.domain.order.exception.BusinessException;


//Guarda faturas enviadas pelo utilizador, garantindo que são ficheiros PDF válidos.
@Service
public class InvoiceStorageService {

    public static final String URL_PREFIX = "/media/invoices/";

    private static final long MAX_BYTES = 3L * 1024 * 1024;
    private static final byte[] PDF_MAGIC_HEADER = "%PDF-".getBytes(StandardCharsets.US_ASCII);
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(MediaType.APPLICATION_PDF_VALUE);

    private final Path invoicesDir;

    public InvoiceStorageService(AppProperties props) throws IOException {
        Objects.requireNonNull(props, "As propriedades da aplicação são obrigatórias.");
        this.invoicesDir = Path.of(props.uploadDir())
                .toAbsolutePath()
                .normalize()
                .resolve("invoices");
        Files.createDirectories(this.invoicesDir);
    }

    public Path invoicesDir() {
        return invoicesDir;
    }

    public record StoredInvoice(String url, String originalFilename, long sizeBytes) {
    }

    public StoredInvoice store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("Envie um ficheiro PDF válido.");
        }

        long size = file.getSize();
        if (size > MAX_BYTES) {
            throw new BusinessException("A fatura é demasiado grande (máximo 3 MB).");
        }

        validateMetadata(file);
        validatePdfHeader(file);

        String filename = UUID.randomUUID() + ".pdf";
        Path target = invoicesDir.resolve(filename).normalize();
        if (!target.startsWith(invoicesDir)) {
            throw new BusinessException("Caminho de destino inválido.");
        }

        Path tempFile = null;
        try {
            tempFile = Files.createTempFile(invoicesDir, ".upload-", ".tmp");
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, tempFile, StandardCopyOption.REPLACE_EXISTING);
            }
            Files.move(tempFile, target, StandardCopyOption.REPLACE_EXISTING);
            tempFile = null;

            String originalName = sanitizeOriginalFilename(file.getOriginalFilename());
            return new StoredInvoice(URL_PREFIX + filename, originalName, size);
        } catch (IOException ex) {
            throw new BusinessException("Não foi possível guardar a fatura em PDF.");
        } finally {
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (IOException ignored) {
                    // Falha residual na limpeza de temporário não deve mascarar a exceção principal.
                }
            }
        }
    }

    private void validateMetadata(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType != null) {
            String normalizedType = contentType.split(";")[0].trim().toLowerCase(Locale.ROOT);
            if (!ALLOWED_CONTENT_TYPES.contains(normalizedType)) {
                throw new BusinessException("Formato não suportado. Envie apenas um ficheiro PDF.");
            }
        }

        String originalName = file.getOriginalFilename();
        if (originalName != null && !originalName.isBlank()) {
            String lower = originalName.toLowerCase(Locale.ROOT);
            if (!lower.endsWith(".pdf")) {
                throw new BusinessException("Extensão inválida. Envie apenas um ficheiro .pdf.");
            }
        }
    }

    private void validatePdfHeader(MultipartFile file) {
        byte[] header = new byte[PDF_MAGIC_HEADER.length];
        try (InputStream in = file.getInputStream()) {
            int bytesRead = in.readNBytes(header, 0, header.length);
            if (bytesRead < PDF_MAGIC_HEADER.length || !Arrays.equals(header, PDF_MAGIC_HEADER)) {
                throw new BusinessException("Ficheiro inválido. O conteúdo não corresponde a um PDF.");
            }
        } catch (IOException ex) {
            throw new BusinessException("Não foi possível validar o ficheiro PDF enviado.");
        }
    }

    private String sanitizeOriginalFilename(String filename) {
        if (filename == null || filename.isBlank()) {
            return "fatura.pdf";
        }
        return Path.of(filename).getFileName().toString();
    }
}
	