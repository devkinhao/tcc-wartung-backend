package com.compressor.inspecoes.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.compressor.inspecoes.model.Empresa;
import com.compressor.inspecoes.model.Inspecao;
import com.compressor.inspecoes.repositories.InspecaoRepository;

@Service
public class InspecaoService {

    @Autowired
    private InspecaoRepository inspecaoRepository;

    @Autowired
    private EmpresaService empresaService;

    // Método para retornar todas as inspeções de uma empresa
    public List<Inspecao> obterInspecoesPorEmpresa(Integer codEmpresa) {
        // Buscar a empresa usando o código
        Empresa empresa = empresaService.getEmpresaById(codEmpresa);

        // Buscar as inspeções vinculadas à empresa
        return inspecaoRepository.findByEmpresaOrderByLogAtivoInativoDescDatVencimentoInspecaoAsc(empresa);
    }
    
    public Inspecao saveInspecao(Inspecao inspecao) {
    	validarDatas(inspecao);
        return inspecaoRepository.save(inspecao);
    }
    
    public Inspecao updateInspecao(Inspecao inspecao) {
    	validarDatas(inspecao);
        return inspecaoRepository.save(inspecao);
    }
    
    public void deleteInspecao(int id) {
        inspecaoRepository.deleteById(id);
    }
    
 // Valida se a data da próxima inspeção é inferior a data da última inspeção
 	public void validarDatas(Inspecao inspecao) {
 		if (inspecao.getDatInspecao() != null && inspecao.getDatVencimentoInspecao() != null) {
 			if (inspecao.getDatVencimentoInspecao().isBefore(inspecao.getDatInspecao())) {
 				throw new IllegalArgumentException(
 						"A data de vencimento deve ser maior que a data da inspeção.");
 			}
 		}
 	}
}

