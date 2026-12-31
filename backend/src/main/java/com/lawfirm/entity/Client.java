package com.lawfirm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 客户
 */
@Data
@TableName("client")
public class Client {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String gender;

    private String phone;

    private String email;

    /** 证件号 */
    private String idCard;

    private String address;

    /** 客户来源 */
    private String source;

    private String remark;

    private LocalDateTime createTime;
}
