package com.aimiterview.interview.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("interview")
public class Interview {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long positionId;
    private Integer difficulty;
    private Integer mode;
    private Integer status;
    private Integer totalScore;
    private Integer questionCount;
    private Integer currentQuestionIdx;
    private String extra; // 存储抽题顺序等额外信息
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
