package com.FVSS.numisis.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.FVSS.numisis.dto.AvisoDTO;
import com.FVSS.numisis.dto.PageResponse;
import com.FVSS.numisis.response.AuthResponse;
import com.FVSS.numisis.service.AvisoService;

// Erros (não encontrado, regra de negócio) são tratados pelo GlobalExceptionHandler.
@RestController
@RequestMapping("/api/avisos")
public class AvisoController {

	private final AvisoService avisoService;

	public AvisoController(AvisoService avisoService) {
		this.avisoService = avisoService;
	}

	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<AuthResponse<?>> criar(
			@RequestParam String titulo,
			@RequestParam(required = false) String conteudo,
			@RequestParam(required = false) MultipartFile imagem) {
		AvisoDTO aviso = avisoService.criar(titulo, conteudo, imagem);
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(new AuthResponse<>("Aviso salvo com sucesso!", aviso));
	}

	@GetMapping
	public ResponseEntity<AuthResponse<?>> listar(Pageable pageable) {
		Page<AvisoDTO> page = avisoService.listar(pageable);
		return ResponseEntity.ok(new AuthResponse<>(
				"Avisos retornados com sucesso!",
				new PageResponse<>(
						page.getContent(),
						page.getNumber(),
						page.getSize(),
						page.getTotalElements(),
						page.getTotalPages())));
	}

	@GetMapping("/{id}")
	public ResponseEntity<AuthResponse<?>> buscar(@PathVariable Long id) {
		return ResponseEntity.ok(new AuthResponse<>("Aviso encontrado com sucesso!", avisoService.buscarPorId(id)));
	}

	@PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<AuthResponse<?>> atualizar(
			@PathVariable Long id,
			@RequestParam String titulo,
			@RequestParam(required = false) String conteudo,
			@RequestParam(required = false) MultipartFile imagem) {
		AvisoDTO aviso = avisoService.atualizar(id, titulo, conteudo, imagem);
		return ResponseEntity.ok(new AuthResponse<>("Aviso atualizado com sucesso!", aviso));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> remover(@PathVariable Long id) {
		avisoService.remover(id);
		return ResponseEntity.noContent().build();
	}
}
