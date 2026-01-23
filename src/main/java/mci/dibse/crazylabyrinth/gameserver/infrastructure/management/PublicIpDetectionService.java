package mci.dibse.crazylabyrinth.gameserver.infrastructure.management;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.List;

/**
 * Service for detecting the server's public IP address.
 * <p>
 * Uses external IP detection services to determine the public-facing IP address.
 * Implements fallback logic across multiple services to ensure reliability.
 * </p>
 */
@Service
public class PublicIpDetectionService {

    /**
     * Logger instance for logging IP detection events.
     */
    private static final Logger log = LoggerFactory.getLogger(PublicIpDetectionService.class);

    /**
     * List of public IP detection services to try, in order of preference.
     */
    private static final List<String> IP_DETECTION_SERVICES = List.of(
            "https://api.ipify.org",
            "https://checkip.amazonaws.com",
            "https://icanhazip.com",
            "https://ifconfig.me/ip",
            "https://api.my-ip.io/v1/ip"
    );

    /**
     * Timeout for IP detection requests.
     */
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(5);

    /**
     * REST template for making HTTP requests to IP detection services.
     */
    private final RestTemplate restTemplate;

    /**
     * Constructs a PublicIpDetectionService with a configured RestTemplate.
     */
    public PublicIpDetectionService() {
        this.restTemplate = new RestTemplate();
    }

    /**
     * Detects the public IP address of the server.
     * <p>
     * Tries multiple IP detection services in sequence until one succeeds.
     * Returns the first successful result, or {@code null} if all services fail.
     * </p>
     *
     * @return The detected public IP address, or {@code null} if detection fails.
     */
    public String detectPublicIp() {
        log.debug("Starting public IP detection...");

        for (String serviceUrl : IP_DETECTION_SERVICES) {
            try {
                log.debug("Attempting to detect IP from: {}", serviceUrl);
                String ip = restTemplate.getForObject(serviceUrl, String.class);

                if (ip != null && !ip.trim().isEmpty()) {
                    String cleanIp = ip.trim();
                    if (isValidIpAddress(cleanIp)) {
                        log.info("Successfully detected public IP: {} (from: {})", cleanIp, serviceUrl);
                        return cleanIp;
                    } else {
                        log.warn("Invalid IP address returned from {}: {}", serviceUrl, cleanIp);
                    }
                }
            } catch (Exception e) {
                log.debug("Failed to detect public IP from {}: {}", serviceUrl, e.getMessage());
            }
        }

        log.error("Failed to detect public IP from all {} services", IP_DETECTION_SERVICES.size());
        return null;
    }

    /**
     * Validates if a string is a valid IPv4 address.
     *
     * @param ip The IP address string to validate.
     * @return {@code true} if the string is a valid IPv4 address, {@code false} otherwise.
     */
    private boolean isValidIpAddress(String ip) {
        if (ip == null || ip.isEmpty()) {
            return false;
        }

        String[] parts = ip.split("\\.");
        if (parts.length != 4) {
            return false;
        }

        try {
            for (String part : parts) {
                int value = Integer.parseInt(part);
                if (value < 0 || value > 255) {
                    return false;
                }
            }
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
