package com.engenhariamaas.inspecao.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.engenhariamaas.inspecao.model.Servico;

@Repository
public interface ServicoRepository extends JpaRepository<Servico, Integer> {
}