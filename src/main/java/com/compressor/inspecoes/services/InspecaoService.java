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
        return inspecaoRepository.findByEmpresa(empresa);
    }
    
    public Inspecao saveInspecao(Inspecao inspecao) {
        return inspecaoRepository.save(inspecao);
    }
    
    public void deleteInspecao(int id) {
        inspecaoRepository.deleteById(id);
    }
}

