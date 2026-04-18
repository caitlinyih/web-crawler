package com.webcrawler.parse;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

public class LinkExtractor {

    public List<String> extract(String html, String baseUrl) {
        try {
            Document doc = Jsoup.parse(html, baseUrl);
            List<String> links = new ArrayList<>();

            for (Element anchor : doc.select("a[href]")) {
                if (anchor.attr("href").trim().isEmpty()) continue;
                String href = anchor.attr("abs:href");
                if (href.startsWith("http://") || href.startsWith("https://")) {
                    links.add(href);
                }
            }

            return links;
        } catch (Exception e) {
            System.err.println("Failed to extract links from " + baseUrl + ": " + e.getMessage());
            return Collections.emptyList();
        }
    }
}
