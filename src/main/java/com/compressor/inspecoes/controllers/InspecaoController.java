package com.compressor.inspecoes.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.compressor.inspecoes.model.InspecaoDocumento;
import com.compressor.inspecoes.services.InspecaoDocumentoService;

@Controller
@RequestMapping("/inspecao")
public class InspecaoController {

    @Autowired
    private InspecaoDocumentoService inspecaoDocumentoService;

    @GetMapping("/{id}/documentos")
    public String showInspecaoDocumentos(@PathVariable int id, Model model) {
        // Buscar os documentos da inspeção pelo ID
        List<InspecaoDocumento> documentos = inspecaoDocumentoService.obterDocumentosPorInspecao(id);

        // Adicionar os documentos ao modelo
        model.addAttribute("documentos", documentos);

        return "inspecao/documentos";
    }
}
