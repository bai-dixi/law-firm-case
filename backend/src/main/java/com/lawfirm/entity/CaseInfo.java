package com.lawfirm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 案件
 */
@Data
@TableName("case_info")
public class CaseInfo {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 案号 */
    private String caseNo;

    /** 案件名称 */
    private String caseName;

    /** 案件类型：民事/刑事/行政/经济/其他 */
    private String caseType;

    private Long clientId;

    private Long lawyerId;

    /** 状态：待立案/已立案/审理中/已结案/已归档 */
    private String status;

    private String description;

    /** 受理法院 */
    private String court;

    /** 立案日期 */
    private LocalDate openDate;

    /** 结案日期 */
    private LocalDate closeDate;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    /** 客户名称（联表展示用，非表字段） */
    @TableField(exist = false)
    private String clientName;

    /** 律师名称（联表展示用，非表字段） */
    @TableField(exist = false)
    private String lawyerName;
}
