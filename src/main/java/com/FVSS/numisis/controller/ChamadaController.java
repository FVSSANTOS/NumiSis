package com.FVSS.numisis.controller;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.FVSS.numisis.domain.model.Usuario;
import com.FVSS.numisis.dto.ChamadaRequest;
import com.FVSS.numisis.dto.ChamadaResumoDTO;
import com.FVSS.numisis.dto.PageResponse;
import com.FVSS.numisis.infrastructure.security.UserDetailsImpl;
import com.FVSS.numisis.response.AuthResponse;
import com.FVSS.numisis.service.ChamadaService;

import jakarta.validation.Valid;

// Erros são tratados pelo GlobalExceptionHandler.
@RestController
@RequestMapping("/api/turmas/{turmaId}/chamadas")
public class ChamadaController {

    private final ChamadaService chamadaService;

    public ChamadaController(ChamadaService chamadaService) {
        this.chamadaService = chamadaService;
    }

    @GetMapping
    public ResponseEntity<AuthResponse<?>> listar(@PathVariable Long turmaId, Authentication authentication,
            Pageable pageable) {
        Page<ChamadaResumoDTO> page = chamadaService.listar(turmaId, usuario(authentication), pageable);
        return ResponseEntity.ok(new AuthResponse<>("Chamadas retornadas com sucesso!",
                new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                        page.getTotalElements(), page.getTotalPages())));
    }

    @GetMapping("/{data}")
    public ResponseEntity<AuthResponse<?>> buscar(@PathVariable Long turmaId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
            Authentication authentication) {
        return ResponseEntity.ok(new AuthResponse<>("Chamada retornada com sucesso!",
                chamadaService.buscar(turmaId, data, usuario(authentication))));
    }

    @PutMapping("/{data}")
    public ResponseEntity<AuthResponse<?>> registrar(@PathVariable Long turmaId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
            @Valid @RequestBody ChamadaRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(new AuthResponse<>("Chamada salva com sucesso!",
                chamadaService.registrar(turmaId, data, request, usuario(authentication))));
    }

    private Usuario usuario(Authentication authentication) {
        return ((UserDetailsImpl) authentication.getPrincipal()).getUsuario();
    }
}
