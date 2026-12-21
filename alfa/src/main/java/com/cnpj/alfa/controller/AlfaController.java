package com.cnpj.alfa.controller;

import com.cnpj.alfa.dto.CompanyResponseDto;
import com.cnpj.alfa.dto.CompanySaveRequestDto;
import com.cnpj.alfa.service.AlfaService;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador da aplicação
 */
@RestController
public class AlfaController {

    /**
     * Classe de serviço da aplicação
     */
    @Autowired
    private final AlfaService alfaService;

    /**
     * Construtor do controlador
     *
     * @param alfaService
     *   Classe de serviço utilizada no controlador
     */
    public AlfaController(AlfaService alfaService) {
        this.alfaService = alfaService;
    }

    /**
     * Método que faz a busca de um CNPJ na API CNPJ.ws e retorna o resultado
     * estruturado em JSON via DTO dedicado.
     *
     * @param cnpj
     *   número do cnpj usado na busca
     *
     * @return
     *   ResponseEntity contendo os dados cadastrais estruturados em JSON
     *
     * @throws com.fasterxml.jackson.core.JsonProcessingException
     *   Exceção ao processar o JSON recebido
     */
    @GetMapping("/api-data/{cnpj}")
    public ResponseEntity<CompanyResponseDto> getApiData(@PathVariable String cnpj) throws
            JsonProcessingException {
        return ResponseEntity.ok(alfaService.lookupCompany(cnpj));
    }

    /**
     * Método que persiste ou atualiza os dados da empresa no banco de dados.
     *
     * @param data
     *  DTO com os dados da empresa que serão persistidos no banco de dados
     *
     * @return
     *  ResponseEntity contendo os dados persistidos em JSON.
     */
    @PostMapping("/api-data/save")
    public ResponseEntity<CompanyResponseDto> saveData(@RequestBody CompanySaveRequestDto data) {
        return ResponseEntity.ok(alfaService.saveCompany(data));
    }

}
