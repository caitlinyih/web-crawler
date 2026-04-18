package com.webcrawler;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.webcrawler.fetch.PageFetcher;
import com.webcrawler.parse.LinkExtractor;
import com.webcrawler.url.HostFilter;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class WebCrawlerTest {

    static class StubPageFetcher implements PageFetcher {
        private final Map<String, String> pages;

        StubPageFetcher(Map<String, String> pages) {
            this.pages = pages;
        }

        @Override
        public Optional<String> fetch(String url) {
            return Optional.ofNullable(pages.get(url));
        }
    }

    @Test
    void followsSameHostLinks() {
        String output = crawlAndCapture(Map.of(
                "https://example.com/", html("https://example.com/about"),
                "https://example.com/about", html()
        ), "https://example.com/");

        assertTrue(output.contains("Crawling: https://example.com/"));
        assertTrue(output.contains("Crawling: https://example.com/about"));
    }

    @Test
    void doesNotCrawlExternalLinks() {
        String output = crawlAndCapture(Map.of(
                "https://example.com/", html("https://facebook.com/page")
        ), "https://example.com/");

        assertTrue(output.contains("https://facebook.com/page"));
        assertFalse(output.contains("Crawling: https://facebook.com"));
    }

    @Test
    void doesNotVisitSamePageTwice() {
        String output = crawlAndCapture(Map.of(
                "https://example.com/a", html("https://example.com/b"),
                "https://example.com/b", html("https://example.com/a")
        ), "https://example.com/a");

        assertEquals(output.indexOf("Crawling: https://example.com/a\n"),
                output.lastIndexOf("Crawling: https://example.com/a\n"));
    }

    @Test
    void handlesUnfetchablePages() {
        assertDoesNotThrow(() -> crawlAndCapture(Map.of(
                "https://example.com/", html("https://example.com/missing")
        ), "https://example.com/"));
    }

    private String crawlAndCapture(Map<String, String> pages, String startUrl) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        new WebCrawler(
            new StubPageFetcher(pages),
            new LinkExtractor(),
            new HostFilter(startUrl),
            new PrintStream(out),
            1
        ).crawl(startUrl);
        return out.toString();
    }

    private static String html(String... hrefs) {
        StringBuilder sb = new StringBuilder("<html><body>");
        for (String href : hrefs) {
            sb.append("<a href=\"").append(href).append("\">link</a>");
        }
        sb.append("</body></html>");
        return sb.toString();
    }
}
