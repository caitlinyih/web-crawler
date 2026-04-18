package com.webcrawler.parse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class LinkExtractorTest {

    private final LinkExtractor extractor = new LinkExtractor();

    @Test
    void extractsAbsoluteAndRelativeLinks() {
        String html = """
                <html><body>
                    <a href="https://example.com/about">About</a>
                    <a href="/blog">Blog</a>
                </body></html>
                """;
        List<String> links = extractor.extract(html, "https://example.com/");
        assertEquals(List.of("https://example.com/about", "https://example.com/blog"), links);
    }

    @Test
    void ignoresNonHttpLinks() {
        String html = """
                <html><body>
                    <a href="mailto:test@example.com">Email</a>
                    <a href="javascript:void(0)">Click</a>
                </body></html>
                """;
        List<String> links = extractor.extract(html, "https://example.com/");
        assertTrue(links.isEmpty());
    }

    @Test
    void handlesNoLinks() {
        List<String> links = extractor.extract("<html><body>No links</body></html>", "https://example.com/");
        assertTrue(links.isEmpty());
    }
}
