package com.lawfirm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lawfirm.common.Result;
import com.lawfirm.entity.Lawyer;
import com.lawfirm.service.LawyerService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 律师管理
 */
@RestController
@RequestMapping("/api/lawyer")
public class LawyerController {

    private final LawyerService lawyerService;

    public LawyerController(LawyerService lawyerService) {
        this.lawyerService = lawyerService;
    }

    @GetMapping("/page")
    public Result<Page<Lawyer>> page(@RequestParam(defaultValue = "1") int pageNum,
                                     @RequestParam(defaultValue = "10") int pageSize,
                                     @RequestParam(required = false) String keyword) {
        return Result.ok(lawyerService.page(pageNum, pageSize, keyword));
    }

    @GetMapping("/active")
    public Result<List<Lawyer>> active() {
        return Result.ok(lawyerService.listActive());
    }

    @PostMapping
    public Result<Lawyer> add(@RequestBody Lawyer lawyer) {
        return Result.ok(lawyerService.add(lawyer));
    }

    @PutMapping
    public Result<Void> update(@RequestBody Lawyer lawyer) {
        lawyerService.update(lawyer);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        lawyerService.delete(id);
        return Result.ok();
    }
}
