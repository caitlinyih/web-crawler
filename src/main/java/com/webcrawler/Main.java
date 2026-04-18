package com.webcrawler;

import com.webcrawler.fetch.HttpClientPageFetcher;
import com.webcrawler.fetch.PageFetcher;
import com.webcrawler.parse.LinkExtractor;
import com.webcrawler.url.HostFilter;

public class Main {

    private static final String DEFAULT_URL = "https://crawlme.monzo.com/";
    private static final int DEFAULT_CONCURRENCY = 50;

    public static void main(String[] args) {
        try {
            String startUrl = args.length > 0 ? args[0] : DEFAULT_URL;
            int concurrency = args.length > 1 ? parseConcurrency(args[1]) : DEFAULT_CONCURRENCY;

            System.out.println("Starting crawl from: " + startUrl);
            System.out.println();

            PageFetcher fetcher = new HttpClientPageFetcher();
            LinkExtractor extractor = new LinkExtractor();
            HostFilter hostFilter = new HostFilter(startUrl);

            WebCrawler crawler = new WebCrawler(fetcher, extractor, hostFilter, System.out, concurrency);
            crawler.crawl(startUrl);

            System.out.println("Crawl complete.");
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Unexpected error during crawl");
            e.printStackTrace(System.err);
            System.exit(1);
        }
    }

    private static int parseConcurrency(String value) {
        try {
            int concurrency = Integer.parseInt(value);
            if (concurrency <= 0) {
                throw new IllegalArgumentException("Concurrency must be greater than 0");
            }
            return concurrency;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Concurrency must be a valid integer: " + value, e);
        }
    }
}
