package com.compressor.inspecoes.controllers;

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

import com.compressor.inspecoes.model.Empresa;
import com.compressor.inspecoes.model.Inspecao;
import com.compressor.inspecoes.model.enums.SeloAbvtexEnum;
import com.compressor.inspecoes.repositories.EmpresaRepository;
import com.compressor.inspecoes.repositories.InspecaoRepository;
import com.compressor.inspecoes.services.CidadeService;
import com.compressor.inspecoes.services.EmpresaService;
import com.compressor.inspecoes.services.InspecaoService;
import com.compressor.inspecoes.services.ServicoService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/empresas")
public class EmpresaController {

	private static final Logger logger = LoggerFactory.getLogger(InspecaoController.class);

	@Autowired
	private EmpresaService empresaService;
	@Autowired
	private CidadeService cidadeService;
	@Autowired
	private InspecaoService inspecaoService;
	@Autowired
	private ServicoService servicoService;
	@Autowired
	private EmpresaRepository empresaRepository;
	@Autowired
	private InspecaoRepository inspecaoRepository;

	public EmpresaController(EmpresaService empresaService, CidadeService cidadeService) {
		this.empresaService = empresaService;
		this.cidadeService = cidadeService;
	}

	// Métodos para operações CRUD nas empresas

	@GetMapping
	public String listarEmpresas(Model model) {
		model.addAttribute("empresasComDados", empresaService.getEmpresasComDados());
		model.addAttribute("cidades", cidadeService.findAll()); // Adicione as cidades ao modelo

		return "empresas/list";
	}

	@GetMapping("/add")
	public String mostrarFormularioAdicaoEmpresa(Model model) {
		prepararModelParaFormulario(model, 0, new Empresa()); // Passa 0 como ID e uma nova instância de Empresa
		return "empresas/add";
	}

