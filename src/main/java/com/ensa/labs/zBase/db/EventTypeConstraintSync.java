package com.ensa.labs.zBase.db;

import com.ensa.labs.recherche.bean.enums.ScientificEventType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Keeps the database check on scientific_events.type in line with {@link ScientificEventType}.
 * Hibernate (ddl-auto: update) creates that check once and never changes it, so a new type would
 * be refused by an existing database. Also moves the former "study day" events to doctoral days.
 * Runs before the seeders.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class EventTypeConstraintSync implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(EventTypeConstraintSync.class);
    private static final String TABLE = "scientific_events";
    private static final String CONSTRAINT = "scientific_events_type_check";

    private final JdbcTemplate jdbc;

    public EventTypeConstraintSync(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) {
        String allowed = Arrays.stream(ScientificEventType.values())
                .map(type -> "'" + type.name() + "'")
                .collect(Collectors.joining(", "));
        try {
            jdbc.execute("ALTER TABLE " + TABLE + " DROP CONSTRAINT IF EXISTS " + CONSTRAINT);
            int moved = jdbc.update("UPDATE " + TABLE + " SET type = 'DOCTORAL_DAY' WHERE type = 'STUDY_DAY'");
            jdbc.execute("ALTER TABLE " + TABLE + " ADD CONSTRAINT " + CONSTRAINT + " CHECK (type IN (" + allowed + "))");
            if (moved > 0) {
                log.info("{} study-day event(s) moved to doctoral days", moved);
            }
        } catch (RuntimeException e) {
            log.warn("Could not update the {} check: {}", CONSTRAINT, e.getMessage());
        }
    }
}
