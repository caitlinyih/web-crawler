package com.webcrawler.url;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HostFilterTest {

    private final HostFilter filter = new HostFilter("https://crawlme.monzo.com/");

    @Test
    void acceptsSameHost() {
        assertTrue(filter.isSameHost("https://crawlme.monzo.com/about"));
    }

    @Test
    void rejectsDifferentHost() {
        assertFalse(filter.isSameHost("https://monzo.com/careers"));
        assertFalse(filter.isSameHost("https://facebook.com/monzo"));
    }

    @Test
    void rejectsMalformedUrl() {
        assertFalse(filter.isSameHost("not-a-valid-url"));
    }
}
