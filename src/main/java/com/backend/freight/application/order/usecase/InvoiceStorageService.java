package com.backend.freight.application.order.usecase;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.backend.freight.config.AppProperties;
import com.backend.freight.domain.order.exception.BusinessException;

// Guarda as faturas enviadas pelo utilizador, só aceita PDF válido
@Service
public class InvoiceStorageService {

	private static final long MAX_BYTES = 3L * 1024 * 1024;
	private static final byte[] PDF_MAGIC_HEADER = "%PDF-".getBytes(StandardCharsets.US_ASCII);
	private static final Pattern STORED_NAME = Pattern.compile("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.pdf$");

	private final Path invoicesDir;

	public InvoiceStorageService(AppProperties props) {
		this.invoicesDir = Path.of(props.uploadDir())
				.toAbsolutePath()
				.normalize()
				.resolve("invoices");
		try {
			Files.createDirectories(this.invoicesDir);
		} catch (IOException ex) {
			throw new UncheckedIOException("Não foi possível criar a pasta de faturas: " + invoicesDir, ex);
		}
	}

	// devolve o nome do ficheiro guardado (UUID.pdf)
	public String store(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw new BusinessException("Envie um ficheiro PDF válido.");
		}
		if (file.getSize() > MAX_BYTES) {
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
			Files.move(tempFile, target, StandardCopyOption.ATOMIC_MOVE);
			tempFile = null;
			return filename;
		} catch (IOException ex) {
			throw new BusinessException("Não foi possível guardar a fatura em PDF.");
		} finally {
			if (tempFile != null) {
				try {
					Files.deleteIfExists(tempFile);
				} catch (IOException ignored) {
					// falha ao limpar o temporário não deve esconder o erro principal
				}
			}
		}
	}

	// só resolve nomes gerados por esta classe, nunca caminhos vindos do exterior
	public Path resolve(String storedName) {
		if (storedName == null || !STORED_NAME.matcher(storedName).matches()) {
			throw new BusinessException("Fatura inválida.");
		}
		Path path = invoicesDir.resolve(storedName).normalize();
		if (!path.startsWith(invoicesDir)) {
			throw new BusinessException("Fatura inválida.");
		}
		return path;
	}

	// usado quando a gravação na base de dados falha depois de guardar o ficheiro
	public void deleteQuietly(String storedName) {
		try {
			Files.deleteIfExists(resolve(storedName));
		} catch (IOException | BusinessException ignored) {
			// nada a fazer
		}
	}

	private void validateMetadata(MultipartFile file) {
		String contentType = file.getContentType();
		if (contentType != null) {
			String normalizedType = contentType.split(";")[0].trim().toLowerCase(Locale.ROOT);
			if (!MediaType.APPLICATION_PDF_VALUE.equals(normalizedType)) {
				throw new BusinessException("Formato não suportado. Envie apenas um ficheiro PDF.");
			}
		}

		String originalName = file.getOriginalFilename();
		if (originalName != null && !originalName.isBlank()
				&& !originalName.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
			throw new BusinessException("Extensão inválida. Envie apenas um ficheiro .pdf.");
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

}
