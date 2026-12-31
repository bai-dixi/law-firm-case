package com.lawfirm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 律师
 */
@Data
@TableName("lawyer")
public class Lawyer {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String gender;

    private String phone;

    private String email;

    /** 职称 */
    private String title;

    /** 擅长领域 */
    private String specialty;

    /** 状态：在职/离职 */
    private String status;

    private LocalDate hireDate;

    private LocalDateTime createTime;
}
