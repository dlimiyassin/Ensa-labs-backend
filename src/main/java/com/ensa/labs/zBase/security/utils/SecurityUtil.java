package com.ensa.labs.zBase.security.utils;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;

import java.security.SecureRandom;
import java.util.regex.Pattern;

public class SecurityUtil {

    // Retire the eight former shared identities, including credentials and tokens issued before upgrade.
    private static final Pattern RETIRED_USERNAME =
            Pattern.compile("ensa-test-(super-admin|lab-director|team-leader|researcher)-[ab]");

    public static boolean isRetiredUsername(String username) {
        return username != null && RETIRED_USERNAME.matcher(username).matches();
    }

    public static String getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof UsernamePasswordAuthenticationToken) {
            return (String) authentication.getPrincipal();
        } else if (authentication.getPrincipal() instanceof User) {
            return ((User) authentication.getPrincipal()).getUsername();
        } else {
            throw new RuntimeException("User not found in the security context");
        }
    }


    public static String generatePassword() {
        SecureRandom random = new SecureRandom();
        int length = random.nextInt(5) + 8; // generates a random number between 8 and 12
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789@!#$%^&*()_+-=<>?/{}[]|";

        StringBuilder password = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int index = random.nextInt(characters.length());
            password.append(characters.charAt(index));
        }
        return password.toString();
    }
}
