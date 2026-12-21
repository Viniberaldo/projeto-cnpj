package com.cnpj.alfa.repository;

import com.cnpj.alfa.model.Company;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Interface que implementa os métodos para operações com banco de dados.
 */
public interface CompanyRepository extends JpaRepository<Company, UUID> {

    /**
     * Busca uma empresa cadastrada pelo número de CNPJ (14 dígitos).
     *
     * @param cnpj CNPJ normalizado sem pontuação
     * @return Optional contendo a empresa encontrada, se existir
     */
    Optional<Company> findByCnpj(String cnpj);

}
