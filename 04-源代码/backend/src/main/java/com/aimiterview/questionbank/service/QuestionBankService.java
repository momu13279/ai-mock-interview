package com.aimiterview.questionbank.service;

import com.aimiterview.questionbank.entity.QuestionBank;
import com.aimiterview.questionbank.entity.QuestionBankItem;
import com.aimiterview.questionbank.mapper.QuestionBankMapper;
import com.aimiterview.questionbank.mapper.QuestionBankItemMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class QuestionBankService {

    private final QuestionBankMapper bankMapper;
    private final QuestionBankItemMapper itemMapper;

    /**
     * 获取岗位下的所有题库（包括默认题库和用户自定义题库）
     */
    public List<QuestionBank> getBanksByPosition(Long positionId, Long userId) {
        LambdaQueryWrapper<QuestionBank> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QuestionBank::getPositionId, positionId);
        wrapper.and(w -> w.eq(QuestionBank::getIsDefault, 1).or().eq(QuestionBank::getUserId, userId));
        wrapper.eq(QuestionBank::getStatus, 1);
        wrapper.orderByDesc(QuestionBank::getIsDefault);
        wrapper.orderByDesc(QuestionBank::getCreatedAt);
        return bankMapper.selectList(wrapper);
    }

    /**
     * 创建自定义题库
     */
    @Transactional
    public QuestionBank createBank(Long userId, Long positionId, String name, String description, List<Map<String, Object>> questions) {
        QuestionBank bank = new QuestionBank();
        bank.setUserId(userId);
        bank.setPositionId(positionId);
        bank.setName(name);
        bank.setDescription(description);
        bank.setIsDefault(0);
        bank.setStatus(1);
        bankMapper.insert(bank);

        // 插入题目
        if (questions != null && !questions.isEmpty()) {
            for (int i = 0; i < questions.size(); i++) {
                Map<String, Object> q = questions.get(i);
                QuestionBankItem item = new QuestionBankItem();
                item.setBankId(bank.getId());
                item.setContent((String) q.get("content"));
                item.setDifficulty((Integer) q.getOrDefault("difficulty", 2));
                item.setSortOrder(i);
                itemMapper.insert(item);
            }
        }

        return bank;
    }

    /**
     * 获取题库详情（包含题目）
     */
    public Map<String, Object> getBankDetail(Long bankId) {
        QuestionBank bank = bankMapper.selectById(bankId);
        if (bank == null) return null;

        LambdaQueryWrapper<QuestionBankItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QuestionBankItem::getBankId, bankId);
        wrapper.orderByAsc(QuestionBankItem::getSortOrder);
        List<QuestionBankItem> items = itemMapper.selectList(wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("id", bank.getId());
        result.put("name", bank.getName());
        result.put("description", bank.getDescription());
        result.put("isDefault", bank.getIsDefault());
        result.put("positionId", bank.getPositionId());
        result.put("questions", items);
        return result;
    }

    /**
     * 删除题库
     */
    @Transactional
    public void deleteBank(Long bankId, Long userId) {
        QuestionBank bank = bankMapper.selectById(bankId);
        if (bank != null && !bank.getIsDefault().equals(1) && bank.getUserId().equals(userId)) {
            // 删除题目
            LambdaQueryWrapper<QuestionBankItem> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(QuestionBankItem::getBankId, bankId);
            itemMapper.delete(wrapper);
            // 删除题库
            bankMapper.deleteById(bankId);
        }
    }

    /**
     * 获取题库的题目列表
     */
    public List<QuestionBankItem> getBankItems(Long bankId) {
        LambdaQueryWrapper<QuestionBankItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QuestionBankItem::getBankId, bankId);
        wrapper.orderByAsc(QuestionBankItem::getSortOrder);
        return itemMapper.selectList(wrapper);
    }
}
