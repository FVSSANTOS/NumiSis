package com.FVSS.numisis.service;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.FVSS.numisis.domain.model.Aviso;
import com.FVSS.numisis.dto.AvisoDTO;
import com.FVSS.numisis.exception.exceptions.NaoEncontradoException;
import com.FVSS.numisis.exception.exceptions.RegraNegocioException;
import com.FVSS.numisis.infrastructure.repository.AvisoRepository;

@Service
public class AvisoService {

	private static final String PASTA_IMAGENS = "avisos";

	private final AvisoRepository avisoRepository;
	private final R2StorageService storage;

	public AvisoService(AvisoRepository avisoRepository, R2StorageService storage) {
		this.avisoRepository = avisoRepository;
		this.storage = storage;
	}

	public AvisoDTO criar(String titulo, String conteudo, MultipartFile imagem) {
		validarTitulo(titulo);

		Aviso aviso = new Aviso();
		aviso.setTitulo(titulo.trim());
		aviso.setConteudo(conteudo);
		aviso.setDataPublicacao(LocalDateTime.now());
		if (temArquivo(imagem)) {
			aviso.setImagemChave(storage.upload(imagem, PASTA_IMAGENS));
		}

		try {
			return paraDTO(avisoRepository.save(aviso));
		} catch (RuntimeException e) {
			storage.deletar(aviso.getImagemChave());
			throw e;
		}
	}

	public AvisoDTO atualizar(Long id, String titulo, String conteudo, MultipartFile imagem) {
		validarTitulo(titulo);
		Aviso aviso = buscarEntidade(id);

		aviso.setTitulo(titulo.trim());
		aviso.setConteudo(conteudo);

		String chaveAntiga = aviso.getImagemChave();
		if (temArquivo(imagem)) {
			aviso.setImagemChave(storage.upload(imagem, PASTA_IMAGENS));
		}

		Aviso salvo = avisoRepository.save(aviso);
		if (temArquivo(imagem)) {
			storage.deletar(chaveAntiga);
		}

		try {
			return paraDTO(salvo);
		} catch (RuntimeException e) {
			storage.deletar(aviso.getImagemChave());
			throw e;
		}
	}

	public Page<AvisoDTO> listar(Pageable pageable) {
		return avisoRepository.findAll(pageable).map(this::paraDTO);
	}

	public AvisoDTO buscarPorId(Long id) {
		return paraDTO(buscarEntidade(id));
	}

	public void remover(Long id) {
		Aviso aviso = buscarEntidade(id);
		avisoRepository.delete(aviso);
		storage.deletar(aviso.getImagemChave());
	}

	private Aviso buscarEntidade(Long id) {
		return avisoRepository.findById(id)
				.orElseThrow(() -> new NaoEncontradoException("Aviso não encontrado com id: " + id));
	}

	private void validarTitulo(String titulo) {
		if (titulo == null || titulo.isBlank()) {
			throw new RegraNegocioException("O título do aviso é obrigatório.");
		}
	}

	private boolean temArquivo(MultipartFile arquivo) {
		return arquivo != null && !arquivo.isEmpty();
	}

	private AvisoDTO paraDTO(Aviso aviso) {
		return new AvisoDTO(
				aviso.getId(),
				aviso.getTitulo(),
				aviso.getConteudo(),
				storage.montarUrl(aviso.getImagemChave()),
				aviso.getDataPublicacao());
	}
}
