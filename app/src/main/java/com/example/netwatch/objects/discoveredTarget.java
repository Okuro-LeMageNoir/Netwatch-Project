package com.example.netwatch.objects;

import java.util.Objects;

/** Identifies one SNMP agent by its IPv4 address and UDP port. */
public final class discoveredTarget {
    private final ipv4 address;
    private final int port;

    public discoveredTarget(ipv4 address, int port) {
        this.address = Objects.requireNonNull(address, "address");
        if (port < 1 || port > 65535) throw new IllegalArgumentException("Invalid UDP port");
        this.port = port;
    }

    public ipv4 getAddress() { return address; }
    public int getPort() { return port; }

    @Override public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof discoveredTarget)) return false;
        discoveredTarget that = (discoveredTarget) other;
        return port == that.port && address.toString().equals(that.address.toString());
    }
    @Override public int hashCode() { return Objects.hash(address.toString(), port); }
}
