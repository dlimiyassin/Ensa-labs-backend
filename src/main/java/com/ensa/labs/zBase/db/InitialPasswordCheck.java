package com.ensa.labs.zBase.db;

import com.ensa.labs.zBase.db.seeder.SeedCredentials;
import com.ensa.labs.zBase.security.bean.User;
import com.ensa.labs.zBase.security.dao.facade.UserDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Accounts created before the "must change password" flag existed have no value for it. At startup,
 * each of them gets one: the change is required when the password is still the account's CIN or the
 * default password, and not otherwise. Accounts that have a value are left alone, so this only does
 * work once per account (BCrypt checks are slow on purpose).
 */
@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class InitialPasswordCheck implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(InitialPasswordCheck.class);

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;
    private final SeedCredentials credentials;

    public InitialPasswordCheck(UserDao userDao, PasswordEncoder passwordEncoder, SeedCredentials credentials) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
        this.credentials = credentials;
    }

    @Override
    @Transactional
    public void run(String... args) {
        int flagged = 0;
        int checked = 0;
        for (User user : userDao.findAll()) {
            if (!user.isMustChangePasswordUnset()) continue;
            checked++;
            boolean initial = matches(user.getCin(), user.getPassword())
                    || matches(credentials.initialPassword(null), user.getPassword());
            user.setMustChangePassword(initial);
            userDao.save(user);
            if (initial) flagged++;
        }
        if (checked > 0) {
            log.info("{} existing account(s) checked, {} still on an initial password: change required at next login",
                    checked, flagged);
        }
    }

    private boolean matches(String candidate, String hash) {
        return candidate != null && !candidate.isBlank() && hash != null && passwordEncoder.matches(candidate.trim(), hash);
    }
}
