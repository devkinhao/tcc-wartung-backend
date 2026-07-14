package com.engenhariamaas.wartung.controllers.integration.receitaws;

import com.engenhariamaas.wartung.controllers.integration.receitaws.dto.ReceitaWsResponseDTO;
import com.engenhariamaas.wartung.infra.integration.receitaws.ReceitaWsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/integrations/cnpj")
@RequiredArgsConstructor
public class ReceitaWsController {

    private final ReceitaWsService receitaWsService;

    @GetMapping("/{cnpj}")
    public ReceitaWsResponseDTO findByCnpj(@PathVariable String cnpj) {
        return receitaWsService.findByCnpj(cnpj);
    }
}
