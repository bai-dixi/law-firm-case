package com.lawfirm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 案件任务/日程
 */
@Data
@TableName("case_task")
public class CaseTask {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long caseId;

    private String title;

    private String content;

    /** 任务日期 */
    private LocalDate taskDate;

    /** 状态：待办/已完成 */
    private String status;

    private LocalDateTime createTime;
}
