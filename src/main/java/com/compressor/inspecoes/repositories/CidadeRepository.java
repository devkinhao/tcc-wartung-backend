package com.compressor.inspecoes.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.compressor.inspecoes.model.Cidade;

@Repository
public interface CidadeRepository extends JpaRepository<Cidade, Integer> {
}