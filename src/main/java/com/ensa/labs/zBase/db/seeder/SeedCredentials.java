package com.ensa.labs.zBase.db.seeder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Initial passwords of the seeded accounts: the holder's CIN when it is known, otherwise
 * the configured shared password.
 * <p>
 * The CINs are personal data and this repository is public, so they are read from a local file,
 * never committed: {@code ENSA_STAFF_CIN_FILE} (default {@code secrets/profs-cin.csv}, relative to
 * the working directory). One line per person, separated by ";": {@code email;cin[;first name;last name]},
 * with a header line. Without the file every seeded account gets the default password.
 */
@Component
public class SeedCredentials {

    /** Password of a seeded account whose CIN is unknown. */
    private final String defaultPassword;

    private static final Logger log = LoggerFactory.getLogger(SeedCredentials.class);

    private final Map<String, String> cinByEmail = new HashMap<>();
    private final Map<String, String> cinByName = new HashMap<>();

    public SeedCredentials(@Value("${ENSA_STAFF_CIN_FILE:secrets/profs-cin.csv}") String file,
                           @Value("${ENSA_DEFAULT_PASSWORD}") String defaultPassword) {
        if (defaultPassword.isBlank()) throw new IllegalStateException("ENSA_DEFAULT_PASSWORD is required");
        this.defaultPassword = defaultPassword;
        Path path = Path.of(file);
        if (!Files.isRegularFile(path)) {
            log.warn("Staff CIN file not found ({}): seeded accounts get the default password", path.toAbsolutePath());
            return;
        }
        try {
            List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
            for (String line : lines.subList(Math.min(1, lines.size()), lines.size())) {
                String[] cells = line.split(";", -1);
                if (cells.length < 2 || cells[1].isBlank()) continue;
                String cin = cells[1].trim().toUpperCase(Locale.ROOT);
                if (!cells[0].isBlank()) cinByEmail.put(key(cells[0]), cin);
                if (cells.length >= 4) cinByName.put(key(cells[2] + " " + cells[3]), cin);
            }
            log.info("{} staff CIN loaded from {}", cinByName.size(), path.toAbsolutePath());
        } catch (IOException e) {
            log.warn("Could not read the staff CIN file {}: {}", path.toAbsolutePath(), e.getMessage());
        }
    }

    /** CIN of that person, looked up by e-mail then by name; null when unknown. */
    public String cinOf(String firstName, String lastName, String email) {
        String byEmail = email == null ? null : cinByEmail.get(key(email));
        return byEmail != null ? byEmail : cinByName.get(key(firstName + " " + lastName));
    }

    /** The CIN when known, otherwise the default password. */
    public String initialPassword(String cin) {
        return cin == null || cin.isBlank() ? defaultPassword : cin;
    }

    private static String key(String value) {
        return value.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }
}
