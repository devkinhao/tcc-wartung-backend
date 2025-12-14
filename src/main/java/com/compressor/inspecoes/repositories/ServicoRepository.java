package com.compressor.inspecoes.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.compressor.inspecoes.model.Servico;

@Repository
public interface ServicoRepository extends JpaRepository<Servico, Integer> {
}