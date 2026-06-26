package com.aimiterview.evaluate.service;

import com.aimiterview.evaluate.entity.Report;
import com.aimiterview.evaluate.mapper.ReportMapper;
import com.aimiterview.interview.entity.InterviewMessage;
import com.aimiterview.service.AiService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportMapper reportMapper;
    private final AiService aiService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional
    public Report generateReport(Long interviewId, List<InterviewMessage> messages) {
        // 构建面试记录文本
        StringBuilder sb = new StringBuilder();
        sb.append("以下是本次面试的完整记录：\n\n");

        String currentQuestion = "";
        List<Map<String, Object>> questionDetails = new ArrayList<>();

        for (InterviewMessage msg : messages) {
            if (msg.getMessageType() == 1) { // 面试题
                currentQuestion = msg.getContent();
                sb.append("【面试题】").append(currentQuestion).append("\n");
            } else if (msg.getRole() == 1) { // 用户回答
                sb.append("【候选人回答】").append(msg.getContent()).append("\n\n");
            } else if (msg.getRole() == 2 && msg.getMessageType() == 3) { // AI追问
                sb.append("【面试官追问】").append(msg.getContent()).append("\n");
            }
        }

        // 调用AI生成完整报告
        String aiResponse = aiService.generateFullReport(sb.toString());

        // 解析AI返回的JSON
        int totalScore = 70, techScore = 70, logicScore = 70, confidenceScore = 70, expressionScore = 70;
        String summary = "面试完成。";
        List<String> strengths = new ArrayList<>(List.of("表现良好"));
        List<String> weaknesses = new ArrayList<>(List.of("部分知识点需加强"));
        List<String> suggestions = new ArrayList<>(List.of("继续学习"));

        if (aiResponse != null && !aiResponse.isEmpty()) {
            try {
                // 提取JSON部分（AI可能在JSON前后加了markdown代码块标记）
                String jsonStr = aiResponse.trim();
                if (jsonStr.startsWith("```")) {
                    jsonStr = jsonStr.replaceAll("^```(?:json)?\\s*", "").replaceAll("\\s*```$", "");
                }

                JsonNode root = objectMapper.readTree(jsonStr);

                totalScore = root.path("totalScore").asInt(70);
                techScore = root.path("techScore").asInt(70);
                logicScore = root.path("logicScore").asInt(70);
                confidenceScore = root.path("confidenceScore").asInt(70);
                expressionScore = root.path("expressionScore").asInt(70);
                summary = root.path("summary").asText("面试完成。");

                JsonNode sNode = root.path("strengths");
                if (sNode.isArray()) {
                    strengths = new ArrayList<>();
                    for (JsonNode n : sNode) strengths.add(n.asText());
                }

                JsonNode wNode = root.path("weaknesses");
                if (wNode.isArray()) {
                    weaknesses = new ArrayList<>();
                    for (JsonNode n : wNode) weaknesses.add(n.asText());
                }

                JsonNode sgNode = root.path("suggestions");
                if (sgNode.isArray()) {
                    suggestions = new ArrayList<>();
                    for (JsonNode n : sgNode) suggestions.add(n.asText());
                }

                JsonNode qdNode = root.path("questionDetails");
                if (qdNode.isArray()) {
                    for (JsonNode qd : qdNode) {
                        Map<String, Object> detail = new HashMap<>();
                        detail.put("content", qd.path("question").asText(""));
                        detail.put("answer", qd.path("answer").asText(""));
                        detail.put("techScore", qd.path("score").asInt(70));
                        detail.put("comment", qd.path("comment").asText(""));
                        questionDetails.add(detail);
                    }
                }

                log.info("AI report parsed successfully, totalScore={}", totalScore);
            } catch (Exception e) {
                log.error("Failed to parse AI report JSON, using fallback. Response: {}", aiResponse, e);
                // 解析失败时使用AI的原始文本作为summary
                summary = aiResponse.length() > 500 ? aiResponse.substring(0, 500) : aiResponse;
            }
        } else {
            log.warn("AI report generation returned null, using fallback scores");
        }

        // 确保分数在合理范围
        totalScore = clamp(totalScore);
        techScore = clamp(techScore);
        logicScore = clamp(logicScore);
        confidenceScore = clamp(confidenceScore);
        expressionScore = clamp(expressionScore);

        Report report = new Report();
        report.setInterviewId(interviewId);
        report.setTotalScore(totalScore);
        report.setTechScore(techScore);
        report.setLogicScore(logicScore);
        report.setConfidenceScore(confidenceScore);
        report.setSummary(summary);
        report.setStrengths(toJson(strengths));
        report.setWeaknesses(toJson(weaknesses));
        report.setSuggestions(toJson(suggestions));
        report.setRadarData(String.format(
                "{\"labels\":[\"技术正确性\",\"表达逻辑性\",\"回答自信度\",\"语言表达力\"],\"data\":[%d,%d,%d,%d]}",
                techScore, logicScore, confidenceScore, expressionScore));
        report.setStatus(1);

        reportMapper.insert(report);

        // 缓存questionDetails到report的extra字段（用radarData字段暂存，后续可扩展）
        report.setQuestionDetailsJson(objectMapper.valueToTree(questionDetails).toString());

        return report;
    }

    private int clamp(int score) {
        return Math.max(0, Math.min(100, score));
    }

    private String toJson(List<String> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(list.get(i).replace("\"", "'")).append("\"");
        }
        sb.append("]");
        return sb.toString();
    }

    public Map<String, Object> getReport(Long reportId) {
        Report report = reportMapper.selectById(reportId);
        if (report == null) {
            return getMockReport();
        }

        Map<String, Object> result = new HashMap<>();
        result.put("reportId", report.getId());
        result.put("interviewId", report.getInterviewId());
        result.put("positionName", "Java后端开发工程师");
        result.put("difficulty", "中级");
        result.put("totalScore", report.getTotalScore());
        result.put("techScore", report.getTechScore());
        result.put("logicScore", report.getLogicScore());
        result.put("confidenceScore", report.getConfidenceScore());
        result.put("summary", report.getSummary());
        result.put("strengths", parseJsonArray(report.getStrengths()));
        result.put("weaknesses", parseJsonArray(report.getWeaknesses()));
        result.put("suggestions", parseJsonArray(report.getSuggestions()));

        // 解析radarData
        try {
            JsonNode radar = objectMapper.readTree(report.getRadarData());
            result.put("radarData", Map.of(
                    "labels", parseStringList(radar.path("labels")),
                    "data", parseIntList(radar.path("data"))
            ));
        } catch (Exception e) {
            result.put("radarData", Map.of(
                    "labels", List.of("技术正确性", "表达逻辑性", "回答自信度", "语言表达力"),
                    "data", List.of(report.getTechScore(), report.getLogicScore(), report.getConfidenceScore(), 70)
            ));
        }

        // 解析questionDetails
        result.put("questionDetails", getQuestionDetails(report));

        return result;
    }

    private List<Map<String, Object>> getQuestionDetails(Report report) {
        List<Map<String, Object>> details = new ArrayList<>();
        try {
            if (report.getQuestionDetailsJson() != null && !report.getQuestionDetailsJson().isEmpty()) {
                JsonNode arr = objectMapper.readTree(report.getQuestionDetailsJson());
                if (arr.isArray()) {
                    for (JsonNode node : arr) {
                        Map<String, Object> q = new HashMap<>();
                        q.put("content", node.path("content").asText(""));
                        q.put("answer", node.path("answer").asText(""));
                        q.put("techScore", node.path("techScore").asInt(70));
                        q.put("comment", node.path("comment").asText(""));
                        details.add(q);
                    }
                }
            }
        } catch (Exception e) {
            log.error("Failed to parse questionDetails", e);
        }
        return details;
    }

    public Map<String, Object> getReportByInterviewId(Long interviewId) {
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Report::getInterviewId, interviewId);
        Report report = reportMapper.selectOne(wrapper);
        if (report == null) {
            return null;
        }
        return getReport(report.getId());
    }

    private List<String> parseJsonArray(String json) {
        if (json == null || json.isEmpty()) return new ArrayList<>();
        try {
            JsonNode arr = objectMapper.readTree(json);
            List<String> result = new ArrayList<>();
            if (arr.isArray()) {
                for (JsonNode n : arr) result.add(n.asText());
            }
            return result;
        } catch (Exception e) {
            return List.of(json.replace("[", "").replace("]", "").replace("\"", "").split(","));
        }
    }

    private List<String> parseStringList(JsonNode node) {
        List<String> result = new ArrayList<>();
        if (node.isArray()) {
            for (JsonNode n : node) result.add(n.asText());
        }
        return result;
    }

    private List<Integer> parseIntList(JsonNode node) {
        List<Integer> result = new ArrayList<>();
        if (node.isArray()) {
            for (JsonNode n : node) result.add(n.asInt());
        }
        return result;
    }

    private Map<String, Object> getMockReport() {
        Map<String, Object> result = new HashMap<>();
        result.put("reportId", 5001);
        result.put("interviewId", 1001);
        result.put("positionName", "Java后端开发工程师");
        result.put("difficulty", "中级");
        result.put("totalScore", 78);
        result.put("techScore", 80);
        result.put("logicScore", 75);
        result.put("confidenceScore", 76);
        result.put("summary", "本次面试表现良好，技术基础扎实，对Java核心知识掌握较好。建议在并发编程和JVM调优方面加强学习。");
        result.put("strengths", List.of(
                "对Java集合框架有深入理解",
                "能够清晰阐述技术原理",
                "回答结构较为完整"
        ));
        result.put("weaknesses", List.of(
                "并发编程知识掌握不够深入",
                "JVM调优经验不足"
        ));
        result.put("suggestions", List.of(
                "深入学习Java并发包（java.util.concurrent）",
                "了解JVM内存模型和垃圾回收机制",
                "多练习线程池和锁的使用场景"
        ));
        result.put("radarData", Map.of(
                "labels", List.of("技术正确性", "表达逻辑性", "回答自信度", "语言表达力"),
                "data", List.of(80, 75, 76, 72)
        ));
        result.put("questionDetails", getMockQuestionDetails());
        return result;
    }

    private List<Map<String, Object>> getMockQuestionDetails() {
        List<Map<String, Object>> details = new ArrayList<>();
        Map<String, Object> q1 = new HashMap<>();
        q1.put("content", "请介绍一下Java中的HashMap原理？");
        q1.put("answer", "基于哈希表实现...");
        q1.put("techScore", 85);
        q1.put("comment", "回答准确，涵盖了哈希冲突、扩容机制等关键点。");
        details.add(q1);
        return details;
    }
}
