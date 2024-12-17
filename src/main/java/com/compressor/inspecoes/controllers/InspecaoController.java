package com.compressor.inspecoes.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.compressor.inspecoes.model.Empresa;
import com.compressor.inspecoes.model.Inspecao;
import com.compressor.inspecoes.services.EmpresaService;
import com.compressor.inspecoes.services.InspecaoService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/inspecao")
public class InspecaoController {

    @Autowired
    private InspecaoService inspecaoService;

    @Autowired
    private EmpresaService empresaService;

    @GetMapping("/cadastro/{empresaId}")
    public String mostrarFormularioCadastro(@PathVariable int empresaId, Model model) {
        Empresa empresa = empresaService.getEmpresaById(empresaId);
        model.addAttribute("empresa", empresa);
        model.addAttribute("inspecao", new Inspecao()); // Modelo vazio para criar uma nova inspeção
        return "inspecao/cadastro"; // Página para cadastro da inspeção
    }

    @PostMapping("/cadastro/{empresaId}")
    public String cadastrarInspecao(@PathVariable int empresaId, @Valid @ModelAttribute Inspecao inspecao, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("erro", "Erro ao adicionar a inspeção.");
            return "inspecao/cadastro";
        }

        // Associar a empresa ao cadastro da inspeção
        Empresa empresa = empresaService.getEmpresaById(empresaId);
        inspecao.setEmpresa(empresa);
        
        // Salvar a inspeção
        inspecaoService.saveInspecao(inspecao);

        return "redirect:/inspecao/{empresaId}/inspecoes"; // Redireciona para a lista de inspeções
    }
}

