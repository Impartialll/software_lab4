package com.example.studentbatch.batch;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class ResultPrinter implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ResultPrinter.class);

    private final JdbcTemplate jdbc;

    public ResultPrinter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) {
        List<Map<String, Object>> students = jdbc.queryForList("SELECT id, first_name, last_name, email, age FROM students ORDER BY id");
        log.info("=== Таблиця students ({} рядків) ===", students.size());
        students.forEach(row -> log.info("{}", row));

        List<Map<String, Object>> audit = jdbc.queryForList("SELECT * FROM audit_log ORDER BY id");
        log.info("=== Таблиця audit_log ({} рядків) ===", audit.size());
        audit.forEach(row -> log.info("{}", row));
    }
}
