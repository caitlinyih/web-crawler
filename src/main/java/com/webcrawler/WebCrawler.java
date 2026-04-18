package com.webcrawler;

import com.webcrawler.fetch.PageFetcher;
import com.webcrawler.parse.LinkExtractor;
import com.webcrawler.url.HostFilter;
import com.webcrawler.url.UrlNormaliser;
import java.io.PrintStream;
import java.util.List;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class WebCrawler {

    private final PageFetcher fetcher;
    private final LinkExtractor extractor;
    private final HostFilter hostFilter;
    private final PrintStream output;
    private final int concurrency;

    private final Set<String> seen = ConcurrentHashMap.newKeySet();
    private final BlockingQueue<String> queue = new LinkedBlockingQueue<>();
    private final AtomicInteger unprocessed = new AtomicInteger(0);
    private final CountDownLatch completion = new CountDownLatch(1);

    public WebCrawler(PageFetcher fetcher, LinkExtractor extractor, HostFilter hostFilter,
                      PrintStream output, int concurrency) {
        this.fetcher = fetcher;
        this.extractor = extractor;
        this.hostFilter = hostFilter;
        this.output = output;
        this.concurrency = concurrency;
    }

    public void crawl(String startUrl) {
        long startTime = System.currentTimeMillis();

        String normalised = UrlNormaliser.normalise(startUrl);
        seen.add(normalised);
        queue.add(normalised);
        unprocessed.incrementAndGet();

        ExecutorService executor = Executors.newFixedThreadPool(concurrency);
        for (int i = 0; i < concurrency; i++) {
            executor.submit(this::worker);
        }

        try {
            completion.await();
        } catch (InterruptedException e) {
            System.err.println("Crawl interrupted while waiting for completion");
            Thread.currentThread().interrupt();
        } finally {
            executor.shutdownNow();
        }
        printSummary(System.currentTimeMillis() - startTime);
    }

    private void worker() {
        while (!Thread.currentThread().isInterrupted()) {
            String url;
            try {
                url = queue.poll(100, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
            if (url == null) continue;

            try {
                fetcher.fetch(url).ifPresent(body -> handleFetchResult(url, body));
            } catch (Exception e) {
                System.err.println("Failed to process " + url + ": " + e.getMessage());
            } finally {
                if (unprocessed.decrementAndGet() == 0) {
                    completion.countDown();
                }
            }
        }
    }

    private void handleFetchResult(String url, String html) {
        List<String> links = extractor.extract(html, url).stream()
                .distinct()
                .toList();

        printPage(url, links);
        links.forEach(this::enqueue);
    }

    private void printPage(String url, List<String> links) {
        synchronized (output) {
            output.println("Crawling: " + url);
            for (String link : links) {
                output.println("  -> " + link);
            }
            output.println();
        }
    }

    private void enqueue(String url) {
        String normalised = UrlNormaliser.normalise(url);
        if (hostFilter.isSameHost(normalised) && seen.add(normalised)) {
            unprocessed.incrementAndGet();
            queue.add(normalised);
        }
    }

    private void printSummary(long elapsedMs) {
        synchronized (output) {
            output.printf("Crawled %d URLs in %d ms%n", seen.size(), elapsedMs);
        }
    }
}
