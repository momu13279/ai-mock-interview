package com.aimiterview.improve.controller;

import com.aimiterview.common.Result;
import com.aimiterview.evaluate.entity.Report;
import com.aimiterview.evaluate.mapper.ReportMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RestController
@RequestMapping("/api/improve")
@RequiredArgsConstructor
public class ImproveController {

    private final ReportMapper reportMapper;

    @GetMapping("/history")
    public Result<Map<String, Object>> getHistory(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long userId = (Long) request.getAttribute("userId");

        // 获取用户的所有报告
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Report::getCreatedAt);
        List<Report> reports = reportMapper.selectList(wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("total", reports.size());
        result.put("page", page);
        result.put("size", size);

        List<Map<String, Object>> list = new ArrayList<>();
        for (Report report : reports) {
            Map<String, Object> item = new HashMap<>();
            item.put("interviewId", report.getInterviewId());
            item.put("reportId", report.getId());
            item.put("positionName", "Java后端开发工程师");
            item.put("difficulty", 2);
            item.put("mode", 1);
            item.put("totalScore", report.getTotalScore());
            item.put("status", "已完成");
            item.put("createdAt", report.getCreatedAt());
            list.add(item);
        }

        // 如果没有真实数据，返回mock数据
        if (list.isEmpty()) {
            Map<String, Object> item1 = new HashMap<>();
            item1.put("interviewId", 1001);
            item1.put("reportId", 5001);
            item1.put("positionName", "Java后端开发工程师");
            item1.put("difficulty", 2);
            item1.put("mode", 1);
            item1.put("totalScore", 78);
            item1.put("status", "已完成");
            item1.put("createdAt", "2026-06-22T14:00:00");
            list.add(item1);

            Map<String, Object> item2 = new HashMap<>();
            item2.put("interviewId", 1000);
            item2.put("reportId", 5000);
            item2.put("positionName", "Java后端开发工程师");
            item2.put("difficulty", 1);
            item2.put("mode", 1);
            item2.put("totalScore", 65);
            item2.put("status", "已完成");
            item2.put("createdAt", "2026-06-15T10:00:00");
            list.add(item2);

            result.put("total", 2);
        }

        result.put("list", list);
        return Result.success(result);
    }

    @GetMapping("/growth")
    public Result<Map<String, Object>> getGrowth(
            HttpServletRequest request,
            @RequestParam(defaultValue = "0") Integer dimension) {
        Long userId = (Long) request.getAttribute("userId");

        // 获取用户的所有报告，按时间排序
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Report::getCreatedAt);
        List<Report> reports = reportMapper.selectList(wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("dimension", dimension);

        String[] dimensionNames = {"综合得分", "技术能力", "逻辑思维", "表达自信"};
        result.put("dimensionName", dimensionNames[dimension]);

        List<Map<String, Object>> trend = new ArrayList<>();

        if (!reports.isEmpty()) {
            for (Report report : reports) {
                Map<String, Object> t = new HashMap<>();
                t.put("date", report.getCreatedAt().toLocalDate().toString());
                t.put("interviewId", report.getInterviewId());

                switch (dimension) {
                    case 1 -> t.put("score", report.getTechScore());
                    case 2 -> t.put("score", report.getLogicScore());
                    case 3 -> t.put("score", report.getConfidenceScore());
                    default -> t.put("score", report.getTotalScore());
                }
                trend.add(t);
            }
        } else {
            // Mock数据
            Map<String, Object> t1 = new HashMap<>();
            t1.put("date", "2026-06-15");
            t1.put("score", 65);
            t1.put("interviewId", 1000);
            trend.add(t1);

            Map<String, Object> t2 = new HashMap<>();
            t2.put("date", "2026-06-22");
            t2.put("score", 78);
            t2.put("interviewId", 1001);
            trend.add(t2);
        }

        // 计算提升幅度
        int improvement = 0;
        double averageScore = 0;
        if (trend.size() >= 2) {
            int firstScore = (int) trend.get(0).get("score");
            int lastScore = (int) trend.get(trend.size() - 1).get("score");
            improvement = lastScore - firstScore;
            averageScore = trend.stream().mapToInt(t -> (int) t.get("score")).average().orElse(0);
        } else if (trend.size() == 1) {
            averageScore = (int) trend.get(0).get("score");
        }

        result.put("trend", trend);
        result.put("improvement", improvement);
        result.put("averageScore", Math.round(averageScore * 10.0) / 10.0);
        return Result.success(result);
    }

    @GetMapping("/weakness")
    public Result<Map<String, Object>> getWeakness() {
        Map<String, Object> result = new HashMap<>();

        List<Map<String, Object>> weakPoints = new ArrayList<>();
        Map<String, Object> wp1 = new HashMap<>();
        wp1.put("tag", "并发编程");
        wp1.put("scoreRate", 45);
        wp1.put("questionCount", 5);
        wp1.put("correctCount", 2);
        wp1.put("priority", 1);
        wp1.put("description", "对线程安全、锁机制、线程池等知识点掌握不足");
        weakPoints.add(wp1);

        Map<String, Object> wp2 = new HashMap<>();
        wp2.put("tag", "JVM调优");
        wp2.put("scoreRate", 50);
        wp2.put("questionCount", 3);
        wp2.put("correctCount", 1);
        wp2.put("priority", 2);
        wp2.put("description", "对JVM内存模型和GC算法了解不够深入");
        weakPoints.add(wp2);

        List<Map<String, Object>> strongPoints = new ArrayList<>();
        Map<String, Object> sp1 = new HashMap<>();
        sp1.put("tag", "Java集合");
        sp1.put("scoreRate", 90);
        sp1.put("questionCount", 8);
        sp1.put("correctCount", 7);
        strongPoints.add(sp1);

        result.put("weakPoints", weakPoints);
        result.put("strongPoints", strongPoints);
        return Result.success(result);
    }

    @GetMapping("/resources")
    public Result<List<Map<String, Object>>> getResources(@RequestParam String tag) {
        List<Map<String, Object>> resources = new ArrayList<>();

        Map<String, Object> r1 = new HashMap<>();
        r1.put("id", 1);
        r1.put("title", "Java并发编程实战");
        r1.put("description", "深入讲解Java并发包的使用和原理");
        r1.put("type", 4);
        r1.put("typeName", "书籍");
        r1.put("url", "https://example.com/book/concurrent");
        r1.put("tags", List.of("并发编程", "线程安全"));
        r1.put("duration", "20小时");
        r1.put("difficulty", 2);
        resources.add(r1);

        Map<String, Object> r2 = new HashMap<>();
        r2.put("id", 2);
        r2.put("title", "Java线程池详解");
        r2.put("description", "视频教程，讲解线程池的核心参数和使用场景");
        r2.put("type", 2);
        r2.put("typeName", "视频");
        r2.put("url", "https://example.com/video/threadpool");
        r2.put("tags", List.of("并发编程", "线程池"));
        r2.put("duration", "2小时");
        r2.put("difficulty", 2);
        resources.add(r2);

        return Result.success(resources);
    }
}
