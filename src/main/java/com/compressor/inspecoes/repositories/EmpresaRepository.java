package com.compressor.inspecoes.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.compressor.inspecoes.model.Empresa;

@Repository
public interface EmpresaRepository extends JpaRepository<Empresa, Integer> {

	List<Empresa> findAllByOrderByDatProximaInspecaoAsc();
	
	boolean existsByNumCnpjCliente(String numCnpjCliente);

}