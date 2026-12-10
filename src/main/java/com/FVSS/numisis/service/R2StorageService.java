package com.FVSS.numisis.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.FVSS.numisis.exception.exceptions.RegraNegocioException;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
public class R2StorageService {

	private static final long TAMANHO_MAXIMO = 5L * 1024 * 1024;
	private static final Map<String, String> EXTENSOES = Map.of(
			"image/jpeg", "jpg",
			"image/png", "png",
			"image/webp", "webp");

	private final S3Client s3Client;
	private final String bucket;
	private final String urlPublica;

	public R2StorageService(
			S3Client s3Client,
			@Value("${r2.bucket:numisis-avisos}") String bucket,
			@Value("${r2.public-url:}") String urlPublica) {
		this.s3Client = s3Client;
		this.bucket = bucket;
		this.urlPublica = urlPublica.endsWith("/")
				? urlPublica.substring(0, urlPublica.length() - 1)
				: urlPublica;
	}

	public String upload(MultipartFile arquivo, String pasta) {
		if (arquivo == null || arquivo.isEmpty()) {
			throw new RegraNegocioException("A imagem não pode ser vazia.");
		}
		if (arquivo.getSize() > TAMANHO_MAXIMO) {
			throw new RegraNegocioException("A imagem deve ter no máximo 5 MB.");
		}
		String extensao = EXTENSOES.get(arquivo.getContentType());
		if (extensao == null) {
			throw new RegraNegocioException("Formato inválido. Envie uma imagem JPEG, PNG ou WebP.");
		}

		String chave = pasta + "/" + UUID.randomUUID() + "." + extensao;

		try (InputStream entrada = arquivo.getInputStream()) {
			s3Client.putObject(
					PutObjectRequest.builder()
							.bucket(bucket)
							.key(chave)
							.contentType(arquivo.getContentType())
							.build(),
					RequestBody.fromInputStream(entrada, arquivo.getSize()));
		} catch (IOException e) {
			throw new RuntimeException("Falha ao ler a imagem enviada.", e);
		}
		return chave;
	}

	public void deletar(String chave) {
		if (chave == null || chave.isBlank()) {
			return;
		}
		s3Client.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(chave).build());
	}

	public String montarUrl(String chave) {
		if (chave == null || chave.isBlank()) {
			return null;
		}
		return urlPublica + "/" + chave;
	}
}
