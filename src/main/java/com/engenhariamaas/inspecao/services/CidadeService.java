package com.engenhariamaas.inspecao.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.engenhariamaas.inspecao.model.Cidade;
import com.engenhariamaas.inspecao.repositories.CidadeRepository;

@Service
public class CidadeService {

	@Autowired
    private final CidadeRepository cidadeRepository;

    public CidadeService(CidadeRepository cidadeRepository) {
        this.cidadeRepository = cidadeRepository;
    }

    public List<Cidade> findAll() {
        return cidadeRepository.findAll();
    }
}

