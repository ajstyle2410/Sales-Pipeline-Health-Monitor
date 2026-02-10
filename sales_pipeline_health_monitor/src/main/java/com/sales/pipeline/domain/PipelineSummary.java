package com.sales.pipeline.domain;

import java.util.Map;

public record PipelineSummary(
    int totalDeals,
    int totalPipelineValue,
    double pipelineStagnationRatio,
    int revenueAtRisk,
    double forecastAccuracy,
    Map<DealStage, Long> dealsByStage,
    Map<RiskLevel, Long> dealsByRisk
) {
}
