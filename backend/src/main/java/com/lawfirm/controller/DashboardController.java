package com.lawfirm.controller;

import com.lawfirm.common.Result;
import com.lawfirm.service.CaseInfoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 仪表盘统计
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final CaseInfoService caseInfoService;

    public DashboardController(CaseInfoService caseInfoService) {
        this.caseInfoService = caseInfoService;
    }

    @GetMapping("/summary")
    public Result<Map<String, Object>> summary() {
        return Result.ok(caseInfoService.dashboard());
    }
}
