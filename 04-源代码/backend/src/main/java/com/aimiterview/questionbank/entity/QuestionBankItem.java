package com.aimiterview.questionbank.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("question_bank_item")
public class QuestionBankItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long bankId;
    private String content;
    private Integer difficulty;
    private Integer sortOrder;
    private LocalDateTime createdAt;
}
