package com.aimiterview.position.service;

import com.aimiterview.position.entity.Position;
import com.aimiterview.position.mapper.PositionMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PositionService {

    private final PositionMapper positionMapper;

    public List<Position> list() {
        LambdaQueryWrapper<Position> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Position::getStatus, 1);
        wrapper.orderByAsc(Position::getSortOrder);
        return positionMapper.selectList(wrapper);
    }

    public Position getById(Long id) {
        return positionMapper.selectById(id);
    }
}
