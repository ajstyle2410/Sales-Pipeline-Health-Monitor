package com.sales.pipeline.service;

import com.sales.pipeline.domain.PipelineSummary;
import com.sales.pipeline.domain.RiskLevel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PipelineAnalyticsServiceTest {

    private final PipelineAnalyticsService service = new PipelineAnalyticsService();

    @Test
    void shouldClassifyHighRiskDeals() {
        var alerts = service.getHighRiskDeals();
        assertFalse(alerts.isEmpty());
        assertTrue(alerts.stream().allMatch(d -> d.riskLevel() != RiskLevel.HEALTHY));
    }

    @Test
    void shouldProduceSummaryMetrics() {
        PipelineSummary summary = service.getPipelineSummary();

        assertEquals(5, summary.totalDeals());
        assertEquals(460000, summary.totalPipelineValue());
        assertTrue(summary.pipelineStagnationRatio() > 0);
        assertTrue(summary.revenueAtRisk() > 0);
        assertTrue(summary.forecastAccuracy() >= 0);
    }
}
