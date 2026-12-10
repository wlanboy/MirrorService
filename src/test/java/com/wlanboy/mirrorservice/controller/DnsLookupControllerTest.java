package com.wlanboy.mirrorservice.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.wlanboy.mirrorservice.network.NetworkProbe;

import java.net.InetAddress;
import java.net.UnknownHostException;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DnsLookupController.class)
class DnsLookupControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NetworkProbe networkProbe;

    // ---------------------------------------------------------
    // DNS Resolve
    // ---------------------------------------------------------

    @Test
    void testResolveDns_success() throws Exception {
        InetAddress addr = InetAddress.getByName("93.184.216.34");
        when(networkProbe.getAllByName("example.com")).thenReturn(new InetAddress[]{addr});

        mockMvc.perform(get("/resolve/example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0]").value("93.184.216.34"));
    }

    @Test
    void testResolveDns_multipleAddresses() throws Exception {
        InetAddress addr1 = InetAddress.getByName("93.184.216.34");
        InetAddress addr2 = InetAddress.getByName("2606:2800:21f:cb07:6820:80da:af6b:8b2c");
        when(networkProbe.getAllByName("example.com")).thenReturn(new InetAddress[]{addr1, addr2});

        mockMvc.perform(get("/resolve/example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void testResolveDns_unknownHost() throws Exception {
        when(networkProbe.getAllByName("unknown.example")).thenThrow(new UnknownHostException("unknown.example"));

        mockMvc.perform(get("/resolve/unknown.example"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value(DnsLookupController.UNKNOWN_HOST_DETAIL))
                .andExpect(jsonPath("$.instance").value("/resolve/unknown.example"));
    }

    // ---------------------------------------------------------
    // Ping
    // ---------------------------------------------------------

    @Test
    void testPing_success() throws Exception {
        InetAddress addr = InetAddress.getByName("93.184.216.34");
        when(networkProbe.getByName("example.com")).thenReturn(addr);
        when(networkProbe.isReachable(addr, 1000)).thenReturn(true);

        mockMvc.perform(get("/ping/example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hostname").value("example.com"))
                .andExpect(jsonPath("$.resolvedIp").value("93.184.216.34"))
                .andExpect(jsonPath("$.reachable").value(true))
                .andExpect(jsonPath("$.responseTimeMs").isNumber());
    }

    @Test
    void testPing_timeout() throws Exception {
        InetAddress addr = InetAddress.getByName("192.0.2.1");
        when(networkProbe.getByName("192.0.2.1")).thenReturn(addr);
        when(networkProbe.isReachable(addr, 1000)).thenReturn(false);

        mockMvc.perform(get("/ping/192.0.2.1"))
                .andExpect(status().isRequestTimeout())
                .andExpect(jsonPath("$.reachable").value(false));
    }

    @Test
    void testPing_unknownHost() throws Exception {
        when(networkProbe.getByName("unknown.example")).thenThrow(new UnknownHostException("unknown.example"));

        mockMvc.perform(get("/ping/unknown.example"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.hostname").value("unknown.example"))
                .andExpect(jsonPath("$.reachable").value(false));
    }

    @Test
    void testPing_withCustomTimeout() throws Exception {
        InetAddress addr = InetAddress.getByName("93.184.216.34");
        when(networkProbe.getByName("example.com")).thenReturn(addr);
        when(networkProbe.isReachable(addr, 2000)).thenReturn(true);

        mockMvc.perform(get("/ping/example.com").param("timeoutMs", "2000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reachable").value(true));
    }

    @Test
    void testPing_maxTimeoutAccepted() throws Exception {
        InetAddress addr = InetAddress.getByName("93.184.216.34");
        when(networkProbe.getByName("example.com")).thenReturn(addr);
        when(networkProbe.isReachable(addr, 10000)).thenReturn(true);

        mockMvc.perform(get("/ping/example.com").param("timeoutMs", "10000"))
                .andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {"-1", "0", "10001"})
    void testPing_timeoutOutOfRange(String timeoutMs) throws Exception {
        mockMvc.perform(get("/ping/example.com").param("timeoutMs", timeoutMs))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));

        verifyNoInteractions(networkProbe);
    }
}
