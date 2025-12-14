package com.engenhariamaas.inspecao.controllers;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.engenhariamaas.inspecao.model.Empresa;
import com.engenhariamaas.inspecao.model.Inspecao;
import com.engenhariamaas.inspecao.model.enums.SeloAbvtexEnum;
import com.engenhariamaas.inspecao.services.CidadeService;
import com.engenhariamaas.inspecao.services.EmpresaService;
import com.engenhariamaas.inspecao.services.InspecaoService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/empresas")
public class EmpresaController {

	private static final Logger logger = LoggerFactory.getLogger(EmpresaController.class);

	@Autowired
	private EmpresaService empresaService;
	@Autowired
	private CidadeService cidadeService;
	@Autowired
	private InspecaoService inspecaoService;

	public EmpresaController(EmpresaService empresaService, CidadeService cidadeService) {
		this.empresaService = empresaService;
		this.cidadeService = cidadeService;
	}

	// Métodos para operações CRUD nas empresas

	@GetMapping
	public String listarEmpresas(Model model) {
		model.addAttribute("empresasComDados", empresaService.getEmpresasComDados());
		model.addAttribute("cidades", cidadeService.findAll()); // Adicione as cidades ao modelo

		return "empresas/listaEmpresasView";
	}

	@GetMapping("/add")
	public String mostrarFormularioAdicaoEmpresa(Model model) {
		prepararModelEmpresa(model, 0, new Empresa()); // Passa 0 como ID e uma nova instância de Empresa
		return "empresas/adicionarEmpresaView";
	}

	@PostMapping("/save")
	public String salvarEmpresa(@Valid @ModelAttribute Empresa empresa, BindingResult result, Model model, RedirectAttributes redirectAttributes) {
		if (result.hasErrors()) {
			prepararModelEmpresa(model, 0, empresa);
			return "empresas/adicionarEmpresaView";
		}

		try {
			empresaService.saveEmpresa(empresa);
			 // Adicionar mensagem de sucesso no atributo de redirecionamento
	        redirectAttributes.addFlashAttribute("sucesso", "Empresa cadastrada com sucesso!");
			logger.info("Empresa criada com sucesso! Dados da empresa: {}", empresa);
		} catch (IllegalArgumentException e) {
			model.addAttribute("erro", "Erro ao cadastrar a empresa: " + e.getMessage());
			prepararModelEmpresa(model, 0, empresa);
			String errorMessage = "Erro ao cadastrar a empresa: " + e.getMessage();
			logger.error(errorMessage, e); // Registra o erro com stack trace
			return "empresas/adicionarEmpresaView";
		}

		return "redirect:/empresas/cadastro/" + empresa.getCodEmpresa();
	}

	@GetMapping("/cadastro/{id}")
	public String mostrarDetalhesEmpresa(@PathVariable int id, Model model) {
		Empresa empresa = empresaService.getEmpresaById(id);
		if (empresa == null) {
			throw new IllegalArgumentException("Empresa não encontrada.");
		}
		List<Inspecao> inspecoes = inspecaoService.obterInspecoesPorEmpresa(id);

		model.addAttribute("empresa", empresa);
		model.addAttribute("inspecoes", inspecoes);
		
		return "empresas/detalhesEmpresaView";
	}

	@GetMapping("/cadastro/{id}/edit")
	public String mostrarFormularioEdicaoEmpresa(@PathVariable int id, Model model) {
		prepararModelEmpresa(model, id, empresaService.getEmpresaById(id));
		return "empresas/editarEmpresaView";
	}

	@PostMapping("/cadastro/{id}/update")
	public String atualizarEmpresa(@PathVariable int id, @Valid @ModelAttribute Empresa empresa, BindingResult result,
			Model model, RedirectAttributes redirectAttributes) {
		// Verifica se há erros de validação no formulário (validações do @Valid)
		if (result.hasErrors()) {
			prepararModelEmpresa(model, id, empresa);
			return "empresas/editarEmpresaView";
		}

		try {
			Empresa empresaExistente = empresaService.getEmpresaById(id);

			// Mantém a data de inserção da empresa existente
			if (empresaExistente != null) {
				empresa.setDatInsercaoEmpresa(empresaExistente.getDatInsercaoEmpresa());
			}

			// Define o ID para a empresa
			empresa.setCodEmpresa(id);

			// Salva a empresa com validações internas no Service
			empresaService.updateEmpresa(empresa);
			logger.info("Empresa atualizada com sucesso! Novos dados da empresa: {}", empresa);
			// Adicionar mensagem de sucesso no atributo de redirecionamento
	        redirectAttributes.addFlashAttribute("sucesso", "Empresa atualizada com sucesso!");

		} catch (IllegalArgumentException e) {
			// Captura erros de validação do Service e retorna para a página de edição
			model.addAttribute("erro", "Erro ao atualizar a empresa: " + e.getMessage());
			prepararModelEmpresa(model, id, empresa);
			String errorMessage = "Erro ao atualizar a empresa com ID " + id + ": " + e.getMessage();
			logger.error(errorMessage, e); // Registra o erro com stack trace
			return "empresas/editarEmpresaView";
		}

		return "redirect:/empresas/cadastro/" + empresa.getCodEmpresa();
	}

	@PostMapping("/cadastro/{id}/delete")
	public String deletarEmpresa(@PathVariable int id, Model model, RedirectAttributes redirectAttributes) {
		try {
			Empresa empresa = empresaService.getEmpresaById(id);

			empresaService.deleteEmpresa(id);
			logger.info("Empresa excluída com sucesso! Dados da empresa: {}", empresa);
			// Adicionar mensagem de sucesso no atributo de redirecionamento
	        redirectAttributes.addFlashAttribute("sucesso", "Empresa " + empresa.getNomRazaoSocial() + ", CNPJ: " + empresa.getNumCnpjCliente() + ", excluída com sucesso!");
		} catch (IllegalArgumentException e) {
			// Recuperar a empresa e as inspeções associadas
			Empresa empresa = empresaService.getEmpresaById(id);
			List<Inspecao> inspecoes = inspecaoService.obterInspecoesPorEmpresa(id);

			// Adicionar ao modelo para a exibição na página de cadastro
			model.addAttribute("empresa", empresa);
			model.addAttribute("inspecoes", inspecoes);

			 // Adicionar mensagem de erro no atributo de redirecionamento
	        redirectAttributes.addFlashAttribute("erro", "Erro ao excluir a empresa: " + e.getMessage());
	        
			String errorMessage = "Erro ao excluir a empresa com ID " + id + ": " + e.getMessage();
			logger.error(errorMessage, e); // Registra o erro com stack trace
			
			// Redireciona de volta para a página de detalhes da empresa
	        return "redirect:/empresas/cadastro/" + id; // Redireciona para a página de detalhes da empresa
		}
		return "redirect:/empresas"; // Redirecionar para a lista de empresas
	}

	private void prepararModelEmpresa(Model model, int id, Empresa empresa) {
		model.addAttribute("cidades", cidadeService.findAll());
		model.addAttribute("selos", SeloAbvtexEnum.values());
		empresa.setCodEmpresa(id); // Garante que o ID da empresa seja mantido no formulário
		model.addAttribute("empresa", empresa);
	}

}