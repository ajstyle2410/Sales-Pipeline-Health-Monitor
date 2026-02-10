package com.sales.pipeline.service;

import com.sales.pipeline.domain.Deal;
import com.sales.pipeline.domain.DealHealthResult;
import com.sales.pipeline.domain.DealStage;
import com.sales.pipeline.domain.PipelineSummary;
import com.sales.pipeline.domain.RiskLevel;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PipelineAnalyticsService {

    private final List<Deal> deals = List.of(
        new Deal("D-1001", "Acme Expansion", "Neha", DealStage.NEGOTIATION, 125000, 26, 8, 3, LocalDate.now().plusDays(21), false),
        new Deal("D-1002", "BlueJet Renewal", "Rahul", DealStage.PROPOSAL, 85000, 34, 15, 1, LocalDate.now().plusDays(35), false),
        new Deal("D-1003", "Northwind Pilot", "Ava", DealStage.QUALIFICATION, 45000, 12, 4, 6, LocalDate.now().plusDays(48), false),
        new Deal("D-1004", "Zenith New Region", "Carlos", DealStage.COMMIT, 175000, 9, 2, 7, LocalDate.now().plusDays(14), false),
        new Deal("D-1005", "Delta Consolidation", "Mina", DealStage.PROSPECTING, 30000, 41, 20, 0, LocalDate.now().plusDays(60), false),
        new Deal("D-1006", "OrbitX Upsell", "Priya", DealStage.CLOSED_WON, 95000, 0, 1, 5, LocalDate.now().minusDays(2), true)
    );

    public List<DealHealthResult> getDealHealthResults() {
        return deals.stream()
            .filter(deal -> deal.stage() != DealStage.CLOSED_LOST)
            .map(this::toHealthResult)
            .sorted(Comparator.comparingInt(DealHealthResult::healthScore))
            .toList();
    }

    public PipelineSummary getPipelineSummary() {
        List<DealHealthResult> activeDeals = getDealHealthResults().stream()
            .filter(result -> result.stage() != DealStage.CLOSED_WON)
            .toList();

        int totalDeals = activeDeals.size();
        int totalValue = activeDeals.stream().mapToInt(DealHealthResult::amount).sum();

        long stagnantDeals = activeDeals.stream()
            .filter(result -> result.daysInCurrentStage() > 30 || result.daysSinceLastActivity() > 10)
            .count();

        int revenueAtRisk = activeDeals.stream()
            .filter(result -> result.riskLevel() != RiskLevel.HEALTHY)
            .mapToInt(DealHealthResult::amount)
            .sum();

        long predictedWon = activeDeals.stream()
            .filter(result -> result.healthScore() >= 65)
            .count();

        long actualWon = deals.stream().filter(Deal::closedWon).count();

        double forecastAccuracy = predictedWon == 0
            ? 0
            : Math.min(100, (actualWon * 100.0) / predictedWon);

        return new PipelineSummary(
            totalDeals,
            totalValue,
            round((stagnantDeals * 100.0) / Math.max(totalDeals, 1)),
            revenueAtRisk,
            round(forecastAccuracy),
            activeDeals.stream().collect(Collectors.groupingBy(DealHealthResult::stage, Collectors.counting())),
            activeDeals.stream().collect(Collectors.groupingBy(DealHealthResult::riskLevel, Collectors.counting()))
        );
    }

    public List<DealHealthResult> getHighRiskDeals() {
        return getDealHealthResults().stream()
            .filter(result -> result.riskLevel() != RiskLevel.HEALTHY)
            .toList();
    }

    private DealHealthResult toHealthResult(Deal deal) {
        int score = calculateHealthScore(deal);
        return new DealHealthResult(
            deal.id(),
            deal.name(),
            deal.owner(),
            deal.stage(),
            deal.amount(),
            score,
            classifyRisk(score),
            deal.daysInCurrentStage(),
            deal.daysSinceLastActivity(),
            deal.engagementsLast14Days()
        );
    }

    int calculateHealthScore(Deal deal) {
        int score = 100;
        score += stageScoreAdjustment(deal.stage());
        score -= Math.min(45, deal.daysInCurrentStage());
        score -= deal.daysSinceLastActivity() * 2;
        score += Math.min(15, deal.engagementsLast14Days() * 3);
        score -= closeDatePenalty(deal.expectedCloseDate());
        score -= amountRiskAdjustment(deal.amount());

        return Math.max(0, Math.min(100, score));
    }

    private int stageScoreAdjustment(DealStage stage) {
        return switch (stage) {
            case PROSPECTING -> -15;
            case QUALIFICATION -> -8;
            case PROPOSAL -> 0;
            case NEGOTIATION -> 8;
            case COMMIT -> 15;
            case CLOSED_WON -> 20;
            case CLOSED_LOST -> -30;
        };
    }

    private int closeDatePenalty(LocalDate expectedCloseDate) {
        long daysToClose = ChronoUnit.DAYS.between(LocalDate.now(), expectedCloseDate);
        if (daysToClose < 0) {
            return 12;
        }
        if (daysToClose <= 10) {
            return 8;
        }
        return 0;
    }

    private int amountRiskAdjustment(int amount) {
        if (amount > 150_000) {
            return 12;
        }
        if (amount > 90_000) {
            return 6;
        }
        return 0;
    }

    private RiskLevel classifyRisk(int healthScore) {
        if (healthScore >= 80) {
            return RiskLevel.HEALTHY;
        }
        if (healthScore >= 50) {
            return RiskLevel.AT_RISK;
        }
        return RiskLevel.CRITICAL;
    }

    private double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
