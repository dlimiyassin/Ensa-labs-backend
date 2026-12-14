package com.ensa.labs.zBase.security.dao.facade;

import com.ensa.labs.zBase.security.bean.Role;
import com.ensa.labs.zBase.security.bean.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface UserDao extends JpaRepository<User, String> {

    Optional<User> findByUsername(String username);

    // Serialize attempts for one account, including logins through its email alias.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.username = :username")
    Optional<User> findForLogin(@Param("username") String username);

    // Read only the name before locking. Loading the full entity here could cache a stale counter.
    interface LoginName { String getUsername(); }
    List<LoginName> findFirst2ByEmailIgnoreCase(String email);

    Optional<User> findByEmail(String email);
    List<User> findTop2ByEmailIgnoreCase(String email);

    List<User> findUsersByRoles(Set<Role> roles);
}
