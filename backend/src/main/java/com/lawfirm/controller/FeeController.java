package com.lawfirm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lawfirm.common.Result;
import com.lawfirm.entity.CaseFee;
import com.lawfirm.service.CaseFeeService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 案件费用管理
 */
@RestController
@RequestMapping("/api/fee")
public class FeeController {

    private final CaseFeeService feeService;

    public FeeController(CaseFeeService feeService) {
        this.feeService = feeService;
    }

    @GetMapping("/page")
    public Result<Page<CaseFee>> page(@RequestParam(defaultValue = "1") int pageNum,
                                      @RequestParam(defaultValue = "10") int pageSize,
                                      @RequestParam(required = false) Long caseId,
                                      @RequestParam(required = false) String feeType) {
        return Result.ok(feeService.page(pageNum, pageSize, caseId, feeType));
    }

    /** 收支汇总 */
    @GetMapping("/summary")
    public Result<Map<String, Object>> summary(@RequestParam(required = false) Long caseId) {
        return Result.ok(feeService.summary(caseId));
    }

    @PostMapping
    public Result<CaseFee> add(@RequestBody CaseFee fee) {
        return Result.ok(feeService.add(fee));
    }

    @PutMapping
    public Result<Void> update(@RequestBody CaseFee fee) {
        feeService.update(fee);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        feeService.delete(id);
        return Result.ok();
    }
}
