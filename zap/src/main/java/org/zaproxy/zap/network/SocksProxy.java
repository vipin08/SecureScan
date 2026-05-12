package org.zaproxy.zap.network;

import java.util.Objects;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Deprecated
public class SocksProxy {

    private static final Logger logger = LogManager.getLogger(SocksProxy.class);

    public enum Version {

        SOCKS4a(4),

        SOCKS5(5);

        private final int number;

        Version(int number) {
            this.number = number;
        }

        public int number() {
            return number;
        }

        public static Version from(String value) {
            if (value == null || value.isEmpty()) {
                return SOCKS5;
            }
            int number;
            try {
                number = Integer.parseInt(value);
            } catch (NumberFormatException e) {
                logger.warn("Failed to parse the version: {}", value, e);
                return SOCKS5;
            }

            if (number == SOCKS4a.number) {
                return SOCKS4a;
            }
            if (number == SOCKS5.number) {
                return SOCKS5;
            }

            logger.warn("Unknown version: {}", value);
            return SOCKS5;
        }
    }

    private final String host;
    private final int port;
    private final Version version;
    private final boolean useDns;

    public SocksProxy(String host, int port) {
        this(host, port, Version.SOCKS5, true);
    }

    public SocksProxy(String host, int port, Version version, boolean useDns) {
        Objects.requireNonNull(host, "The host must not be null.");
        Objects.requireNonNull(version, "The version must not be null.");
        if (host.isEmpty()) {
            throw new IllegalArgumentException("The host must not be empty.");
        }
        if (port <= 0 || port > 65535) {
            throw new IllegalArgumentException(
                    "The port is not valid, must be between 0 and 65535.");
        }
        this.host = host;
        this.port = port;
        this.version = version;
        this.useDns = useDns;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public Version getVersion() {
        return version;
    }

    public boolean isUseDns() {
        return useDns;
    }

    @Override
    public int hashCode() {
        return Objects.hash(host, port, useDns, version.number);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        SocksProxy other = (SocksProxy) obj;
        return Objects.equals(host, other.host)
                && port == other.port
                && useDns == other.useDns
                && version == other.version;
    }

    @Override
    public String toString() {
        StringBuilder strBuilder = new StringBuilder(75);
        strBuilder.append("[Host=").append(host);
        strBuilder.append(", Port=").append(port);
        strBuilder.append(", Version=").append(version.number);
        strBuilder.append(", UseDns=").append(useDns);
        strBuilder.append(']');
        return strBuilder.toString();
    }
}
