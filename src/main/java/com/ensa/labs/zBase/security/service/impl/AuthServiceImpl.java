package com.ensa.labs.zBase.security.service.impl;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.ensa.labs.zBase.security.bean.Role;
import com.ensa.labs.zBase.security.bean.User;
import com.ensa.labs.zBase.security.bean.enums.UserStatus;
import com.ensa.labs.zBase.security.constant.Roles;
import com.ensa.labs.zBase.security.dao.facade.RoleDao;
import com.ensa.labs.zBase.security.dao.facade.UserDao;
import com.ensa.labs.zBase.security.service.facade.AuthService;
import com.ensa.labs.zBase.security.service.facade.UserService;
import com.ensa.labs.zBase.security.utils.JWTHelper;
import com.ensa.labs.zBase.security.utils.SecurityUtil;
import com.ensa.labs.zBase.security.ws.dto.JWTAuthResponse;
import com.ensa.labs.zBase.security.ws.dto.LoginDto;
import com.ensa.labs.zBase.security.ws.dto.RegisterDto;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.ensa.labs.zBase.security.constant.JWTUtil.REFRESH_TOKEN_TYPE;
import static com.ensa.labs.zBase.security.constant.JWTUtil.TOKEN_VERSION_CLAIM;

@Service
public class AuthServiceImpl implements AuthService {
    private final UserDao userDao;
    private final RoleDao roleDao;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JWTHelper jwtHelper;
    private final UserService userService;

    public AuthServiceImpl(UserDao userDao, RoleDao roleDao, PasswordEncoder passwordEncoder,
                           AuthenticationManager authenticationManager, JWTHelper jwtHelper,
                           UserService userService) {
        this.userDao = userDao;
        this.roleDao = roleDao;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtHelper = jwtHelper;
        this.userService = userService;
    }

    @Override
    @Transactional(noRollbackFor = BadCredentialsException.class)
    public JWTAuthResponse login(LoginDto loginDto) {
        String identifier = loginDto.getUsername().strip();
        String username = identifier;
        if (identifier.contains("@")) {
            List<UserDao.LoginName> matches = userDao.findFirst2ByEmailIgnoreCase(identifier);
            if (matches.size() > 1) throw invalidLogin();
            if (!matches.isEmpty()) username = matches.getFirst().getUsername();
        }
        if (SecurityUtil.isRetiredUsername(username)) throw invalidLogin();
        User account = userDao.findForLogin(username).orElse(null);
        Instant now = Instant.now();
        if (account != null && LoginAttempts.blocked(account, now)) {
            throw new AccountBlockedException(account.getLoginBlockedUntil(), now);
        }

        Authentication authenticate;
        try {
            authenticate = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, loginDto.getPassword()));
        } catch (BadCredentialsException e) {
            if (account != null) {
                LoginAttempts.failed(account, now);
                // The attempt that reaches the limit already says so.
                if (LoginAttempts.blocked(account, now)) throw new AccountBlockedException(account.getLoginBlockedUntil(), now);
            }
            throw invalidLogin();
        } catch (AuthenticationException e) {
            throw invalidLogin();
        }
        if (account == null) throw invalidLogin();
        LoginAttempts.clear(account);
        org.springframework.security.core.userdetails.User user = (org.springframework.security.core.userdetails.User) authenticate.getPrincipal();
        userService.updateLastLogin(user.getUsername());
        return issueTokens(account, user.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList());
    }

    @Override
    @Transactional(readOnly = true)
    public JWTAuthResponse refresh(String refreshToken) {
        DecodedJWT decoded;
        try {
            decoded = jwtHelper.verify(refreshToken, REFRESH_TOKEN_TYPE);
        } catch (JWTVerificationException e) {
            throw new BadCredentialsException("Invalid or expired refresh token");
        }
        User user = userDao.findByUsername(decoded.getSubject())
                .orElseThrow(() -> new BadCredentialsException("Invalid or expired refresh token"));
        if (!user.isEnabled() || user.getStatus() == UserStatus.BLOQUE) {
            throw new BadCredentialsException("Account disabled");
        }
        // Issued before the last password change or deactivation (or before versions existed): refused.
        Integer version = decoded.getClaim(TOKEN_VERSION_CLAIM).asInt();
        if (version == null || version != user.getTokenVersion()) {
            throw new BadCredentialsException("Invalid or expired refresh token");
        }
        return issueTokens(user, user.getRoles().stream().map(Role::getName).toList());
    }

    @Override
    @Transactional
    public String register(RegisterDto registerDto) {
        if (SecurityUtil.isRetiredUsername(registerDto.getUsername())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This username is reserved");
        }
        if (userDao.findByUsername(registerDto.getUsername()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
        }
        Set<Role> roles = new HashSet<>();
        roles.add(roleDao.findByName(Roles.RESEARCHER).orElseThrow(() -> new IllegalStateException(Roles.RESEARCHER + " role not found")));
        User user = new User();
        user.setFirstName(registerDto.getFirstName());
        user.setLastName(registerDto.getLastName());
        user.setPhoneNumber(registerDto.getPhoneNumber());
        user.setEmail(registerDto.getEmail());
        user.setUsername(registerDto.getUsername());
        user.setCin(registerDto.getCin());
        user.setEnabled(true);
        user.setStatus(UserStatus.ACTIF);
        user.setPassword(passwordEncoder.encode(registerDto.getCin()));
        user.setMustChangePassword(true);
        user.setRoles(roles);
        return userDao.save(user).getId();
    }

    private static BadCredentialsException invalidLogin() {
        return new BadCredentialsException("Username or Password incorrect");
    }

    @Override
    public JWTAuthResponse issueTokens(User user, List<String> roles) {
        boolean mustChange = user.isMustChangePassword();
        return new JWTAuthResponse(
                jwtHelper.generateAccessToken(user.getUsername(), roles, mustChange),
                jwtHelper.generateRefreshToken(user.getUsername(), user.getTokenVersion()),
                jwtHelper.getAccessTokenExpirationMs() / 1000,
                mustChange);
    }
}
