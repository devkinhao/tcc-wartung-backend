package com.engenhariamaas.inspection.domain.customer;

import com.engenhariamaas.inspection.domain.customer.dto.CustomerListResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    @Query(
            value = """
            SELECT
                c.cod_cliente          AS id,
                c.nom_razao_social     AS legalName, 
                c.num_cnpj_cliente     AS cnpj,
                ci.nom_cidade          AS city,
                c.log_cliente          AS isCustomer,
                c.tip_selo_abvtex      AS abvtexSeal,
                COUNT(i.cod_inspecao)  AS activeInspections,
                MIN(i.dat_vencimento) AS nextExpirationDate
            FROM cliente c
            JOIN cidade ci ON ci.cod_cidade = c.cod_cidade
            LEFT JOIN inspecao i
                ON i.cod_cliente = c.cod_cliente
                AND i.log_ativo = true
            WHERE c.log_ativo = true
            GROUP BY
                c.cod_cliente,
                c.num_cnpj_cliente,
                ci.nom_cidade,
                c.log_cliente,
                c.tip_selo_abvtex
            ORDER BY MIN(i.dat_vencimento) ASC, c.log_cliente DESC
        """,
            countQuery = """
            SELECT COUNT(*)
            FROM cliente c
        """,
            nativeQuery = true
    )
    Page<CustomerListProjection> findCustomerListNative(Pageable pageable);
}
