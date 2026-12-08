package com.ensa.labs.zBase.db.seeder;

import com.ensa.labs.recherche.bean.enums.MemberAssociationType;
import com.ensa.labs.zBase.db.data.MemberData;
import com.ensa.labs.zBase.security.bean.Role;
import com.ensa.labs.zBase.security.bean.User;
import com.ensa.labs.zBase.security.bean.enums.UserStatus;
import com.ensa.labs.zBase.security.constant.Roles;
import com.ensa.labs.zBase.security.dao.facade.UserDao;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Component
public class UserSeeder {

    /** Admin password when ENSA_ADMIN_PASSWORD is not set (local development). */
    private static final String DEFAULT_ADMIN_PASSWORD = "AA111";

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;
    private final String adminPassword;

    public UserSeeder(UserDao userDao, PasswordEncoder passwordEncoder,
                      @Value("${ENSA_ADMIN_PASSWORD:}") String adminPassword) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
        this.adminPassword = adminPassword;
    }

    public User seedAdmin(Map<String, Role> roles) {
        return userDao.findByUsername("admin").orElseGet(() -> {
            User user = new User();
            user.setUsername("admin");
            user.setCin("AA111");
            user.setEmail("admin@ensa.ma");
            user.setFirstName("System");
            user.setLastName("Admin");
            user.setEnabled(true);
            user.setStatus(UserStatus.ACTIF);
            user.setRoles(new HashSet<>(Set.of(roles.get(Roles.SUPER_ADMIN))));
            user.setPassword(passwordEncoder.encode(adminPassword.isBlank() ? DEFAULT_ADMIN_PASSWORD : adminPassword));
            return userDao.save(user);
        });
    }

    /**
     * Login account of a seeded member: username "firstname.lastname" (lower case), password = CIN,
     * login e-mail = the member's e-mail. Doctoral students get ROLE_DOCTORANT, the others ROLE_RESEARCHER.
     */
    public User createAccount(MemberData data, Map<String, Role> roles) {
        String username = (data.firstName() + "." + data.lastName()).toLowerCase(Locale.ROOT);
        return userDao.findByUsername(username).orElseGet(() -> {
            User user = new User();
            user.setUsername(username);
            user.setCin(generateCin(data));
            user.setFirstName(data.firstName());
            user.setLastName(data.lastName());
            user.setEmail(data.email());
            user.setEnabled(true);
            user.setStatus(UserStatus.ACTIF);
            String role = data.associationType() == MemberAssociationType.DOCTORANT ? Roles.DOCTORANT : Roles.RESEARCHER;
            user.setRoles(new HashSet<>(Set.of(roles.get(role))));
            user.setPassword(passwordEncoder.encode(user.getCin()));
            return userDao.save(user);
        });
    }

    /** First 8 characters of FIRSTNAMELASTNAME (no dot, no accents), padded with zeros. */
    private String generateCin(MemberData data) {
        String base = Normalizer.normalize(data.firstName() + data.lastName(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toUpperCase(Locale.ROOT);
        return base.length() > 8 ? base.substring(0, 8) : (base + "00000000").substring(0, 8);
    }
}
