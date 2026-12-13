package com.ensa.labs.zBase.db.seeder;

import com.ensa.labs.recherche.bean.enums.MemberAssociationType;
import com.ensa.labs.zBase.db.data.MemberData;
import com.ensa.labs.zBase.db.data.StaffData;
import com.ensa.labs.zBase.security.bean.Role;
import com.ensa.labs.zBase.security.bean.User;
import com.ensa.labs.zBase.security.bean.enums.UserStatus;
import com.ensa.labs.zBase.security.constant.Roles;
import com.ensa.labs.zBase.security.dao.facade.UserDao;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Login accounts of the seed. Username: the local part of the e-mail ("r.allaoui"); initial
 * password: the CIN when known, otherwise {@link SeedCredentials#DEFAULT_PASSWORD}.
 * An existing account is never overwritten (its password in particular).
 */
@Component
public class UserSeeder {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;
    private final SeedCredentials credentials;

    public UserSeeder(UserDao userDao, PasswordEncoder passwordEncoder, SeedCredentials credentials) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
        this.credentials = credentials;
    }

    /** Ensured on every start: the four super administrators exist and have that role. */
    public void seedSuperAdmins(Map<String, Role> roles) {
        Role superAdmin = roles.get(Roles.SUPER_ADMIN);
        for (StaffData.Admin admin : StaffData.SUPER_ADMINS) {
            User user = findOrCreate(admin.firstName(), admin.lastName(), admin.email(), superAdmin);
            grant(user, superAdmin);
        }
    }

    /** Account of a seeded lab member: doctoral students get ROLE_DOCTORANT, the others ROLE_RESEARCHER. */
    public User createAccount(MemberData data, Map<String, Role> roles) {
        Role role = roles.get(data.associationType() == MemberAssociationType.DOCTORANT ? Roles.DOCTORANT : Roles.RESEARCHER);
        User user = findOrCreate(data.firstName(), data.lastName(), data.email(), role);
        grant(user, role);   // a super administrator who is also a lab member keeps both roles
        return user;
    }

    /** One researcher account per professor of the staff list (those already created are kept). */
    public void seedStaffAccounts(Map<String, Role> roles) {
        for (StaffData.Prof prof : StaffData.ENSA_PROFS) {
            findOrCreate(prof.firstName(), prof.lastName(), prof.email(), roles.get(Roles.RESEARCHER));
        }
    }

    private User findOrCreate(String firstName, String lastName, String email, Role role) {
        String username = StaffData.username(firstName, lastName, email);
        return userDao.findByUsername(username).orElseGet(() -> {
            String cin = credentials.cinOf(firstName, lastName, email);
            User user = new User();
            user.setUsername(username);
            user.setCin(cin);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setEmail(email);
            user.setEnabled(true);
            user.setStatus(UserStatus.ACTIF);
            user.setRoles(new HashSet<>(Set.of(role)));
            user.setPassword(passwordEncoder.encode(credentials.initialPassword(cin)));
            return userDao.save(user);
        });
    }

    private void grant(User user, Role role) {
        if (user.getRoles().stream().noneMatch(r -> role.getName().equals(r.getName()))) {
            Set<Role> updated = new HashSet<>(user.getRoles());
            updated.add(role);
            user.setRoles(updated);
            userDao.save(user);
        }
    }
}
