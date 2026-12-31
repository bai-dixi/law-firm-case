package com.lawfirm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 案件文档
 */
@Data
@TableName("case_document")
public class CaseDocument {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long caseId;

    private String fileName;

    /** 相对存储路径 */
    private String fileUrl;

    /** 文件大小（字节） */
    private Long fileSize;

    private Long uploaderId;

    private LocalDateTime uploadTime;

    private String remark;

    /** 案件名称（联表展示用） */
    @TableField(exist = false)
    private String caseName;
}
