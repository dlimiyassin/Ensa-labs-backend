package com.ensa.labs.zBase.security.utils;

import jakarta.servlet.http.HttpServletRequest;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Address of the client of a request, for rate limiting.
 * <p>
 * Behind the web server (nginx) every request comes from a local or private address, and the real
 * client is in the {@code X-Real-IP} header set by nginx. That header is only trusted when the direct
 * peer is such a proxy: a client reaching the API directly cannot choose its own address.
 */
public final class ClientAddress {

    private ClientAddress() {
    }

    public static String of(HttpServletRequest request) {
        String peer = request.getRemoteAddr();
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank() && isProxy(peer)) {
            return realIp.trim();
        }
        return peer;
    }

    private static boolean isProxy(String address) {
        if (address == null || address.isBlank()) return false;
        try {
            InetAddress inet = InetAddress.getByName(address);   // a literal IP: no DNS lookup
            return inet.isLoopbackAddress() || inet.isSiteLocalAddress();
        } catch (UnknownHostException e) {
            return false;
        }
    }
}
