package com.engenhariamaas.inspecao.controllers;

import java.time.LocalDate;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.engenhariamaas.inspecao.model.Empresa;
import com.engenhariamaas.inspecao.model.Inspecao;
import com.engenhariamaas.inspecao.repositories.EmpresaRepository;
import com.engenhariamaas.inspecao.repositories.InspecaoRepository;
import com.engenhariamaas.inspecao.services.EmpresaService;
import com.engenhariamaas.inspecao.services.InspecaoService;
import com.engenhariamaas.inspecao.services.ServicoService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/empresas/cadastro/{empresaId}/inspecao")
public class InspecaoController {

	private static final Logger logger = LoggerFactory.getLogger(InspecaoController.class);

	@Autowired
	private InspecaoService inspecaoService;
	@Autowired
	private EmpresaRepository empresaRepository;
	@Autowired
	private InspecaoRepository inspecaoRepository;
	@Autowired
	private EmpresaService empresaService;
	@Autowired
	private ServicoService servicoService;

	@GetMapping("/add")
	public String mostrarFormularioAdicaoInspecao(@PathVariable int empresaId, Model model) {
		prepararModelInspecao(model, 0, empresaId, new Inspecao());
		model.addAttribute("isAdicao", true); // Indica que estamos adicionando
		return "empresas/detalhesEmpresaView"; // Página para cadastro da inspeção
	}

	@PostMapping("/save")
	public String salvarInspecao(@PathVariable int empresaId, @Valid @ModelAttribute Inspecao inspecao,
			BindingResult result, Model model, RedirectAttributes redirectAttributes) {
		if (result.hasErrors()) {
			prepararModelInspecao(model, 0, empresaId, inspecao);
			model.addAttribute("isAdicao", true); // Manter a DIV aberta
			return "empresas/detalhesEmpresaView";
		}

		// Associar a empresa ao cadastro da inspeção
		Empresa empresa = empresaService.getEmpresaById(empresaId);
		inspecao.setEmpresa(empresa);

		// Salvar a inspeção
		try {
			inspecaoService.saveInspecao(inspecao);

			// Atualiza o estado de cliente com base nas inspeções existentes
			if (!empresa.getLogCliente() && inspecaoRepository.countByEmpresa(empresa) > 0) {
				empresa.setLogCliente(true);
				empresaRepository.save(empresa);
				logger.info("Empresa " + empresa.getCodEmpresa() + " definida como cliente após a adição da inspeção!");
			}

			logger.info("Inspeção criada com sucesso! Dados da inspeção: {}", inspecao);
			// Adicionar mensagem de sucesso no atributo de redirecionamento
	        redirectAttributes.addFlashAttribute("sucesso", "Inspeção cadastrada com sucesso!");
		} catch (IllegalArgumentException e) {
			model.addAttribute("erro", "Erro ao cadastrar a inspeção: " + e.getMessage());
			prepararModelInspecao(model, 0, empresaId, inspecao);
			model.addAttribute("isAdicao", true); // Manter a DIV aberta
			String errorMessage = "Erro ao salvar a inspeção para a empresa com ID " + empresaId + ": "
					+ e.getMessage();
			logger.error(errorMessage, e); // Registra o erro com stack trace
			return "empresas/detalhesEmpresaView";
		}

		return "redirect:/empresas/cadastro/" + empresaId + "#tabelaInspecoes"; // Redireciona para a lista de inspeções
	}

	@GetMapping("/{inspecaoId}/edit")
	public String mostrarFormularioEdicaoInspecao(@PathVariable int empresaId, @PathVariable int inspecaoId,
			Model model) {
		prepararModelInspecao(model, inspecaoId, empresaId, inspecaoService.getInspecaoById(inspecaoId));
		model.addAttribute("isEdicao", true); // Indica que estamos editando
		return "empresas/detalhesEmpresaView";
	}

