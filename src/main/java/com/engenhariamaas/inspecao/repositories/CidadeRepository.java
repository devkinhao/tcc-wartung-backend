package com.engenhariamaas.inspecao.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.engenhariamaas.inspecao.model.Cidade;

@Repository
public interface CidadeRepository extends JpaRepository<Cidade, Integer> {
}