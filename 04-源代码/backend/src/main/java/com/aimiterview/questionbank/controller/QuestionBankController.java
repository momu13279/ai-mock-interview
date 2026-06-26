package com.aimiterview.questionbank.controller;

import com.aimiterview.common.Result;
import com.aimiterview.questionbank.entity.QuestionBank;
import com.aimiterview.questionbank.service.QuestionBankService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/question-bank")
@RequiredArgsConstructor
public class QuestionBankController {

    private final QuestionBankService questionBankService;

    @GetMapping("/list")
    public Result<List<QuestionBank>> getBanks(
            HttpServletRequest request,
            @RequestParam Long positionId) {
        Long userId = (Long) request.getAttribute("userId");
        List<QuestionBank> banks = questionBankService.getBanksByPosition(positionId, userId);
        return Result.success(banks);
    }

    @GetMapping("/{bankId}")
    public Result<Map<String, Object>> getBankDetail(@PathVariable Long bankId) {
        Map<String, Object> detail = questionBankService.getBankDetail(bankId);
        if (detail == null) {
            return Result.error(404, "题库不存在");
        }
        return Result.success(detail);
    }

    @PostMapping("/create")
    public Result<QuestionBank> createBank(
            HttpServletRequest request,
            @RequestBody Map<String, Object> dto) {
        Long userId = (Long) request.getAttribute("userId");
        Long positionId = Long.valueOf(dto.get("positionId").toString());
        String name = (String) dto.get("name");
        String description = (String) dto.get("description");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> questions = (List<Map<String, Object>>) dto.get("questions");

        QuestionBank bank = questionBankService.createBank(userId, positionId, name, description, questions);
        return Result.success(bank);
    }

    @DeleteMapping("/{bankId}")
    public Result<Void> deleteBank(
            HttpServletRequest request,
            @PathVariable Long bankId) {
        Long userId = (Long) request.getAttribute("userId");
        questionBankService.deleteBank(bankId, userId);
        return Result.success();
    }
}
