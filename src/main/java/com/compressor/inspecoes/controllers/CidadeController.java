package com.compressor.inspecoes.controllers;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.compressor.inspecoes.model.Cidade;
import com.compressor.inspecoes.services.CidadeService;

@Controller
@RequestMapping("/cidades")
public class CidadeController {

    private final CidadeService cidadeService;

    // Injeção de dependência
    public CidadeController(CidadeService cidadeService) {
        this.cidadeService = cidadeService;
    }

    @GetMapping("/list")
    @ResponseBody // Retorna um JSON com a lista de cidades
    public List<Cidade> listarCidades() {
        return cidadeService.findAll();
    }
}

