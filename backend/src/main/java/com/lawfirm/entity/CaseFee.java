package com.lawfirm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 案件费用
 */
@Data
@TableName("case_fee")
public class CaseFee {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long caseId;

    /** 费用名称 */
    private String feeName;

    /** 类型：收入/支出 */
    private String feeType;

    /** 金额（元） */
    private BigDecimal amount;

    private LocalDate payDate;

    private String remark;

    private LocalDateTime createTime;

    /** 案件名称（联表展示用） */
    @TableField(exist = false)
    private String caseName;
}
