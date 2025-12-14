package com.compressor.inspecoes.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.compressor.inspecoes.model.Servico;
import com.compressor.inspecoes.repositories.ServicoRepository;

@Service
public class ServicoService {

	@Autowired
	private final ServicoRepository servicoRepository;

	public ServicoService(ServicoRepository servicoRepository) {
		this.servicoRepository = servicoRepository;
	}

	public List<Servico> findAll() {
		return servicoRepository.findAll();
	}

}