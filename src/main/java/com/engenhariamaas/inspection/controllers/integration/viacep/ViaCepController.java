package com.engenhariamaas.inspection.controllers.integration.viacep;

import com.engenhariamaas.inspection.controllers.integration.viacep.dto.ViaCepResponseDTO;
import com.engenhariamaas.inspection.infra.integration.viacep.ViaCepService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/integrations/cep")
@RequiredArgsConstructor
public class ViaCepController {

    private final ViaCepService cepService;

    @GetMapping("/{cep}")
    public ViaCepResponseDTO findByCep(@PathVariable String cep) {
        return cepService.findAddressByCep(cep);
    }
}
