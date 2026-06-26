package com.aimiterview.interview.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("interview_message")
public class InterviewMessage {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long interviewId;
    private Integer role;
    private String content;
    private Integer messageType;
    private String audioUrl;
    private Integer audioDuration;
    private Long questionId;
    private Integer roundNum;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
