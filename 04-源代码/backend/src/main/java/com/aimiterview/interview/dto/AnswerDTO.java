package com.aimiterview.interview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AnswerDTO {
    @NotNull(message = "题目ID不能为空")
    private Long questionId;
    @NotBlank(message = "回答内容不能为空")
    private String content;
    private Integer roundNum = 1;
}
