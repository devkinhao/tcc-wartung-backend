package com.engenhariamaas.inspecao.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.engenhariamaas.inspecao.model.Empresa;

@Repository
public interface EmpresaRepository extends JpaRepository<Empresa, Integer> {

	boolean existsByNumCnpjCliente(String numCnpjCliente);
	
	@Query(value = """
		    SELECT 
		        e.cod_empresa AS codEmpresa,
		        e.nom_razao_social AS nomRazaoSocial,
		        e.num_cnpj_cliente AS numCnpjCliente,
		        c.nom_cidade AS nomCidade,
		        e.log_cliente AS logCliente,
		        e.tip_selo_abvtex AS tipSeloAbvtex,
		        MIN(CASE WHEN i.log_ativo_inativo = true THEN i.dat_vencimento_inspecao END) AS menorDataVencimento,
		        COUNT(CASE WHEN i.log_ativo_inativo = true THEN 1 END) AS totalInspecoesAtivas
		    FROM 
		        empresa e
		    LEFT JOIN 
		        inspecao i ON e.cod_empresa = i.cod_empresa
		    LEFT JOIN 
		        cidade c ON e.cod_cidade = c.cod_cidade
		    GROUP BY 
		        e.cod_empresa, e.nom_razao_social, e.num_cnpj_cliente, c.nom_cidade, e.log_cliente, e.tip_selo_abvtex
		    ORDER BY menorDataVencimento ASC, e.log_cliente DESC
		""", nativeQuery = true)
		List<Object[]> findEmpresasComDados();
}