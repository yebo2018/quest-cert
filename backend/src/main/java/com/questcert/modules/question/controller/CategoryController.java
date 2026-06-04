package com.questcert.modules.question.controller;

import com.questcert.common.result.Result;
import com.questcert.config.security.RequireRole;
import com.questcert.modules.question.dto.CategoryDTO;
import com.questcert.modules.question.service.CategoryService;
import com.questcert.modules.question.vo.CategoryVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/question/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping("/tree")
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<List<CategoryVO>> tree() {
        return Result.success(categoryService.getTree());
    }

    @PostMapping
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<Void> create(@Valid @RequestBody CategoryDTO dto) {
        categoryService.create(dto);
        return Result.success();
    }

    @PutMapping("/{id}")
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody CategoryDTO dto) {
        categoryService.update(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return Result.success();
    }
}
