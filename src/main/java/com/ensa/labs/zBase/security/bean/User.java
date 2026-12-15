package com.ensa.labs.zBase.security.bean;

import com.ensa.labs.zBase.security.bean.enums.UserStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    // used for login
    @Column(unique = true, nullable = false, length = 80)
    private String username;

    @Column(unique = true, length = 150)
    private String email;

    @Column(length = 30)
    private String cin;

    @Column(length = 100)
    private String firstName;

    @Column(length = 100)
    private String lastName;

    private String phoneNumber;

    @Column(nullable = false)
    private String password;

    private boolean enabled = false;

    @Enumerated(EnumType.STRING)
    private UserStatus status = UserStatus.EN_ATTENTE;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Instant lastLogin;

    @JsonIgnore
    private Integer failedLogins;

    @JsonIgnore
    private Instant loginWindowStart;

    @JsonIgnore
    private Instant loginBlockedUntil;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();


    /**
     * Version of the refresh tokens: it goes up when the password changes or the account is
     * disabled, and a refresh token of an older version is refused. Access tokens are not checked
     * and stay valid until they expire (30 minutes).
     */
    @JsonIgnore
    @Column(name = "token_version")
    private Integer tokenVersion;

    /** The user must choose a new password before using the dashboard (initial or admin-set password). */
    @JsonIgnore
    @Column(name = "must_change_password")
    private Boolean mustChangePassword;

    public User() {
    }

    public int getTokenVersion() {
        return tokenVersion == null ? 0 : tokenVersion;
    }

    /** Makes every refresh token issued so far unusable. */
    public void revokeTokens() {
        tokenVersion = getTokenVersion() + 1;
    }

    public boolean isMustChangePassword() {
        return Boolean.TRUE.equals(mustChangePassword);
    }

    /** Ends the temporary login block (failed attempts) of the account. */
    public void clearLoginFailures() {
        failedLogins = null;
        loginWindowStart = null;
        loginBlockedUntil = null;
    }

    /** True for accounts saved before the flag existed: nobody decided yet (see InitialPasswordCheck). */
    public boolean isMustChangePasswordUnset() {
        return mustChangePassword == null;
    }

    public void setMustChangePassword(boolean mustChangePassword) {
        this.mustChangePassword = mustChangePassword;
    }

    /** A new password revokes the refresh tokens issued with the previous one. */
    public void setPassword(String password) {
        if (this.password != null && !this.password.equals(password)) {
            revokeTokens();
        }
        this.password = password;
    }

    /** Disabling the account revokes its refresh tokens. */
    public void setEnabled(boolean enabled) {
        if (this.enabled && !enabled) {
            revokeTokens();
        }
        this.enabled = enabled;
    }

    /** Blocking the account revokes its refresh tokens. */
    public void setStatus(UserStatus status) {
        if (this.status != UserStatus.BLOQUE && status == UserStatus.BLOQUE) {
            revokeTokens();
        }
        this.status = status;
    }

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User user)) return false; return Objects.equals(getId(), user.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }
}
