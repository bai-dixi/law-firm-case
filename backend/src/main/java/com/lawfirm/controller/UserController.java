package com.lawfirm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lawfirm.common.Result;
import com.lawfirm.entity.SysUser;
import com.lawfirm.service.SysUserService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 系统用户管理
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    private final SysUserService userService;

    public UserController(SysUserService userService) {
        this.userService = userService;
    }

    @GetMapping("/page")
    public Result<Page<SysUser>> page(@RequestParam(defaultValue = "1") int pageNum,
                                      @RequestParam(defaultValue = "10") int pageSize,
                                      @RequestParam(required = false) String keyword) {
        return Result.ok(userService.page(pageNum, pageSize, keyword));
    }

    @PostMapping
    public Result<SysUser> add(@RequestBody SysUser user) {
        return Result.ok(userService.add(user));
    }

    @PutMapping
    public Result<Void> update(@RequestBody SysUser user) {
        userService.update(user);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return Result.ok();
    }

    /** 重置密码为 123456 */
    @PostMapping("/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id) {
        userService.resetPassword(id);
        return Result.ok();
    }

    @GetMapping("/roles")
    public Result<String[]> roles() {
        return Result.ok(new String[]{"ADMIN", "LAWYER", "CLERK"});
    }
}
