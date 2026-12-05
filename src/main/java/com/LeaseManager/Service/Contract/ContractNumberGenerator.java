package com.LeaseManager.Service.Contract;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class ContractNumberGenerator {

    private static final String NEXT_NUMBER_SQL = """
            INSERT INTO contract_number_sequences (year, last_number)
            VALUES (?, 1)
            ON CONFLICT (year) DO UPDATE
            SET last_number = contract_number_sequences.last_number + 1
            RETURNING last_number
            """;

    private final JdbcTemplate jdbcTemplate;

    public ContractNumberGenerator(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String nextContractNumber() {
        int year = java.time.LocalDate.now().getYear();
        Integer lastNumber = jdbcTemplate.queryForObject(NEXT_NUMBER_SQL, Integer.class, year);
        if (lastNumber == null) {
            throw new IllegalStateException("Не удалось сгенерировать номер договора для года " + year);
        }
        return String.format("ЛД-%d-%03d", year, lastNumber);
    }
}