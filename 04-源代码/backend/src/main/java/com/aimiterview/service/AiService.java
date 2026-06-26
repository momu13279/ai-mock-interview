package com.aimiterview.service;

import com.aimiterview.config.AiConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class AiService {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AiService.class);

    private final AiConfig aiConfig;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RestTemplate restTemplate;

    public AiService(AiConfig aiConfig) {
        this.aiConfig = aiConfig;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(30_000);
        factory.setReadTimeout(45_000);
        this.restTemplate = new RestTemplate(factory);
    }

    public String generateFollowUp(String question, String userAnswer, int roundNum) {
        String systemPrompt = "你是一位资深的技术面试官。你的任务是根据候选人的回答提出有针对性的追问。" +
                "追问应该：" +
                "1. 基于候选人的回答内容，指出回答中的不足或遗漏" +
                "2. 引导候选人深入思考，展示更深入的知识" +
                "3. 每次只提一个简短的问题（不超过50字）" +
                "4. 语气专业但友善";

        // 截断超长回答，减少AI处理时间
        String truncatedAnswer = truncate(userAnswer, 500);

        String userPrompt = String.format(
                "面试题目：%s\n\n候选人第%d轮回答：%s\n\n请根据候选人的回答提出一个简短的追问（不超过50字）：",
                question, roundNum, truncatedAnswer
        );

        return callAiApi(systemPrompt, userPrompt);
    }

    public String generateEvaluation(String question, String userAnswer) {
        String systemPrompt = "你是一位资深的技术面试官。请对候选人的回答进行简要评价。" +
                "评价应该包括：回答的优点、不足之处、改进建议。控制在100字以内。";

        String userPrompt = String.format(
                "面试题目：%s\n\n候选人回答：%s\n\n请给出简要评价：",
                question, userAnswer
        );

        return callAiApi(systemPrompt, userPrompt);
    }

    public String generateFullReport(String interviewContent) {
        String systemPrompt = "你是一位资深的技术面试官，请根据面试记录生成完整的评估报告。" +
                "你必须严格按照以下JSON格式输出，不要输出任何其他内容：\n" +
                "{\n" +
                "  \"totalScore\": 75,\n" +
                "  \"techScore\": 80,\n" +
                "  \"logicScore\": 72,\n" +
                "  \"confidenceScore\": 70,\n" +
                "  \"expressionScore\": 68,\n" +
                "  \"summary\": \"总体评价，100-200字\",\n" +
                "  \"strengths\": [\"优势1\",\"优势2\",\"优势3\"],\n" +
                "  \"weaknesses\": [\"不足1\",\"不足2\",\"不足3\"],\n" +
                "  \"suggestions\": [\"建议1\",\"建议2\",\"建议3\"],\n" +
                "  \"questionDetails\": [\n" +
                "    {\"question\": \"题目1\", \"answer\": \"回答摘要\", \"score\": 80, \"comment\": \"点评\"},\n" +
                "    {\"question\": \"题目2\", \"answer\": \"回答摘要\", \"score\": 70, \"comment\": \"点评\"}\n" +
                "  ]\n" +
                "}\n\n" +
                "评分规则：\n" +
                "- totalScore: 综合得分(0-100)，是各维度的加权平均\n" +
                "- techScore: 技术正确性(0-100)\n" +
                "- logicScore: 表达逻辑性(0-100)\n" +
                "- confidenceScore: 回答自信度(0-100)\n" +
                "- expressionScore: 语言表达力(0-100)\n" +
                "- summary: 总体评价\n" +
                "- strengths: 至少列出3个优势\n" +
                "- weaknesses: 至少列出2个不足\n" +
                "- suggestions: 至少列出3个具体可执行的改进建议\n" +
                "- questionDetails: 每道题的详细点评，score为该题得分(0-100)";

        // 截断超长面试记录，减少AI处理时间
        String truncatedContent = truncate(interviewContent, 1500);

        return callAiApi(systemPrompt, truncatedContent, 2000);
    }

    private String callAiApi(String systemPrompt, String userPrompt) {
        return callAiApi(systemPrompt, userPrompt, 200);
    }

    private String callAiApi(String systemPrompt, String userPrompt, int maxTokens) {
        try {
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", aiConfig.getModel());

            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(createMessage("system", systemPrompt));
            messages.add(createMessage("user", userPrompt));
            requestBody.put("messages", messages);
            requestBody.put("temperature", 0.7);
            requestBody.put("max_tokens", maxTokens);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + aiConfig.getApiKey());

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            log.info("Calling AI API with model: {}", aiConfig.getModel());
            ResponseEntity<String> response = restTemplate.exchange(
                    aiConfig.getApiUrl(),
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            return extractContent(response.getBody());
        } catch (Exception e) {
            log.error("AI API call failed", e);
            return null;
        }
    }

    /**
     * 截断字符串到指定长度，保留前N个字符
     */
    private String truncate(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength) + "...（内容已截断）";
    }

    private Map<String, String> createMessage(String role, String content) {
        Map<String, String> message = new HashMap<>();
        message.put("role", role);
        message.put("content", content);
        return message;
    }

    private String extractContent(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode choices = root.path("choices");
            if (choices.isArray() && choices.size() > 0) {
                JsonNode message = choices.get(0).path("message");
                return message.path("content").asText().trim();
            }
        } catch (Exception e) {
            log.error("Failed to parse AI response", e);
        }
        return null;
    }
}
