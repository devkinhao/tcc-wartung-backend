package com.compressor.inspecoes.controllers;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.compressor.inspecoes.model.Cidade;
import com.compressor.inspecoes.model.Empresa;
import com.compressor.inspecoes.model.enums.SeloAbvtexEnum;
import com.compressor.inspecoes.services.CidadeService;
import com.compressor.inspecoes.services.EmpresaService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/empresas")
public class EmpresaController {

	@Autowired
	private EmpresaService empresaService;
	private CidadeService cidadeService;

	// Converte a data de inserção para Timestamp (data atual)
	LocalDateTime now = LocalDateTime.now();
	Timestamp formattedDate = Timestamp.valueOf(now);

	public EmpresaController(EmpresaService empresaService, CidadeService cidadeService) {
		this.empresaService = empresaService;
		this.cidadeService = cidadeService;
	}

	@GetMapping("/add")
	public String showAddEmpresaForm(Model model) {
		model.addAttribute("empresa", new Empresa());
		model.addAttribute("cidades", cidadeService.findAll()); // Envia as cidades para o modelo
		model.addAttribute("selos", SeloAbvtexEnum.values()); // Passa os valores do ENUM para o modelo
		return "empresas/add";
	}

	@GetMapping
	public String listEmpresas(Model model) {
		model.addAttribute("empresas", empresaService.getAllEmpresas());
		model.addAttribute("cidades", cidadeService.findAll()); // Adicione as cidades ao modelo

		return "empresas/list";
	}

	@PostMapping("/save")
	public String saveEmpresa(@Valid @ModelAttribute Empresa empresa, BindingResult result, Model model) {
	    // Verifica se há erros de validação no formulário
	    if (result.hasErrors()) {
	        model.addAttribute("cidades", cidadeService.findAll());
	        model.addAttribute("selos", SeloAbvtexEnum.values());
	        result.getAllErrors().forEach(error -> System.out.println(error.getDefaultMessage()));
	        return "empresas/add";
	    }

	    // Validação: Verifica se a data de vencimento é maior que a data da última inspeção
	    
	    try {
			empresaService.validarDatas(empresa);
		} catch (IllegalArgumentException e) {
			model.addAttribute("erroData", e.getMessage());
            model.addAttribute("cidades", cidadeService.findAll());
            model.addAttribute("selos", SeloAbvtexEnum.values());
            return "empresas/add";
		}
	   

	    // Atribui a data de inserção à empresa
	    empresa.setDatInsercaoEmpresa(formattedDate);

	    // Salva a empresa
	    empresaService.saveEmpresa(empresa);

	    return "redirect:/empresas/cadastro/" + empresa.getCodEmpresa();
	}


	@GetMapping("/cadastro/{id}")
	public String showEmpresaDetails(@PathVariable int id, Model model) {
		Empresa empresa = empresaService.getEmpresaById(id);
		model.addAttribute("empresa", empresa);
		return "empresas/cadastro";
	}

	@GetMapping("/cadastro/{id}/edit")
	public String editEmpresa(@PathVariable int id, Model model) {
		Empresa empresa = empresaService.getEmpresaById(id);
		model.addAttribute("empresa", empresa);
		// Lista de cidades
		List<Cidade> cidades = cidadeService.findAll();
		model.addAttribute("cidades", cidades);

		model.addAttribute("selos", SeloAbvtexEnum.values());
	        
		return "empresas/edit";
	}

	@PostMapping("/cadastro/{id}/update")
	public String updateEmpresa(@PathVariable int id, @Valid @ModelAttribute Empresa empresa, BindingResult result, Model model) {
	    Empresa empresaExistente = empresaService.getEmpresaById(id);

	    // Verifica se há erros de validação no formulário
	    if (result.hasErrors()) {
	        model.addAttribute("cidades", cidadeService.findAll());
	        model.addAttribute("selos", SeloAbvtexEnum.values());
	        empresa.setCodEmpresa(id);
	        model.addAttribute("empresa", empresa);
	        return "empresas/edit";
	    }

	    // Validação: Verifica se a data de vencimento é maior que a data da última inspeção
	    try {
			empresaService.validarDatas(empresa);
		} catch (IllegalArgumentException e) {
			model.addAttribute("erroData", e.getMessage());
            model.addAttribute("cidades", cidadeService.findAll());
            model.addAttribute("selos", SeloAbvtexEnum.values());
            empresa.setCodEmpresa(id); // Garantir que o ID seja mantido
            model.addAttribute("empresa", empresa);
            return "empresas/edit";
		}

	    // Mantém a data de inserção da empresa, se ela já existir
	    if (empresaExistente != null) {
	        empresa.setDatInsercaoEmpresa(empresaExistente.getDatInsercaoEmpresa());
	    }

	    // Atualiza a data de alteração
	    empresa.setCodEmpresa(id);
	    empresa.setDatAlteracaoEmpresa(formattedDate);

	    // Salva a empresa
	    empresaService.saveEmpresa(empresa);

	    return "redirect:/empresas/cadastro/" + empresa.getCodEmpresa();
	}


	@PostMapping("/cadastro/{id}/delete")
	public String deleteEmpresa(@PathVariable int id) {
		empresaService.deleteEmpresa(id);
		return "redirect:/empresas";
	}
}