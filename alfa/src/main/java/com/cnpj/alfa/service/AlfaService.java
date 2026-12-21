package com.cnpj.alfa.service;

import com.cnpj.alfa.dto.CompanyResponseDto;
import com.cnpj.alfa.dto.CompanySaveRequestDto;
import com.cnpj.alfa.model.Company;
import com.cnpj.alfa.repository.CompanyRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
     * Consulta os dados cadastrais de um CNPJ no CNPJ.ws e mapeia os campos
     * relevantes para o DTO de resposta da API.
     *
     * @param cnpj número de CNPJ informado na busca
     *
     * @return DTO com os dados cadastrais extraídos
     */
    public CompanyResponseDto lookupCompany(String cnpj) throws JsonProcessingException {
        String sanitizedCnpj = normalizeCnpj(cnpj);
        JsonNode data = getApiData(sanitizedCnpj);
        JsonNode estabelecimento = data.path("estabelecimento");
        String resolvedCnpj = estabelecimento.path("cnpj").asText("");
        if (resolvedCnpj.isEmpty()) {
            resolvedCnpj = sanitizedCnpj;
        }
        String razaoSocial = data.path("razao_social").asText("");
        String city = estabelecimento.path("cidade").path("nome").asText("");
        String status = estabelecimento.path("situacao_cadastral").asText("");
        String statusDate = estabelecimento.path("data_situacao_cadastral").asText("");
        return new CompanyResponseDto(resolvedCnpj, razaoSocial, city, status, statusDate);
    }

    /**
     * Método que persiste ou atualiza (upsert) uma empresa no banco de dados
     * a partir do DTO de requisição.
     *
     * @param request dados da empresa enviados pela interface
     *
     * @return DTO representando a empresa persistida
     */
    @Transactional
    public CompanyResponseDto saveCompany(CompanySaveRequestDto request) {
        Company company = new Company();
        company.setCnpj(request.cnpj());
        company.setRazaoSocial(request.razaoSocial());
        company.setCity(request.city());
        company.setStatus(request.status());
        company.setStatusDate(request.statusDate());
        company.setAddress(request.address());
        company.setPhone(request.phone());

        Company saved = saveCompany(company);
        return new CompanyResponseDto(
                saved.getCnpj(),
                saved.getRazaoSocial(),
                saved.getCity(),
                saved.getStatus(),
                saved.getStatusDate());
    }

    /**
     * Método que persiste ou atualiza (upsert) a entidade company no banco de dados
     * com base no CNPJ normalizado (somente dígitos).
     *
     * @param company entidade que será persistida ou atualizada no banco de dados
     *
     * @return a entidade persistida
     */
    @Transactional
    public Company saveCompany(Company company) {
        String normalizedCnpj = normalizeCnpj(company.getCnpj());

        if (normalizedCnpj != null && !normalizedCnpj.isEmpty()) {
            company.setCnpj(normalizedCnpj);
            return companyRepository.findByCnpj(normalizedCnpj)
                    .map(existing -> {
                        existing.setRazaoSocial(company.getRazaoSocial());
                        existing.setCity(company.getCity());
                        existing.setStatus(company.getStatus());
                        existing.setStatusDate(company.getStatusDate());
                        existing.setAddress(company.getAddress());
                        existing.setPhone(company.getPhone());
                        return companyRepository.save(existing);
                    })
                    .orElseGet(() -> companyRepository.save(company));
        }

        return companyRepository.save(company);
    }

    private String normalizeCnpj(String cnpj) {
        return cnpj == null ? null : cnpj.replaceAll("\\D", "");
    }
}
