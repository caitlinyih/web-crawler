package com.webcrawler.url;

import java.net.URI;
import java.net.URISyntaxException;

public class HostFilter {

    private final String allowedHost;

    public HostFilter(String startUrl) {
        this.allowedHost = extractHost(startUrl);
    }

    public boolean isSameHost(String url) {
        try {
            String host = new URI(url).getHost();
            return host != null && host.equalsIgnoreCase(allowedHost);
        } catch (URISyntaxException e) {
            System.err.println("Malformed URL skipped in host check: " + url);
            return false;
        }
    }

    private static String extractHost(String url) {
        try {
            URI uri = new URI(url);

            String scheme = uri.getScheme();
            if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) {
                throw new IllegalArgumentException("URL must use http or https: " + url);
            }

            String host = uri.getHost();
            if (host == null || host.isBlank()) {
                throw new IllegalArgumentException("URL has no host: " + url);
            }

            return host.toLowerCase();
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Invalid URL: " + url, e);
        }
    }
}
