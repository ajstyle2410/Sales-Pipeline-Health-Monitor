package com.sales.pipeline.controller;

import com.sales.pipeline.domain.DealHealthResult;
import com.sales.pipeline.domain.PipelineSummary;
import com.sales.pipeline.service.PipelineAnalyticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class PipelineApiController {

    private final PipelineAnalyticsService pipelineAnalyticsService;

    public PipelineApiController(PipelineAnalyticsService pipelineAnalyticsService) {
        this.pipelineAnalyticsService = pipelineAnalyticsService;
    }

    @GetMapping("/summary")
    public PipelineSummary summary() {
        return pipelineAnalyticsService.getPipelineSummary();
    }

    @GetMapping("/deals")
    public List<DealHealthResult> deals() {
        return pipelineAnalyticsService.getDealHealthResults();
    }

    @GetMapping("/alerts")
    public List<DealHealthResult> alerts() {
        return pipelineAnalyticsService.getHighRiskDeals();
    }
}
