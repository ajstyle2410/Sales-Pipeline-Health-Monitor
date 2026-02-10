package com.sales.pipeline.domain;

import java.time.LocalDate;

public record Deal(
    String id,
    String name,
    String owner,
    DealStage stage,
    int amount,
    int daysInCurrentStage,
    int daysSinceLastActivity,
    int engagementsLast14Days,
    LocalDate expectedCloseDate,
    boolean closedWon
) {
}
