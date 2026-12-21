package com.cnpj.alfa.dto;

/**
 * DTO de resposta com os dados cadastrais da empresa retornados pela API.
 *
 * @param cnpj CNPJ normalizado (14 dígitos)
 * @param razaoSocial razão social da empresa
 * @param city município da empresa
 * @param status situação cadastral
 * @param statusDate data da situação cadastral
 */
public record CompanyResponseDto(
        String cnpj,
        String razaoSocial,
        String city,
        String status,
        String statusDate) {
}
