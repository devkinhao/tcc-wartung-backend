package com.engenhariamaas.inspecao.controllers;

import java.io.IOException;
import java.sql.Timestamp;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.engenhariamaas.inspecao.model.Empresa;
import com.engenhariamaas.inspecao.model.Inspecao;
import com.engenhariamaas.inspecao.model.InspecaoDocumento;
import com.engenhariamaas.inspecao.services.EmpresaService;
import com.engenhariamaas.inspecao.services.InspecaoDocumentoService;
import com.engenhariamaas.inspecao.services.InspecaoService;

@Controller
@RequestMapping("/empresas/cadastro/{empresaId}/inspecao/{inspecaoId}/documentos")
public class InspecaoDocumentoController {

	private static final Logger logger = LoggerFactory.getLogger(EmpresaController.class);

	@Autowired
	private InspecaoService inspecaoService;
	@Autowired
	private EmpresaService empresaService;
	@Autowired
	private InspecaoDocumentoService inspecaoDocumentoService;

	@GetMapping()
	public String mostrarDocumentosInspecao(@PathVariable int empresaId, @PathVariable int inspecaoId, Model model) {
		prepararModelInspecaoDocumento(model, inspecaoId, empresaId, new InspecaoDocumento());
		model.addAttribute("isDocumento", true);
		
		return "empresas/detalhesEmpresaView";
	}

	@PostMapping("/save")
	public String salvarDocumentoInspecao(@PathVariable int empresaId, @PathVariable int inspecaoId,
			@RequestParam("desDocumento") String descricaoDocumento, @RequestParam("file") MultipartFile file,
			Model model, RedirectAttributes redirectAttributes) throws IOException {
		try {
			// Validações básicas
			if (file.isEmpty()) {
				throw new IllegalArgumentException("Arquivo não pode estar vazio.");
			}

			// Buscar empresa e inspeção
			Empresa empresa = empresaService.getEmpresaById(empresaId);
			Inspecao inspecao = inspecaoService.getInspecaoById(inspecaoId);

			if (empresa == null || inspecao == null) {
				throw new IllegalArgumentException("Empresa ou inspeção não encontrada.");
			}

			// Criar novo documento
			InspecaoDocumento documento = new InspecaoDocumento();
			documento.setDesDocumento(descricaoDocumento);
			documento.setNomDocumento(file.getOriginalFilename());
			documento.setTamDocumento((int) file.getSize());
			documento.setConDocumento(file.getBytes());
			documento.setDatUploadArquivo(new Timestamp(System.currentTimeMillis()));
			documento.setInspecao(inspecao);

			// Salvar no banco
			inspecaoDocumentoService.saveDocumentoInspecao(documento);

			// Log de sucesso
			logger.info("Documento " + documento.getNomDocumento() + " salvo com sucesso para a inspeção com ID {}", inspecaoId);
			// Adicionar mensagem de sucesso no atributo de redirecionamento
	        redirectAttributes.addFlashAttribute("sucesso", "Documento " + documento.getNomDocumento() + " salvo com sucesso!");
		} catch (RuntimeException e) {
			// Log de erro e redirecionamento com erro
			logger.error("Erro ao salvar o documento: {}", e.getMessage(), e);
			model.addAttribute("erro", "Erro ao salvar o documento: " + e.getMessage());
			model.addAttribute("isDocumento", true);
			return "empresas/detalhesEmpresaView";
		}
		return "redirect:/empresas/cadastro/" + empresaId + "/inspecao/" + inspecaoId + "/documentos";
	}
	
	@GetMapping("/{documentoId}/download")
	public ResponseEntity<byte[]> downloadDocumento(@PathVariable int documentoId) {
	    InspecaoDocumento documento = inspecaoDocumentoService.getInspecaoDocumentoById(documentoId);

	    if (documento == null) {
	        throw new IllegalArgumentException("Documento não encontrado.");
	    }

	    return ResponseEntity.ok()
	            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + documento.getNomDocumento() + "\"")
	            .contentType(MediaType.APPLICATION_OCTET_STREAM)
	            .body(documento.getConDocumento());
	}

	@PostMapping("/{documentoId}/delete")
	public String excluirDocumento(@PathVariable int documentoId, @PathVariable int empresaId, @PathVariable int inspecaoId, RedirectAttributes redirectAttributes) {
	    try {
	    	InspecaoDocumento documento = inspecaoDocumentoService.getInspecaoDocumentoById(documentoId);
	        inspecaoDocumentoService.deleteDocumentoInspecao(documentoId);
	        // Log de sucesso
	     	logger.info("Documento " + documento.getNomDocumento() + " excluído com sucesso para a inspeção com ID {}", inspecaoId);
			// Adicionar mensagem de sucesso no atributo de redirecionamento
	        redirectAttributes.addFlashAttribute("sucesso", "Documento " + documento.getNomDocumento() + " excluído com sucesso!");
	    } catch (RuntimeException e) {
	        redirectAttributes.addFlashAttribute("erro", "Erro ao excluir o documento.");
	    }

	    return "redirect:/empresas/cadastro/" + empresaId + "/inspecao/" + inspecaoId + "/documentos";
	}

	private void prepararModelInspecaoDocumento(Model model, int inspecaoId, int empresaId, InspecaoDocumento inspecaoDocumento) {
		Empresa empresa = empresaService.getEmpresaById(empresaId);
		if (empresa == null) {
			throw new IllegalArgumentException("Empresa não encontrada.");
		}

		Inspecao inspecao = inspecaoService.getInspecaoById(inspecaoId);

		if (inspecao == null) {
			throw new IllegalArgumentException("Inspeção não encontrada.");
		}

		List<Inspecao> inspecoes = inspecaoService.obterInspecoesPorEmpresa(empresaId);
		List<InspecaoDocumento> inspecaoDocumentos = inspecaoDocumentoService.obterDocumentosPorInspecao(inspecaoId);

		model.addAttribute("empresa", empresa);
		
		model.addAttribute("inspecao", inspecao);
		model.addAttribute("inspecoes", inspecoes);
		model.addAttribute("inspecaoDocumentos", inspecaoDocumentos);
		model.addAttribute("inspecaoDocumento", inspecaoDocumento);

	}

}
