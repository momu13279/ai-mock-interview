package com.aimiterview.evaluate.controller;

import com.aimiterview.common.Result;
import com.aimiterview.evaluate.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/report")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/{reportId}")
    public Result<Map<String, Object>> getReport(@PathVariable Long reportId) {
        return Result.success(reportService.getReport(reportId));
    }

    @GetMapping("/interview/{interviewId}")
    public Result<Map<String, Object>> getReportByInterviewId(@PathVariable Long interviewId) {
        Map<String, Object> report = reportService.getReportByInterviewId(interviewId);
        if (report == null) {
            return Result.error(404, "报告不存在");
        }
        return Result.success(report);
    }
}
