# Web Crawler

A simple CLI web crawler that visits every page on a given subdomain, printing each URL visited and the links found on that page.

## Build & Run

Requires Java 17+ and Maven.

```bash
mvn clean package
java -jar target/web-crawler-1.0-SNAPSHOT.jar [url] [concurrency]
```

| Argument | Description | Default                      |
|---|---|------------------------------|
| `url` | The starting URL to crawl. Only pages on the same host are followed. | `https://crawlme.monzo.com/` |
| `concurrency` | Number of concurrent worker threads. Must be a positive integer. | `50`                         |

Examples:

```bash
java -jar target/web-crawler-1.0-SNAPSHOT.jar
java -jar target/web-crawler-1.0-SNAPSHOT.jar https://example.com
java -jar target/web-crawler-1.0-SNAPSHOT.jar https://example.com 10
```

### Run tests

```bash
mvn test
```

## Approach

The crawler treats the domain as a directed cyclic graph - pages are nodes, links are directed edges. Starting from a seed URL, it performs a BFS-inspired traversal using a FIFO queue and a seen set to avoid cycles. Each page is fetched, and all links found on it are printed. Only same-host links that haven't been seen before are added to the queue for crawling. The queue and seen set together guarantee every reachable page is visited exactly once.

## Design Decisions

### Concurrency

The crawler is I/O-bound - HTTP latency is the bottleneck, so concurrent fetching is the primary optimisation. 

Concurrency is achieved using a configurable fixed-size worker pool with blocking HTTP requests. This allows multiple requests to be in flight at once while keeping execution simple and work ownership clear. 

A fully asynchronous approach would achieve the same level of concurrency with fewer threads. However, it introduces a more complex, callback-driven design. For this task, the worker pool provides a simpler solution while remaining effective.

- **Main thread** - seeds the queue, starts the worker pool, then waits for the crawl to complete.
- **Worker pool** - a fixed pool of N threads. Each worker pulls a URL from the queue, fetches it, processes links, and enqueues children. The pool size directly controls the maximum number of concurrent requests.

Shared mutable state (`seen`, `queue`, `unprocessed`) uses thread-safe types (`ConcurrentHashMap`, `LinkedBlockingQueue`, `AtomicInteger`). Output is protected by `synchronized` blocks to prevent interleaved lines.

### Termination

The crawler tracks all outstanding work (queued and in-flight) using an atomic counter.

Each worker thread increments the counter for each URL it enqueues, and decrements the counter only when a URL has been fully processed. This ordering guarantees that the counter can only reach zero when all URLs have been both enqueued and processed.

Termination is triggered by the atomic decrement that results in zero, tying the completion decision directly to the state change. The worker thread that performs this final decrement signals completion via a latch, which the main thread waits on, avoiding the need to poll shared state in a loop.

## Scaling

Considerations for scaling to very large sites:

- **Async I/O** - each worker thread blocks for the duration of an HTTP request, so thread count scales 1:1 with concurrency. Switching to async I/O (e.g. `HttpClient.sendAsync()`) would decouple concurrency from thread count, allowing more in-flight requests without proportionally more threads.
- **Off-heap seen set** - every discovered URL is stored in a `ConcurrentHashMap` in heap memory. For very large sites (millions of URLs), this could exhaust the heap.

## Limitations

- **Redirects** - if two URLs redirect to the same page, both are processed. Each URL is visited once (correct per requirements), but the same content may be processed twice.
- **Retries** - all `IOException`s are retried, with no distinction between transient and permanent (e.g. unknown host) failures.
- **No rate limiting** - the crawler sends requests as fast as possible with no delay between them, and does not detect or back off from 429 (Too Many Requests) responses. It may overwhelm smaller servers or get blocked by sites with rate limiting.
- **URL normalisation** - percent-encoding variants and query parameter ordering differences are not normalised, so equivalent URLs could be crawled twice.
- **JavaScript-rendered pages** - Jsoup parses raw HTML only. Pages that render content via JavaScript (e.g. React) would appear empty.
