package com.aimiterview.position.controller;

import com.aimiterview.common.Result;
import com.aimiterview.position.entity.Position;
import com.aimiterview.position.service.PositionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/position")
@RequiredArgsConstructor
public class PositionController {

    private final PositionService positionService;

    @GetMapping("/list")
    public Result<List<Position>> list() {
        return Result.success(positionService.list());
    }

    @GetMapping("/{id}")
    public Result<Position> getById(@PathVariable Long id) {
        return Result.success(positionService.getById(id));
    }
}
