package com.cnpj.alfa.service;

import com.cnpj.alfa.model.Company;
import com.cnpj.alfa.repository.CompanyRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * Classe de serviço da aplicação
 */
@Service
public class AlfaService {

    /**
     * URL da API pública CNPJ.ws para busca de informações cadastrais
     */
    private static final String CNPJ_WS_URL
            = "https://publica.cnpj.ws/cnpj/{cnpj}";

    /**
     * Classe que mapeia objetos e facilita a leitura do Json de resposta da api
     */
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Classe que realiza transações com banco de dados
     */
    private final CompanyRepository companyRepository;

    /**
     * Construtor da classe
     *
     * @param companyRepository Classe que implementa os métodos para
     * persistência no banco de dados
     */
    public AlfaService(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    /**
     * Método que busca um CNPJ através da API pública CNPJ.ws
     *
     * @param cnpj número cnpj o qual se deseja informações
     *
     * @return JsonNode com as informações recebidas da api
     */
    public JsonNode getApiData(String cnpj) throws JsonProcessingException {
        String sanitizedCnpj = cnpj == null ? "" : cnpj.replaceAll("\\D", "");
        RestTemplate restTemplate = new RestTemplate();
        String data = restTemplate.getForObject(CNPJ_WS_URL,
                String.class, sanitizedCnpj);
        JsonNode jsonNode = objectMapper.readTree(data);
        return jsonNode;
    }

    /**
     * Método que persiste a entidade company no banco de dados.
     *
     * @param company entidade que será persistida no banco de dados
     *
     * @return a entidade persistida
     */
    public Company saveCompany(Company company) {
        return companyRepository.save(company);
    }
}
