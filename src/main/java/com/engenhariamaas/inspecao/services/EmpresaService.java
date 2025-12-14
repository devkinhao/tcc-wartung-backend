package com.engenhariamaas.inspecao.services;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.engenhariamaas.inspecao.dtos.EmpresaComDadosDTO;
import com.engenhariamaas.inspecao.model.Empresa;
import com.engenhariamaas.inspecao.model.enums.SeloAbvtexEnum;
import com.engenhariamaas.inspecao.repositories.EmpresaRepository;
import com.engenhariamaas.inspecao.repositories.InspecaoRepository;

@Service
@Transactional
public class EmpresaService {

	@Autowired
	private EmpresaRepository empresaRepository;

	@Autowired
	private InspecaoRepository inspecaoRepository;

	public Empresa getEmpresaById(int id) {
		return empresaRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Empresa não encontrada: " + id));
	}

	public void saveEmpresa(Empresa empresa) {
		
		if (empresa.getTipSeloAbvtex() == null) {
			throw new IllegalArgumentException("O tipo do selo ABVTEX deve ser informado!");
		} else if(empresa.getCidade() == null) {
			throw new IllegalArgumentException("A cidade deve ser informada!");
		}
		
		validarCnpj(empresa.getNumCnpjCliente());
		
		if (empresa.getDatInsercaoEmpresa() == null) {
			empresa.setDatInsercaoEmpresa(Timestamp.valueOf(LocalDateTime.now()));
		}
		empresaRepository.save(empresa);
	}

	public void updateEmpresa(Empresa empresa) {
		// Garante que a data de alteração seja atribuída
		empresa.setDatAlteracaoEmpresa(Timestamp.valueOf(LocalDateTime.now()));

		// Atualiza a empresa no banco de dados
		empresaRepository.save(empresa);
	}

	public void deleteEmpresa(int id) {
		Empresa empresa = empresaRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Empresa não encontrada"));

		// Verificar se existem inspeções associadas
		if (inspecaoRepository.existsByEmpresaCodEmpresa(id)) {
			throw new IllegalArgumentException("Não é possível excluir a empresa porque há inspeções associadas.");
		}

		// Excluir a empresa
		empresaRepository.delete(empresa);
	}

	// Valida se o CNPJ já está cadastrado
	public void validarCnpj(String cnpj) {
		if (empresaRepository.existsByNumCnpjCliente(cnpj)) {
			throw new IllegalArgumentException("O CNPJ informado já está cadastrado: " + cnpj);
		}
	}

	public List<EmpresaComDadosDTO> getEmpresasComDados() {
	    List<Object[]> results = empresaRepository.findEmpresasComDados();
	    return results.stream()
	            .map(row -> {
	                SeloAbvtexEnum selo = row[5] != null ? SeloAbvtexEnum.valueOf((String) row[5]) : null;
	                return new EmpresaComDadosDTO(
	                        (Integer) row[0], 
	                        (String) row[1], 
	                        (String) row[2], 
	                        (String) row[3],
	                        (Boolean) row[4], 
	                        selo, // Converte o valor de String para SeloAbvtexEnum
	                        row[6] != null ? ((java.sql.Date) row[6]).toLocalDate() : null,
	                        (Long) row[7]
	                );
	            })
	            .toList();
	}


}
