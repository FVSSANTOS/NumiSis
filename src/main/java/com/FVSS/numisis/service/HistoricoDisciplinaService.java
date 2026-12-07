package com.FVSS.numisis.service;

import java.util.List;
import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.FVSS.numisis.domain.enums.Role;
import com.FVSS.numisis.domain.enums.StatusPresenca;
import com.FVSS.numisis.domain.model.HistoricoDisciplina;
import com.FVSS.numisis.domain.model.Presenca;
import com.FVSS.numisis.domain.model.Usuario;
import com.FVSS.numisis.dto.FrequenciaDTO;
import com.FVSS.numisis.exception.exceptions.NaoEncontradoException;
import com.FVSS.numisis.exception.exceptions.RegraNegocioException;
import com.FVSS.numisis.infrastructure.repository.AlunoRepository;
import com.FVSS.numisis.infrastructure.repository.HistoricoDisciplinaRepository;
import com.FVSS.numisis.infrastructure.repository.PresencaRepository;
import com.FVSS.numisis.infrastructure.repository.TurmaRepository;

@Service
public class HistoricoDisciplinaService {

    private final HistoricoDisciplinaRepository historicoDisciplinaRepository;
    private final AlunoRepository alunoRepository;

    private final TurmaRepository turmaRepository;
    private final PresencaRepository presencaRepository;
    private final AcessoTurmaService acessoTurma;

    public HistoricoDisciplinaService(HistoricoDisciplinaRepository historicoDisciplinaRepository,
            AlunoRepository alunoRepository, TurmaRepository turmaRepository,
            PresencaRepository presencaRepository, AcessoTurmaService acessoTurma) {
        this.historicoDisciplinaRepository = historicoDisciplinaRepository;
        this.alunoRepository = alunoRepository;
        this.turmaRepository = turmaRepository;
        this.presencaRepository = presencaRepository;
        this.acessoTurma = acessoTurma;
    }

    public HistoricoDisciplina salvar(HistoricoDisciplina historicoDisciplina) {
        return historicoDisciplinaRepository.save(historicoDisciplina);
    }

    // PROFESSOR altera só notas e situação, e só em turma que leciona. A turma
    // verificada é a gravada no banco, nunca a enviada na requisição.
    @Transactional
    public HistoricoDisciplina atualizar(Long id, HistoricoDisciplina dados, Usuario usuario) {
        HistoricoDisciplina atual = buscarPorId(id, usuario);

        Long alunoId = dados.getAlunoId();
        Long turmaId = dados.getTurma() != null ? dados.getTurma().getId() : null;
        Long turmaAtualId = atual.getTurma() != null ? atual.getTurma().getId() : null;

        if (usuario.getRole() == Role.PROFESSOR) {
            if ((alunoId != null && !alunoId.equals(atual.getAlunoId()))
                    || (turmaId != null && !turmaId.equals(turmaAtualId))) {
                throw new RegraNegocioException("Professor não pode alterar o aluno ou a turma do registro");
            }
        } else if (!Objects.equals(alunoId, atual.getAlunoId()) || !Objects.equals(turmaId, turmaAtualId)) {
            if (presencaRepository.existeDoHistorico(id)) {
                throw new RegraNegocioException("Não é possível trocar o aluno ou a turma de um registro com chamadas");
            }
            atual.setAluno(alunoId != null ? alunoRepository.getReferenceById(alunoId) : null);
            atual.setTurma(turmaId != null ? turmaRepository.getReferenceById(turmaId) : null);
        }

        atual.setNota1(dados.getNota1());
        atual.setNota2(dados.getNota2());
        atual.setSituacao(dados.getSituacao());
        return atual;
    }

    public Page<HistoricoDisciplina> listarTodos(Pageable pageable) {
        return historicoDisciplinaRepository.findAll(pageable);
    }

    public Page<HistoricoDisciplina> listarPorAluno(Long alunoId, Pageable pageable) {
        return historicoDisciplinaRepository.findByAlunoId(alunoId, pageable);
    }

    // Resolve o Aluno a partir do Usuario do JWT — nunca aceita um alunoId vindo
    // do cliente, mesmo racional de TurmaService.listarDoUsuarioLogado.
    public Page<HistoricoDisciplina> listarDoUsuarioLogado(Usuario usuario, Pageable pageable) {
        return historicoDisciplinaRepository.findByAlunoId(alunoIdDe(usuario), pageable);
    }

    @Transactional(readOnly = true)
    public Page<HistoricoDisciplina> listarPorTurma(Long turmaId, Usuario usuario, Pageable pageable) {
        if (usuario.getRole() == Role.PROFESSOR) {
            acessoTurma.verificarProfessor(turmaRepository.findById(turmaId).orElse(null), usuario);
        }
        return historicoDisciplinaRepository.findByTurmaId(turmaId, pageable);
    }

    @Transactional(readOnly = true)
    public HistoricoDisciplina buscarPorId(Long id, Usuario usuario) {
        HistoricoDisciplina historico = historicoDisciplinaRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Histórico não encontrado"));
        acessoTurma.verificarProfessor(historico.getTurma(), usuario);
        return historico;
    }

    // ADMIN, professor da turma ou o próprio aluno.
    @Transactional(readOnly = true)
    public FrequenciaDTO frequencia(Long id, Usuario usuario) {
        HistoricoDisciplina historico = buscarPorId(id, usuario);
        if (usuario.getRole() == Role.ALUNO && !alunoIdDe(usuario).equals(historico.getAlunoId())) {
            throw new NaoEncontradoException("Histórico não encontrado");
        }

        List<Presenca> presencas = presencaRepository.listarDoHistorico(id);
        long justificadas = presencas.stream()
                .filter(presenca -> presenca.getStatus() == StatusPresenca.FALTA_JUSTIFICADA)
                .count();
        long faltas = presencas.stream()
                .filter(presenca -> presenca.getStatus() != StatusPresenca.PRESENTE)
                .count();

        return new FrequenciaDTO(id, presencas.size(), faltas, justificadas, presencas.stream()
                .map(presenca -> new FrequenciaDTO.Item(
                        presenca.getAula().getData(), presenca.getStatus(), presenca.getObservacao()))
                .toList());
    }

    @Transactional
    public void deletarPorId(Long id) {
        presencaRepository.excluirDoHistorico(id);
        historicoDisciplinaRepository.deleteById(id);
    }

    private Long alunoIdDe(Usuario usuario) {
        return alunoRepository.findByUsuarioId(usuario.getId())
                .orElseThrow(() -> new NaoEncontradoException("Aluno não encontrado para o usuário logado"))
                .getId();
    }
}
