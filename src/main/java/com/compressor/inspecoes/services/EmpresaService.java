package com.compressor.inspecoes.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.compressor.inspecoes.model.Empresa;
import com.compressor.inspecoes.repositories.EmpresaRepository;

@Service
@Transactional
public class EmpresaService {

	@Autowired
	private EmpresaRepository empresaRepository;

	public List<Empresa> getAllEmpresas() {
		return empresaRepository.findAllByOrderByDatProximaInspecaoAsc();
	}

	public Empresa getEmpresaById(int id) {
		return empresaRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Empresa não encontrada: " + id));
	}

	public void saveEmpresa(Empresa empresa) {
		validarDatas(empresa);
		validarCnpj(empresa.getNumCnpjCliente());
		empresaRepository.save(empresa);
	}

	public void deleteEmpresa(int id) {
		empresaRepository.deleteById(id);
	}

	// Valida se a data da próxima inspeção é inferior a data da última inspeção
	public void validarDatas(Empresa empresa) {
		if (empresa.getDatProximaInspecao() != null && empresa.getDatUltimaInspecao() != null) {
			if (empresa.getDatProximaInspecao().isBefore(empresa.getDatUltimaInspecao())) {
				throw new IllegalArgumentException(
						"A data de vencimento deve ser maior que a data da última inspeção.");
			}
		}
	}
	
	// Valida se o CNPJ já está cadastrado
    public void validarCnpj(String cnpj) {
        if (empresaRepository.existsByNumCnpjCliente(cnpj)) {
            throw new IllegalArgumentException("O CNPJ informado já está cadastrado: " + cnpj);
        }
    }

}
