package com.compressor.inspecoes.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.compressor.inspecoes.model.Inspecao;
import com.compressor.inspecoes.model.InspecaoDocumento;
import com.compressor.inspecoes.repositories.InspecaoDocumentoRepository;
import com.compressor.inspecoes.repositories.InspecaoRepository;

@Service
@Transactional
public class InspecaoDocumentoService {

	@Autowired
	private InspecaoRepository inspecaoRepository;

	@Autowired
	private InspecaoDocumentoRepository inspecaoDocumentoRepository;

	// Método para obter documentos de uma inspeção
	public List<InspecaoDocumento> obterDocumentosPorInspecao(Integer inspecaoId) {
		// Buscar a inspeção usando o ID
		Inspecao inspecao = inspecaoRepository.findById(inspecaoId)
				.orElseThrow(() -> new IllegalArgumentException("Inspecao não encontrada"));

		// Buscar os documentos vinculados à inspeção
		return inspecaoDocumentoRepository.findByInspecao(inspecao);
	}

	public InspecaoDocumento saveDocumentoInspecao(InspecaoDocumento inspecaoDocumento) {
		return inspecaoDocumentoRepository.save(inspecaoDocumento);
	}

	public void deleteDocumentoInspecao(int id) {
		inspecaoDocumentoRepository.deleteById(id);
	}
}