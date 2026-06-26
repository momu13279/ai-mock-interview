package com.aimiterview.evaluate.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("report")
public class Report {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long interviewId;
    private Integer totalScore;
    private Integer techScore;
    private Integer logicScore;
    private Integer confidenceScore;
    private String summary;
    private String strengths;
    private String weaknesses;
    private String suggestions;
    private String radarData;
    private Integer status;
    @TableField(exist = false)
    private String questionDetailsJson;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
