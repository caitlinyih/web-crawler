package com.webcrawler.url;

import java.net.URI;
import java.net.URISyntaxException;

public final class UrlNormaliser {

    private UrlNormaliser() {}

    public static String normalise(String rawUrl) {
        try {
            URI uri = new URI(rawUrl).normalize();

            String scheme = extractScheme(uri);
            String host = uri.getHost();
            if (scheme == null || host == null) return rawUrl;

            host = host.toLowerCase();
            int port = stripDefaultPort(scheme, uri.getPort());
            String path = normalisePath(uri.getRawPath());
            String query = stripEmptyQuery(uri.getRawQuery());

            return new URI(scheme, null, host, port, path, query, null).toString();
        } catch (URISyntaxException e) {
            System.err.println("Failed to normalise URL, using raw value: " + rawUrl);
            return rawUrl;
        }
    }

    private static String extractScheme(URI uri) {
        return uri.getScheme() == null ? null : uri.getScheme().toLowerCase();
    }

    private static int stripDefaultPort(String scheme, int port) {
        boolean isDefault = ("https".equals(scheme) && port == 443)
                         || ("http".equals(scheme) && port == 80);
        return isDefault ? -1 : port;
    }

    private static String normalisePath(String path) {
        if (path == null || path.isEmpty()) return "/";

        path = path.replaceAll("/+", "/");

        while (path.length() > 1 && path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        return path;
    }

    private static String stripEmptyQuery(String query) {
        return (query != null && query.isEmpty()) ? null : query;
    }
}
