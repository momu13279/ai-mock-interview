package com.aimiterview.interview.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateInterviewDTO {
    @NotNull(message = "请选择岗位")
    private Long positionId;
    @NotNull(message = "请选择难度")
    private Integer difficulty;
    @NotNull(message = "请选择模式")
    private Integer mode;
    private Integer questionCount = 5;
    private Long bankId; // 题库ID，为空时使用默认题库
}
