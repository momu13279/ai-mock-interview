package com.aimiterview.interview.controller;

import com.aimiterview.common.Result;
import com.aimiterview.interview.dto.AnswerDTO;
import com.aimiterview.interview.dto.CreateInterviewDTO;
import com.aimiterview.interview.entity.InterviewMessage;
import com.aimiterview.interview.service.InterviewService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/interview")
@RequiredArgsConstructor
public class InterviewController {

    private final InterviewService interviewService;

    @PostMapping("/create")
    public Result<Map<String, Object>> createInterview(
            @Valid @RequestBody CreateInterviewDTO dto,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(interviewService.createInterview(userId, dto));
    }

    @PostMapping("/{interviewId}/answer")
    public Result<Map<String, Object>> submitAnswer(
            @PathVariable Long interviewId,
            @Valid @RequestBody AnswerDTO dto) {
        return Result.success(interviewService.submitAnswer(interviewId, dto));
    }

    @GetMapping("/{interviewId}/messages")
    public Result<List<InterviewMessage>> getMessages(@PathVariable Long interviewId) {
        return Result.success(interviewService.getMessages(interviewId));
    }

    @GetMapping("/{interviewId}/status")
    public Result<Map<String, Object>> getInterviewStatus(@PathVariable Long interviewId) {
        Map<String, Object> status = interviewService.getInterviewStatus(interviewId);
        if (status == null) {
            return Result.error(404, "面试不存在");
        }
        return Result.success(status);
    }

    @PostMapping("/{interviewId}/finish")
    public Result<Void> finishInterview(@PathVariable Long interviewId) {
        interviewService.finishInterview(interviewId);
        return Result.success();
    }
}
