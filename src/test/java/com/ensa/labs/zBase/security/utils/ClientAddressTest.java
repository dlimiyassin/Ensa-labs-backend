package com.ensa.labs.zBase.security.utils;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

class ClientAddressTest {

    private static MockHttpServletRequest request(String peer, String realIp) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr(peer);
        if (realIp != null) request.addHeader("X-Real-IP", realIp);
        return request;
    }

    @Test
    void trustsTheForwardedAddressOnlyFromALocalProxy() {
        assertThat(ClientAddress.of(request("127.0.0.1", "203.0.113.7"))).isEqualTo("203.0.113.7");
        assertThat(ClientAddress.of(request("172.18.0.3", "203.0.113.7"))).isEqualTo("203.0.113.7");
        assertThat(ClientAddress.of(request("198.51.100.20", "203.0.113.7")))
                .as("a client on the internet cannot choose its address").isEqualTo("198.51.100.20");
        assertThat(ClientAddress.of(request("127.0.0.1", null))).isEqualTo("127.0.0.1");
    }
}
