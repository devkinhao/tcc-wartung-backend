package com.engenhariamaas.inspecao.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.engenhariamaas.inspecao.model.Inspecao;
import com.engenhariamaas.inspecao.model.InspecaoDocumento;
import com.engenhariamaas.inspecao.repositories.InspecaoDocumentoRepository;
import com.engenhariamaas.inspecao.repositories.InspecaoRepository;

@Service
@Transactional
public class InspecaoDocumentoService {

	@Autowired
	private InspecaoRepository inspecaoRepository;

	@Autowired
	private InspecaoDocumentoRepository inspecaoDocumentoRepository;
	
	public InspecaoDocumento getInspecaoDocumentoById(int id) {
    	return inspecaoDocumentoRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Documento não encontrado: " + id));
    }

	// Método para obter documentos de uma inspeção
	public List<InspecaoDocumento> obterDocumentosPorInspecao(Integer inspecaoId) {
		// Buscar a inspeção usando o ID
		Inspecao inspecao = inspecaoRepository.findById(inspecaoId)
				.orElseThrow(() -> new IllegalArgumentException("Inspecao não encontrada"));

		// Buscar os documentos vinculados à inspeção
		return inspecaoDocumentoRepository.findByInspecaoOrderByDatUploadArquivoDesc(inspecao);
	}

	public InspecaoDocumento saveDocumentoInspecao(InspecaoDocumento inspecaoDocumento) {
		return inspecaoDocumentoRepository.save(inspecaoDocumento);
	}

	public void deleteDocumentoInspecao(int id) {
		inspecaoDocumentoRepository.deleteById(id);
	}
}