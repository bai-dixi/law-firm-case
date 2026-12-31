package com.lawfirm.controller;

import com.lawfirm.common.BusinessException;
import com.lawfirm.common.Result;
import com.lawfirm.entity.SysUser;
import com.lawfirm.service.SysUserService;
import com.lawfirm.util.JwtUtil;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 登录认证
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final SysUserService userService;
    private final JwtUtil jwtUtil;

    public AuthController(SysUserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        if (username == null || password == null) {
            throw new BusinessException("用户名和密码不能为空");
        }
        SysUser user = userService.findByUsername(username.trim());
        if (user == null || !userService.checkPassword(user, password)) {
            throw new BusinessException("用户名或密码错误");
        }
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", user);
        return Result.ok(data);
    }

    /** 当前登录用户信息 */
    @GetMapping("/info")
    public Result<SysUser> info(@RequestAttribute("userId") Long userId) {
        return Result.ok(userService.getById(userId));
    }

    /** 修改自己的密码 */
    @PostMapping("/change-password")
    public Result<Void> changePassword(@RequestAttribute("userId") Long userId,
                                       @RequestBody Map<String, String> body) {
        userService.changePassword(userId, body.get("oldPassword"), body.get("newPassword"));
        return Result.ok();
    }
}
