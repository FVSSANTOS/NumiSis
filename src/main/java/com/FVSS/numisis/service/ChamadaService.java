package com.FVSS.numisis.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.FVSS.numisis.domain.enums.StatusPresenca;
import com.FVSS.numisis.domain.model.Aula;
import com.FVSS.numisis.domain.model.HistoricoDisciplina;
import com.FVSS.numisis.domain.model.Presenca;
import com.FVSS.numisis.domain.model.Turma;
import com.FVSS.numisis.domain.model.Usuario;
import com.FVSS.numisis.dto.ChamadaDTO;
import com.FVSS.numisis.dto.ChamadaRequest;
import com.FVSS.numisis.dto.ChamadaResumoDTO;
import com.FVSS.numisis.exception.exceptions.NaoEncontradoException;
import com.FVSS.numisis.exception.exceptions.RegraNegocioException;
import com.FVSS.numisis.infrastructure.repository.AulaRepository;
import com.FVSS.numisis.infrastructure.repository.HistoricoDisciplinaRepository;
import com.FVSS.numisis.infrastructure.repository.TurmaRepository;

@Service
public class ChamadaService {

    private final AulaRepository aulaRepository;
    private final TurmaRepository turmaRepository;
    private final HistoricoDisciplinaRepository historicoRepository;
    private final AcessoTurmaService acessoTurma;

    public ChamadaService(AulaRepository aulaRepository, TurmaRepository turmaRepository,
            HistoricoDisciplinaRepository historicoRepository, AcessoTurmaService acessoTurma) {
        this.aulaRepository = aulaRepository;
        this.turmaRepository = turmaRepository;
        this.historicoRepository = historicoRepository;
        this.acessoTurma = acessoTurma;
    }

    @Transactional(readOnly = true)
    public Page<ChamadaResumoDTO> listar(Long turmaId, Usuario usuario, Pageable pageable) {
        buscarTurma(turmaId, usuario);
        // Ordem fixa (mais recente primeiro): o `sort` do cliente é ignorado.
        Pageable pagina = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
        return aulaRepository.findByTurma_IdOrderByDataDesc(turmaId, pagina).map(this::resumir);
    }

    @Transactional(readOnly = true)
    public ChamadaDTO buscar(Long turmaId, LocalDate data, Usuario usuario) {
        buscarTurma(turmaId, usuario);
        return aulaRepository.findByTurma_IdAndData(turmaId, data)
                .map(this::detalhar)
                .orElseGet(() -> new ChamadaDTO(turmaId, data, false, null, List.of()));
    }

    // Cria ou corrige a chamada da turma naquela data.
    @Transactional
    public ChamadaDTO registrar(Long turmaId, LocalDate data, ChamadaRequest request, Usuario usuario) {
        Turma turma = buscarTurma(turmaId, usuario);
        if (data.isAfter(LocalDate.now())) {
            throw new RegraNegocioException("Não é possível fazer a chamada de uma data futura");
        }

        Map<Long, HistoricoDisciplina> matriculados = historicoRepository.listarAlunosDaTurma(turmaId).stream()
                .collect(Collectors.toMap(HistoricoDisciplina::getId, Function.identity()));

        Aula aula = aulaRepository.findByTurma_IdAndData(turmaId, data).orElseGet(() -> {
            Aula nova = new Aula();
            nova.setTurma(turma);
            nova.setData(data);
            return nova;
        });
        Map<Long, Presenca> existentes = aula.getPresencas().stream()
                .collect(Collectors.toMap(presenca -> presenca.getHistorico().getId(), Function.identity()));

        List<Long> enviados = request.presencas().stream().map(ChamadaRequest.Item::historicoId).toList();
        if (enviados.stream().distinct().count() != enviados.size()) {
            throw new RegraNegocioException("A chamada tem aluno repetido");
        }
        if (!matriculados.keySet().containsAll(enviados)) {
            throw new RegraNegocioException("A chamada tem aluno que não pertence à turma");
        }
        // Chamada nova exige a turma inteira. Na correção, exige quem já constava
        // nela, para não obrigar a incluir quem entrou na turma depois.
        var obrigatorios = aula.getId() == null ? matriculados.keySet() : existentes.keySet();
        if (!enviados.containsAll(obrigatorios)) {
            throw new RegraNegocioException("A chamada precisa informar a situação de todos os alunos");
        }

        for (ChamadaRequest.Item item : request.presencas()) {
            Presenca presenca = existentes.get(item.historicoId());
            if (presenca == null) {
                presenca = new Presenca();
                presenca.setAula(aula);
                presenca.setHistorico(matriculados.get(item.historicoId()));
                aula.getPresencas().add(presenca);
            }
            presenca.setStatus(item.status());
            presenca.setObservacao(item.observacao());
        }

        aula.setRegistradoPor(usuario.getId());
        aula.setRegistradoEm(LocalDateTime.now());
        return detalhar(aulaRepository.save(aula));
    }

    private Turma buscarTurma(Long turmaId, Usuario usuario) {
        Turma turma = turmaRepository.findById(turmaId)
                .orElseThrow(() -> new NaoEncontradoException("Turma não encontrada"));
        acessoTurma.verificarProfessor(turma, usuario);
        return turma;
    }

    private ChamadaResumoDTO resumir(Aula aula) {
        long presentes = aula.getPresencas().stream()
                .filter(presenca -> presenca.getStatus() == StatusPresenca.PRESENTE)
                .count();
        return new ChamadaResumoDTO(aula.getData(), presentes, aula.getPresencas().size() - presentes);
    }

    private ChamadaDTO detalhar(Aula aula) {
        List<ChamadaDTO.Item> itens = aula.getPresencas().stream()
                .map(presenca -> new ChamadaDTO.Item(
                        presenca.getHistorico().getId(),
                        presenca.getHistorico().getAlunoId(),
                        presenca.getHistorico().getAlunoNome(),
                        presenca.getStatus(),
                        presenca.getObservacao()))
                .sorted(Comparator.comparing(ChamadaDTO.Item::alunoNome,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
        return new ChamadaDTO(aula.getTurma().getId(), aula.getData(), true, aula.getRegistradoEm(), itens);
    }
}
