package com.webcrawler.url;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class UrlNormaliserTest {

    @Test
    void stripsFragmentAndTrailingSlash() {
        assertEquals("https://example.com/about", UrlNormaliser.normalise("https://example.com/about/#team"));
    }

    @Test
    void lowercasesHost() {
        assertEquals("https://example.com/About", UrlNormaliser.normalise("https://Example.COM/About"));
    }

    @Test
    void stripsDefaultPort() {
        assertEquals("https://example.com/page", UrlNormaliser.normalise("https://example.com:443/page"));
    }

    @Test
    void preservesQueryParameters() {
        assertEquals("https://example.com/search?q=test", UrlNormaliser.normalise("https://example.com/search?q=test"));
    }

    @Test
    void normalisesPathDotSegments() {
        assertEquals("https://example.com/c", UrlNormaliser.normalise("https://example.com/a/b/../../c"));
    }

    @Test
    void returnsMalformedUrlAsIs() {
        assertEquals("not-a-url", UrlNormaliser.normalise("not-a-url"));
    }
}
