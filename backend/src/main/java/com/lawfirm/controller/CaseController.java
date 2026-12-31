package com.lawfirm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lawfirm.common.Result;
import com.lawfirm.entity.CaseInfo;
import com.lawfirm.service.CaseInfoService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 案件管理
 */
@RestController
@RequestMapping("/api/case")
public class CaseController {

    private final CaseInfoService caseInfoService;

    public CaseController(CaseInfoService caseInfoService) {
        this.caseInfoService = caseInfoService;
    }

    @GetMapping("/page")
    public Result<Page<CaseInfo>> page(@RequestParam(defaultValue = "1") int pageNum,
                                       @RequestParam(defaultValue = "10") int pageSize,
                                       @RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) String status) {
        return Result.ok(caseInfoService.page(pageNum, pageSize, keyword, status));
    }

    @GetMapping("/{id}")
    public Result<CaseInfo> get(@PathVariable Long id) {
        return Result.ok(caseInfoService.getById(id));
    }

    @PostMapping
    public Result<CaseInfo> add(@RequestBody CaseInfo caseInfo) {
        return Result.ok(caseInfoService.add(caseInfo));
    }

    @PutMapping
    public Result<Void> update(@RequestBody CaseInfo caseInfo) {
        caseInfoService.update(caseInfo);
        return Result.ok();
    }

    /** 状态流转 */
    @PutMapping("/{id}/status")
    public Result<Void> changeStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        caseInfoService.changeStatus(id, body.get("status"));
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        caseInfoService.delete(id);
        return Result.ok();
    }

    /** 案件状态列表 */
    @GetMapping("/statuses")
    public Result<java.util.List<String>> statuses() {
        return Result.ok(CaseInfoService.STATUS_FLOW);
    }
}
