package com.cnpj.alfa.dto;

/**
 * DTO de entrada para persistência (ou atualização) dos dados da empresa.
 *
 * @param cnpj CNPJ da empresa
 * @param razaoSocial razão social da empresa
 * @param city município da empresa
 * @param status situação cadastral
 * @param statusDate data da situação cadastral
 * @param address endereço informado pelo usuário
 * @param phone telefone informado pelo usuário
 */
public record CompanySaveRequestDto(
        String cnpj,
        String razaoSocial,
        String city,
        String status,
        String statusDate,
        String address,
        String phone) {
}
