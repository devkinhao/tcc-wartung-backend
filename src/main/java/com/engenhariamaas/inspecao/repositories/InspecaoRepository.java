package com.engenhariamaas.inspecao.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.engenhariamaas.inspecao.model.Empresa;
import com.engenhariamaas.inspecao.model.Inspecao;

@Repository
public interface InspecaoRepository extends JpaRepository<Inspecao, Integer> {

	List<Inspecao> findByEmpresaOrderByLogAtivoInativoDescDatVencimentoInspecaoAsc(Empresa empresa);
    
    boolean existsByEmpresaCodEmpresa(int codEmpresa);

    long countByEmpresa(Empresa empresa);
}