package org.zaproxy.zap.model;

import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@SuppressWarnings("removal")
@Deprecated(since = "2.14.0", forRemoval = true)
public final class Vulnerabilities {

    private static final Logger LOGGER = LogManager.getLogger(Vulnerabilities.class);

    private static Provider provider;

    private Vulnerabilities() {}

    public static void setProvider(Provider provider) {
        Vulnerabilities.provider = provider;
    }

    public static List<Vulnerability> getAllVulnerabilities() {
        var local = provider;
        if (local == null) {
            logNoProvider();
            return List.of();
        }
        return local.getAll();
    }

    private static void logNoProvider() {
        LOGGER.error("No provider found.", new Exception());
    }

    public static Vulnerability getVulnerability(String id) {
        var local = provider;
        if (local == null) {
            logNoProvider();
            return null;
        }
        return local.get(id);
    }

    public static String getDescription(Vulnerability vuln) {
        if (vuln != null) {
            return vuln.getDescription();
        }
        return "Failed to load vulnerability description from file";
    }

    public static String getSolution(Vulnerability vuln) {
        if (vuln != null) {
            return vuln.getSolution();
        }
        return "Failed to load vulnerability solution from file";
    }

    public static String getReference(Vulnerability vuln) {
        if (vuln != null) {
            StringBuilder sb = new StringBuilder();
            for (String ref : vuln.getReferences()) {
                if (sb.length() > 0) {
                    sb.append('\n');
                }
                sb.append(ref);
            }
            return sb.toString();
        }
        return "Failed to load vulnerability reference from file";
    }

    public interface Provider {

        List<Vulnerability> getAll();

        Vulnerability get(String id);
    }
}
