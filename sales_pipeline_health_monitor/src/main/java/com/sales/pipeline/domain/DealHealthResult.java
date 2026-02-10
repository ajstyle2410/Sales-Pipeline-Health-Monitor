package com.sales.pipeline.domain;

public record DealHealthResult(
    String dealId,
    String dealName,
    String owner,
    DealStage stage,
    int amount,
    int healthScore,
    RiskLevel riskLevel,
    int daysInCurrentStage,
    int daysSinceLastActivity,
    int engagementsLast14Days
) {
}
