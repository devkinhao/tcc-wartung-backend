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

import com.compressor.inspecoes.model.Empresa;
import com.compressor.inspecoes.model.Inspecao;
import com.compressor.inspecoes.model.Servico;
import com.compressor.inspecoes.model.enums.SeloAbvtexEnum;
import com.compressor.inspecoes.services.CidadeService;
import com.compressor.inspecoes.services.EmpresaService;
import com.compressor.inspecoes.services.InspecaoService;
import com.compressor.inspecoes.services.ServicoService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/empresas")
public class EmpresaController {

	@Autowired
	private EmpresaService empresaService;
	@Autowired
	private CidadeService cidadeService;
	@Autowired
    private InspecaoService inspecaoService;
	@Autowired
	private ServicoService servicoService;

	// Converte a data de inserção para Timestamp (data atual)
	LocalDateTime now = LocalDateTime.now();
	Timestamp formattedDate = Timestamp.valueOf(now);

	public EmpresaController(EmpresaService empresaService, CidadeService cidadeService) {
		this.empresaService = empresaService;
		this.cidadeService = cidadeService;
	}

	@GetMapping("/add")
	public String showAddEmpresaForm(Model model) {
	    prepararModelParaFormulario(model, 0, new Empresa()); // Passa 0 como ID e uma nova instância de Empresa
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
		// Verifica se há erros de validação no formulário (validações do @Valid)
		if (result.hasErrors()) {
			prepararModelParaFormulario(model, 0, empresa); // 0 porque não há ID definido ainda
			result.getAllErrors().forEach(error -> System.out.println(error.getDefaultMessage()));
			return "empresas/add";
		}

		try {
			// Atribui a data de inserção à empresa
			empresa.setDatInsercaoEmpresa(formattedDate);

			// Salva a empresa (validações internas feitas no Service)
			empresaService.saveEmpresa(empresa);

		} catch (IllegalArgumentException e) {
			// Captura erros de validação do Service e retorna para a página
			model.addAttribute("erro", e.getMessage());
			prepararModelParaFormulario(model, 0, empresa);
			return "empresas/add";
		}

		return "redirect:/empresas/cadastro/" + empresa.getCodEmpresa();
	}

	@GetMapping("/cadastro/{id}")
	public String showEmpresaDetails(@PathVariable int id, Model model) {
		// Buscar a empresa pelo ID
		Empresa empresa = empresaService.getEmpresaById(id);
		
		// Buscar as inspeções vinculadas à empresa
        List<Inspecao> inspecoes = inspecaoService.obterInspecoesPorEmpresa(id);
        List<Servico> servicos = servicoService.findAll();
		model.addAttribute("empresa", empresa);
		model.addAttribute("inspecoes", inspecoes);
		model.addAttribute("servicos", servicos);
		return "empresas/cadastro";
	}

	@GetMapping("/cadastro/{id}/edit")
	public String editEmpresa(@PathVariable int id, Model model) {
	    Empresa empresa = empresaService.getEmpresaById(id);
	    prepararModelParaFormulario(model, id, empresa); // Usa o método auxiliar para preparar o modelo
	    return "empresas/edit";
	}

	@PostMapping("/cadastro/{id}/update")
	public String updateEmpresa(@PathVariable int id, @Valid @ModelAttribute Empresa empresa, BindingResult result,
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

			// Atualiza a data de alteração
			empresa.setCodEmpresa(id);
			empresa.setDatAlteracaoEmpresa(formattedDate);

			// Salva a empresa com validações internas no Service
			empresaService.saveEmpresa(empresa);

		} catch (IllegalArgumentException e) {
			// Captura erros de validação do Service e retorna para a página de edição
			model.addAttribute("erro", e.getMessage());
			prepararModelParaFormulario(model, id, empresa);
			return "empresas/edit";
		}

		return "redirect:/empresas/cadastro/" + empresa.getCodEmpresa();
	}

	@PostMapping("/cadastro/{id}/delete")
	public String deleteEmpresa(@PathVariable int id) {
		empresaService.deleteEmpresa(id);
		return "redirect:/empresas";
	}

	private void prepararModelParaFormulario(Model model, int id, Empresa empresa) {
		model.addAttribute("cidades", cidadeService.findAll());
		model.addAttribute("selos", SeloAbvtexEnum.values());
		empresa.setCodEmpresa(id); // Garante que o ID da empresa seja mantido no formulário
		model.addAttribute("empresa", empresa);
	}

}