	@PostMapping("/{inspecaoId}/update")
	public String atualizarInspecao(@PathVariable int empresaId, @PathVariable int inspecaoId,
			@Valid @ModelAttribute Inspecao inspecao, BindingResult result, Model model,
			RedirectAttributes redirectAttributes) {

		// Verifica se há erros de validação no formulário (validações do @Valid)
		if (result.hasErrors()) {
			prepararModelInspecao(model, inspecaoId, empresaId, inspecao);
			model.addAttribute("isEdicao", true);
			return "empresas/detalhesEmpresaView";
		}

		try {
			Inspecao inspecaoExistente = inspecaoService.getInspecaoById(inspecaoId);

			// Mantém a data de inserção da empresa existente
			if (inspecaoExistente != null) {
				inspecao.setDatInsercaoInspecao(inspecaoExistente.getDatInsercaoInspecao());
				inspecao.setEmpresa(inspecaoExistente.getEmpresa());
				inspecao.setServico(inspecaoExistente.getServico());
			}

			// Define o ID para a inspeção
			inspecao.setCodInspecao(inspecaoId);

			// Salva a inspeção com validações internas no Service
			inspecaoService.updateInspecao(inspecao);
			logger.info("Inspeção atualizada com sucesso! Novos dados da inspeção: {}", inspecao);
			// Adicionar mensagem de sucesso no atributo de redirecionamento
	        redirectAttributes.addFlashAttribute("sucesso", "Inspeção atualizada com sucesso!");

		} catch (IllegalArgumentException e) {
			// Captura erros de validação do Service e retorna para a página de edição
			model.addAttribute("erro", "Erro ao atualizar a inspeção: " + e.getMessage());
			prepararModelInspecao(model, inspecaoId, empresaId, inspecao);
			model.addAttribute("isEdicao", true);
			String errorMessage = "Erro ao atualizar a inspeção com ID " + inspecaoId + ": " + e.getMessage();
			logger.error(errorMessage, e); // Registra o erro com stack trace
			return "empresas/detalhesEmpresaView";
		}

		return "redirect:/empresas/cadastro/" + empresaId + "#tabelaInspecoes";
	}

	@GetMapping("/{inspecaoId}/renovar")
	public String mostrarFormularioRenovacaoInspecao(@PathVariable int empresaId, @PathVariable int inspecaoId,
			Model model) {
		prepararModelInspecao(model, inspecaoId, empresaId, inspecaoService.getInspecaoById(inspecaoId));
		model.addAttribute("isRenovacao", true); // Indica que estamos editando
		return "empresas/detalhesEmpresaView";
	}

	@PostMapping("/{inspecaoId}/renovar-update")
	public String renovarInspecao(@PathVariable int empresaId, @PathVariable int inspecaoId,
			@ModelAttribute("inspecao") Inspecao renovacaoInspecao,
			@RequestParam("datInspecaoNova") LocalDate datInspecaoNova,
			@RequestParam("datVencimentoInspecaoNova") LocalDate datVencimentoInspecaoNova, 
			Model model, RedirectAttributes redirectAttributes) {
		try {
			// Buscar a inspeção existente
			Inspecao inspecaoExistente = inspecaoService.getInspecaoById(inspecaoId);

			if (inspecaoExistente == null) {
				// Se a inspeção não for encontrada, lançar uma exceção ou redirecionar com uma
				// mensagem
				throw new IllegalArgumentException("Inspeção não encontrada.");
			}

			// Criar uma nova inspeção com os dados antigos e as novas datas
			Inspecao novaInspecao = new Inspecao();
			novaInspecao.setEmpresa(inspecaoExistente.getEmpresa());
			novaInspecao.setServico(inspecaoExistente.getServico()); // Preservando o tipo de inspeção
			novaInspecao.setDesObservacoes(inspecaoExistente.getDesObservacoes()); // Preservando descrição
			novaInspecao.setDatInspecao(datInspecaoNova); // Nova data de inspeção
			novaInspecao.setDatVencimentoInspecao(datVencimentoInspecaoNova); // Nova data de vencimento
			novaInspecao.setLogAtivoInativo(true); // Definindo como ativa

			inspecaoService.saveInspecao(novaInspecao); // Salvar nova inspeção
			
			// Inativar a inspeção existente
			inspecaoExistente.setLogAtivoInativo(false); // Definindo a inspeção anterior como inativa
			inspecaoExistente.setLogRenovada(true); //Definindo a inspeção anterior como renovada
			
			inspecaoService.updateInspecao(inspecaoExistente); // Atualizar a inspeção com logAtivoInativo = false

			logger.info("Inspeção existente desativada (logAtivoInativo = false): {}", inspecaoExistente);
			logger.info("Inspeção renovada com sucesso! Dados da nova inspeção gerada: {}", novaInspecao);
			// Adicionar mensagem de sucesso no atributo de redirecionamento
	        redirectAttributes.addFlashAttribute("sucesso", "Inspeção renovada com sucesso!");
			
		} catch (IllegalArgumentException e) {
			// Restaurar o estado original em caso de erro
	        Inspecao inspecaoOriginal = inspecaoService.getInspecaoById(inspecaoId);
			// Captura erros de validação do Service e retorna para a página de edição
			model.addAttribute("erro", "Erro ao renovar a inspeção: " + e.getMessage());
			prepararModelInspecao(model, inspecaoId, empresaId, inspecaoOriginal);
			model.addAttribute("isRenovacao", true);
			model.addAttribute("datInspecaoNova", datInspecaoNova); // Adiciona o valor da nova data de inspeção
		    model.addAttribute("datVencimentoInspecaoNova", datVencimentoInspecaoNova); // Adiciona o valor da nova data de vencimento
			String errorMessage = "Erro ao renovar a inspeção com ID " + inspecaoId + ": " + e.getMessage();
			logger.error(errorMessage, e); // Registra o erro com stack trace
			return "empresas/detalhesEmpresaView";
		}

		return "redirect:/empresas/cadastro/" + empresaId + "#tabelaInspecoes";
	}