	@PostMapping("/save")
	public String salvarEmpresa(@Valid @ModelAttribute Empresa empresa, BindingResult result, Model model) {
		if (result.hasErrors()) {
			prepararModelParaFormulario(model, 0, empresa);
			return "empresas/add";
		}

		try {
			empresaService.saveEmpresa(empresa);
			logger.info("Empresa criada com sucesso! Dados da empresa: {}", empresa);
		} catch (IllegalArgumentException e) {
			model.addAttribute("erro", e.getMessage());
			prepararModelParaFormulario(model, 0, empresa);
			String errorMessage = "Erro ao adicionar a empresa: " + e.getMessage();
			logger.error(errorMessage, e); // Registra o erro com stack trace
			return "empresas/add";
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
		model.addAttribute("inspecaoAddForm", new Inspecao());
		model.addAttribute("servicos", servicoService.findAll());
		return "empresas/cadastro";
	}

	@GetMapping("/cadastro/{id}/edit")
	public String mostrarFormularioEdicaoEmpresa(@PathVariable int id, Model model) {
		prepararModelParaFormulario(model, id, empresaService.getEmpresaById(id));
		return "empresas/edit";
	}

	@PostMapping("/cadastro/{id}/update")
	public String atualizarEmpresa(@PathVariable int id, @Valid @ModelAttribute Empresa empresa, BindingResult result,
			Model model) {
		// Verifica se há erros de validação no formulário (validações do @Valid)
		if (result.hasErrors()) {
			prepararModelParaFormulario(model, id, empresa);
			return "empresas/edit";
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

		} catch (IllegalArgumentException e) {
			// Captura erros de validação do Service e retorna para a página de edição
			model.addAttribute("erro", e.getMessage());
			prepararModelParaFormulario(model, id, empresa);
			String errorMessage = "Erro ao atualizar a empresa com ID " + id + ": " + e.getMessage();
			logger.error(errorMessage, e); // Registra o erro com stack trace
			return "empresas/edit";
		}

		return "redirect:/empresas/cadastro/" + empresa.getCodEmpresa();
	}

	@PostMapping("/cadastro/{id}/delete")
	public String deletarEmpresa(@PathVariable int id, Model model) {
		try {
			Empresa empresa = empresaService.getEmpresaById(id);

			empresaService.deleteEmpresa(id);

			logger.info("Empresa excluída com sucesso! Dados da empresa: {}", empresa);
		} catch (IllegalArgumentException e) {
			// Recuperar a empresa e as inspeções associadas
			Empresa empresa = empresaService.getEmpresaById(id);
			List<Inspecao> inspecoes = inspecaoService.obterInspecoesPorEmpresa(id);

			// Adicionar ao modelo para a exibição na página de cadastro
			model.addAttribute("empresa", empresa);
			model.addAttribute("inspecoes", inspecoes);

			// Adicionar mensagem de erro
			model.addAttribute("error", "Erro ao excluir a empresa: " + e.getMessage());
			String errorMessage = "Erro ao excluir a empresa com ID " + id + ": " + e.getMessage();
			logger.error(errorMessage, e); // Registra o erro com stack trace
			return "empresas/cadastro"; // Voltar para a página de cadastro
		}
		return "redirect:/empresas"; // Redirecionar para a lista de empresas
	}

	// Métodos para operações CRUD nas inspeções

	@PostMapping("/cadastro/{id}/inspecao/add")
	public String adicionarInspecao(@PathVariable int id, @ModelAttribute Inspecao inspecao, Model model) {
		Empresa empresa = empresaRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Empresa não encontrada"));

		// Associa a inspeção à empresa
		inspecao.setEmpresa(empresa);
		try {
			inspecaoService.saveInspecao(inspecao);

	        // Atualiza o estado de cliente com base nas inspeções existentes
	        if (!empresa.getLogCliente() && inspecaoRepository.countByEmpresa(empresa) > 0) {
	            empresa.setLogCliente(true);
	            empresaRepository.save(empresa);
	            logger.info("Empresa definida como cliente após a adição da inspeção!");
	        }
			
			logger.info("Inspeção criada com sucesso! Dados da inspeção: {}", inspecao);
		} catch (IllegalArgumentException e) {
			model.addAttribute("erro", "Erro ao salvar a inspeção: " + e.getMessage());
			String errorMessage = "Erro ao salvar a inspeção para a empresa com ID " + id + ": " + e.getMessage();
			logger.error(errorMessage, e); // Registra o erro com stack trace
		}

		// Redireciona para os detalhes da empresa
		return "redirect:/empresas/cadastro/" + id;
	}

	@PostMapping("/cadastro/{id}/inspecao/{idInspecao}/delete")
	public String deletarInspecao(@PathVariable int id, @PathVariable int idInspecao, Model model) {
		try {
			// Verificar se a inspeção existe
			Inspecao inspecao = inspecaoService.getInspecaoById(idInspecao);
			if (inspecao == null) {
				throw new IllegalArgumentException("A inspeção com ID " + idInspecao + " não foi encontrada.");
			}

			// Realizar a exclusão
			inspecaoService.deleteInspecao(idInspecao);

			// Log de sucesso
			logger.info("Inspeção excluída com sucesso! Dados da inspeção: {}", inspecao);

		} catch (IllegalArgumentException e) {
			// Recuperar a empresa e as inspeções associadas
			Empresa empresa = empresaService.getEmpresaById(id);
			List<Inspecao> inspecoes = inspecaoService.obterInspecoesPorEmpresa(id);

			// Adicionar ao modelo para exibição na página
			model.addAttribute("empresa", empresa);
			model.addAttribute("inspecoes", inspecoes);

			// Adicionar mensagem de erro
			model.addAttribute("error", "Erro ao excluir a inspeção: " + e.getMessage());
			logger.error("Erro ao excluir a inspeção com ID " + idInspecao + " para a empresa com ID " + id, e);

			// Retornar à página de cadastro com mensagem de erro
			return "empresas/cadastro";
		}

		// Redirecionar para a página da empresa após a exclusão
		return "redirect:/empresas/cadastro/" + id;
	}

	private void prepararModelParaFormulario(Model model, int id, Empresa empresa) {
		model.addAttribute("cidades", cidadeService.findAll());
		model.addAttribute("selos", SeloAbvtexEnum.values());
		empresa.setCodEmpresa(id); // Garante que o ID da empresa seja mantido no formulário
		model.addAttribute("empresa", empresa);
	}

}