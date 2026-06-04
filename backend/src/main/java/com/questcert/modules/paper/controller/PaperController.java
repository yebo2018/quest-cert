package com.questcert.modules.paper.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questcert.common.result.Result;
import com.questcert.config.security.RequireRole;
import com.questcert.modules.paper.dto.AutoComposeDTO;
import com.questcert.modules.paper.dto.PaperDTO;
import com.questcert.modules.paper.dto.PaperQueryDTO;
import com.questcert.modules.paper.service.PaperService;
import com.questcert.modules.paper.vo.PaperDetailVO;
import com.questcert.modules.paper.vo.PaperVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/paper/papers")
@RequiredArgsConstructor
public class PaperController {

    private final PaperService paperService;

    @GetMapping
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<Page<PaperVO>> list(PaperQueryDTO dto) {
        return Result.success(paperService.pagePapers(dto));
    }

    @GetMapping("/{id}")
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<PaperDetailVO> detail(@PathVariable Long id) {
        return Result.success(paperService.getDetail(id));
    }

    @PostMapping
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<Void> create(@Valid @RequestBody PaperDTO dto) {
        paperService.createPaper(dto);
        return Result.success();
    }

    @PutMapping("/{id}")
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody PaperDTO dto) {
        paperService.updatePaper(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<Void> delete(@PathVariable Long id) {
        paperService.deletePaper(id);
        return Result.success();
    }

    @PostMapping("/{id}/copy")
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<Void> copy(@PathVariable Long id) {
        paperService.copyPaper(id);
        return Result.success();
    }

    @PostMapping("/auto")
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<Void> autoCompose(@Valid @RequestBody AutoComposeDTO dto) {
        paperService.autoCompose(dto);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        paperService.updateStatus(id, body.get("status"));
        return Result.success();
    }
}