	@PostMapping("/{inspecaoId}/delete")
	public String deletarInspecao(@PathVariable int empresaId, @PathVariable int inspecaoId, Model model, RedirectAttributes redirectAttributes) {
		try {
			// Verificar se a inspeção existe
			Inspecao inspecao = inspecaoService.getInspecaoById(inspecaoId);
			if (inspecao == null) {
				throw new IllegalArgumentException("A inspeção com ID " + inspecaoId + " não foi encontrada.");
			}

			// Realizar a exclusão
			inspecaoService.deleteInspecao(inspecaoId);

			// Log de sucesso
			logger.info("Inspeção excluída com sucesso! Dados da inspeção: {}", inspecao);
			// Adicionar mensagem de sucesso no atributo de redirecionamento
	        redirectAttributes.addFlashAttribute("sucesso", "Inspeção excluída com sucesso!");

		} catch (IllegalArgumentException e) {
			// Recuperar a empresa e as inspeções associadas
			Empresa empresa = empresaService.getEmpresaById(empresaId);
			List<Inspecao> inspecoes = inspecaoService.obterInspecoesPorEmpresa(empresaId);

			// Adicionar ao modelo para exibição na página
			model.addAttribute("empresa", empresa);
			model.addAttribute("inspecoes", inspecoes);

			// Adicionar mensagem de erro
			redirectAttributes.addFlashAttribute("erro", "Erro ao excluir a inspeção: " + e.getMessage());
			logger.error("Erro ao excluir a inspeção com ID " + inspecaoId + " para a empresa com ID " + empresaId, e);

			// Retornar à página de cadastro com mensagem de erro
			 return "redirect:/empresas/cadastro/" + empresaId + "#tabelaInspecoes";
		}

		// Redirecionar para a página da empresa após a exclusão
		return "redirect:/empresas/cadastro/" + empresaId + "#tabelaInspecoes";
	}

	private void prepararModelInspecao(Model model, int inspecaoId, int empresaId, Inspecao inspecao) {
		model.addAttribute("servicos", servicoService.findAll());
		inspecao.setCodInspecao(inspecaoId); // Garante que o ID da inspecao seja mantido no formulário
		model.addAttribute("inspecao", inspecao);
		model.addAttribute("empresa", empresaService.getEmpresaById(empresaId));

		List<Inspecao> inspecoes = inspecaoService.obterInspecoesPorEmpresa(empresaId);
		model.addAttribute("inspecoes", inspecoes);

	}
}
