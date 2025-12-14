package com.engenhariamaas.inspecao.services;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.engenhariamaas.inspecao.model.Empresa;
import com.engenhariamaas.inspecao.model.Inspecao;
import com.engenhariamaas.inspecao.repositories.InspecaoDocumentoRepository;
import com.engenhariamaas.inspecao.repositories.InspecaoRepository;

@Service
@Transactional
public class InspecaoService {

    @Autowired
    private InspecaoRepository inspecaoRepository;
    @Autowired
    private InspecaoDocumentoRepository inspecaoDocumentoRepository;

    @Autowired
    private EmpresaService empresaService;

    
    public Inspecao getInspecaoById(int id) {
    	return inspecaoRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Inspeção não encontrada: " + id));
    }
    
    // Método para retornar todas as inspeções de uma empresa
    public List<Inspecao> obterInspecoesPorEmpresa(Integer codEmpresa) {
        // Buscar a empresa usando o código
        Empresa empresa = empresaService.getEmpresaById(codEmpresa);

        // Buscar as inspeções vinculadas à empresa
        return inspecaoRepository.findByEmpresaOrderByLogAtivoInativoDescDatVencimentoInspecaoAsc(empresa);
    }
    
    public void saveInspecao(Inspecao inspecao) {
    	if (inspecao == null || inspecao.getEmpresa() == null) {
            throw new IllegalArgumentException("Inspeção ou empresa associada não pode ser nula.");
        }
    	
    	if (inspecao.getDatInsercaoInspecao() == null) {
			inspecao.setDatInsercaoInspecao(Timestamp.valueOf(LocalDateTime.now()));
		}
    	
    	if(inspecao.getServico() == null) {
    		throw new IllegalArgumentException("O serviço da inspeção deve ser informado!");
    	}
    	
    	validarDatas(inspecao);
        inspecaoRepository.save(inspecao);
    }
    
    public void updateInspecao(Inspecao inspecao) {
    	if (inspecao == null || inspecao.getEmpresa() == null) {
            throw new IllegalArgumentException("Inspeção ou empresa associada não pode ser nula.");
        }
    	validarDatas(inspecao);
    	
    	inspecao.setDatAlteracaoInspecao(Timestamp.valueOf(LocalDateTime.now()));
        inspecaoRepository.save(inspecao);
    }
    
    public void deleteInspecao(int id) {
    	
    	Inspecao inspecao = inspecaoRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Inspeção não encontrada"));

		// Verificar se existem inspeções associadas
		if (inspecaoDocumentoRepository.existsByInspecaoCodInspecao(id)) {
			throw new IllegalArgumentException("Não é possível excluir a inspeção porque há documentos associados.");
		}
    	
        inspecaoRepository.delete(inspecao);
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

