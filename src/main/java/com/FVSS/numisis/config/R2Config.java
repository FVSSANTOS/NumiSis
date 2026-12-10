package com.FVSS.numisis.config;

import java.net.URI;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.checksums.RequestChecksumCalculation;
import software.amazon.awssdk.core.checksums.ResponseChecksumValidation;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;

@Configuration
public class R2Config {

	@Bean
	public S3Client s3Client(
			@Value("${r2.account-id:conta-nao-configurada}") String accountId,
			@Value("${r2.access-key:chave-nao-configurada}") String accessKey,
			@Value("${r2.secret-key:segredo-nao-configurado}") String secretKey) {

		return S3Client.builder()
				.endpointOverride(URI.create("https://" + accountId + ".r2.cloudflarestorage.com"))
				.region(Region.of("auto"))
				.credentialsProvider(StaticCredentialsProvider.create(
						AwsBasicCredentials.create(accessKey, secretKey)))
				.serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build())
				// O R2 não aceita os checksums adicionais que o SDK envia por padrão.
				.requestChecksumCalculation(RequestChecksumCalculation.WHEN_REQUIRED)
				.responseChecksumValidation(ResponseChecksumValidation.WHEN_REQUIRED)
				.build();
	}
}
