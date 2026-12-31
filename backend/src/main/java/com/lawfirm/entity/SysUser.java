package com.lawfirm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统用户
 */
@Data
@TableName("sys_user")
public class SysUser {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    /** 密码（BCrypt 加密），序列化时忽略 */
    @JsonIgnore
    private String password;

    private String realName;

    /** 角色：ADMIN-管理员 LAWYER-律师 CLERK-助理 */
    private String role;

    private String phone;

    private LocalDateTime createTime;
}
