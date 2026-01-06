package com.engenhariamaas.inspection.controllers.integration.cep;

import com.engenhariamaas.inspection.controllers.integration.cep.dto.CepResponseDTO;
import com.engenhariamaas.inspection.infra.integration.cep.ViaCepIntegrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/integrations/cep")
@RequiredArgsConstructor
public class ViaCepController {

    private final ViaCepIntegrationService cepService;

    @GetMapping("/{cep}")
    public CepResponseDTO findByCep(@PathVariable String cep) {
        return cepService.findAddressByCep(cep);
    }
}
