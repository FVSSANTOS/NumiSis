package com.FVSS.numisis.service;

import org.springframework.stereotype.Service;

import com.FVSS.numisis.domain.enums.Role;
import com.FVSS.numisis.domain.model.Turma;
import com.FVSS.numisis.domain.model.Usuario;
import com.FVSS.numisis.exception.exceptions.NaoEncontradoException;
import com.FVSS.numisis.infrastructure.repository.ProfessorRepository;

@Service
public class AcessoTurmaService {

    private final ProfessorRepository professorRepository;

    public AcessoTurmaService(ProfessorRepository professorRepository) {
        this.professorRepository = professorRepository;
    }

    // Um PROFESSOR só acessa turmas que leciona. Responde "não encontrada" para
    // não revelar a existência da turma de outro professor.
    public void verificarProfessor(Turma turma, Usuario usuario) {
        if (usuario.getRole() != Role.PROFESSOR) {
            return;
        }
        Long professorId = professorRepository.findByUsuarioId(usuario.getId())
                .orElseThrow(() -> new NaoEncontradoException("Professor não encontrado para o usuário logado"))
                .getId();
        if (turma == null || !professorId.equals(turma.getProfessorId())) {
            throw new NaoEncontradoException("Turma não encontrada");
        }
    }
}
