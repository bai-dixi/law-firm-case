package com.lawfirm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lawfirm.common.Result;
import com.lawfirm.entity.CaseTask;
import com.lawfirm.service.CaseTaskService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 任务/日程管理
 */
@RestController
@RequestMapping("/api/task")
public class TaskController {

    private final CaseTaskService taskService;

    public TaskController(CaseTaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/page")
    public Result<Page<CaseTask>> page(@RequestParam(defaultValue = "1") int pageNum,
                                       @RequestParam(defaultValue = "10") int pageSize,
                                       @RequestParam(required = false) Long caseId,
                                       @RequestParam(required = false) String status,
                                       @RequestParam(required = false)
                                       @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.ok(taskService.page(pageNum, pageSize, caseId, status, date));
    }

    /** 今日待办 */
    @GetMapping("/today")
    public Result<List<CaseTask>> today() {
        return Result.ok(taskService.todayTodos());
    }

    @PostMapping
    public Result<CaseTask> add(@RequestBody CaseTask task) {
        return Result.ok(taskService.add(task));
    }

    @PutMapping
    public Result<Void> update(@RequestBody CaseTask task) {
        taskService.update(task);
        return Result.ok();
    }

    /** 切换完成/待办 */
    @PutMapping("/{id}/toggle")
    public Result<Void> toggle(@PathVariable Long id) {
        taskService.toggle(id);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        taskService.delete(id);
        return Result.ok();
    }
}
