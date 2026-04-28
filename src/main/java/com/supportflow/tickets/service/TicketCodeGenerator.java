package com.supportflow.tickets.service;

import java.time.Clock;
import java.time.ZonedDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TicketCodeGenerator {

    private final JdbcTemplate jdbcTemplate;
    private final Clock clock;

    public String nextCode() {
        Long sequenceValue = jdbcTemplate.queryForObject("select nextval('ticket_number_seq')", Long.class);
        int year = ZonedDateTime.now(clock).getYear();
        return "TCK-%d-%06d".formatted(year, sequenceValue);
    }
}
