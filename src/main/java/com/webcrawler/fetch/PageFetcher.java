package com.webcrawler.fetch;

import java.util.Optional;

public interface PageFetcher {
    Optional<String> fetch(String url);
}
