package com.wlanboy.mirrorservice.network;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;

import org.springframework.stereotype.Component;

/**
 * Kapselt die blockierenden Netzwerkaufrufe von {@link InetAddress} (DNS-Auflösung und
 * Erreichbarkeitstest), damit Tests sie ersetzen können.
 */
@Component
public class NetworkProbe {

    public InetAddress[] getAllByName(String hostname) throws UnknownHostException {
        return InetAddress.getAllByName(hostname);
    }

    public InetAddress getByName(String hostname) throws UnknownHostException {
        return InetAddress.getByName(hostname);
    }

    public boolean isReachable(InetAddress address, int timeoutMs) throws IOException {
        return address.isReachable(timeoutMs);
    }
}
