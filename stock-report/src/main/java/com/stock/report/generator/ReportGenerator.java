package com.stock.report.generator;

import reactor.core.publisher.Mono;

public interface ReportGenerator {
    Mono<Report> generate(ReportRequest request);

    ReportType supportsType();

    boolean isAvailable();
}
