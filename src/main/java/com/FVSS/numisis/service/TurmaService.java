package com.FVSS.numisis.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.FVSS.numisis.domain.enums.Role;
import com.FVSS.numisis.domain.model.Turma;
import com.FVSS.numisis.domain.model.Usuario;
import com.FVSS.numisis.exception.exceptions.NaoEncontradoException;
import com.FVSS.numisis.infrastructure.repository.AlunoRepository;
import com.FVSS.numisis.infrastructure.repository.AulaRepository;
import com.FVSS.numisis.infrastructure.repository.ProfessorRepository;
import com.FVSS.numisis.infrastructure.repository.TurmaRepository;

@Service
public class TurmaService {

    private final TurmaRepository turmaRepository;
    private final ProfessorRepository professorRepository;
    private final AlunoRepository alunoRepository;

    private final AulaRepository aulaRepository;
    private final AcessoTurmaService acessoTurma;

    public TurmaService(TurmaRepository turmaRepository, ProfessorRepository professorRepository,
            AlunoRepository alunoRepository, AulaRepository aulaRepository, AcessoTurmaService acessoTurma) {
        this.aulaRepository = aulaRepository;
        this.acessoTurma = acessoTurma;
        this.turmaRepository = turmaRepository;
        this.professorRepository = professorRepository;
        this.alunoRepository = alunoRepository;
    }

    public Turma salvar(Turma turma) {
        return turmaRepository.save(turma);
    }

    public Page<Turma> listarTodos(Pageable pageable) {
        return turmaRepository.findAll(pageable);
    }

    public Page<Turma> listarPorPessoa(Long pessoaId, Pageable pageable) {
        return turmaRepository.findByPessoaId(pessoaId, pageable);
    }


    public Page<Turma> listarDoUsuarioLogado(Usuario usuario, Pageable pageable) {
        Long pessoaId;

        if (usuario.getRole() == Role.PROFESSOR) {
            pessoaId = professorRepository.findByUsuarioId(usuario.getId())
                    .orElseThrow(() -> new NaoEncontradoException("Professor não encontrado para o usuário logado"))
                    .getId();
        } else if (usuario.getRole() == Role.ALUNO) {
            pessoaId = alunoRepository.findByUsuarioId(usuario.getId())
                    .orElseThrow(() -> new NaoEncontradoException("Aluno não encontrado para o usuário logado"))
                    .getId();
        } else {
            throw new NaoEncontradoException("Usuário logado não possui turmas vinculadas.");
        }

        return turmaRepository.findByPessoaId(pessoaId, pageable);
    }

    public Optional<Turma> buscarPorId(Long id) {
        return turmaRepository.findById(id);
    }

    // Usado por GET /api/turmas/{id}: um PROFESSOR só pode abrir turmas que
    // leciona — não aceita ver a turma de outro professor trocando o id na URL.
    public Turma buscarPorId(Long id, Usuario usuario) {
        Turma turma = turmaRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Turma não encontrada com id: " + id));

        acessoTurma.verificarProfessor(turma, usuario);

        return turma;
    }

    // Se a turma ainda tiver alunos, a exclusão falha e as aulas são mantidas.
    @Transactional
    public void deletarPorId(Long id) {
        aulaRepository.deleteAll(aulaRepository.findByTurma_Id(id));
        turmaRepository.deleteById(id);
    }
}
