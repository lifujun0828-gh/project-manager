package com.projectmanager.entity.inspection;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("biz_safety_issue")
public class SafetyIssue implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long projectId;

    private Long inspectionId;

    private String issueTitle;

    private String issueLevel;

    private String description;

    private String imageUrls;

    private Long reporterId;

    private String reporterName;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate reportDate;

    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate deadline;

    private Long assignedToId;

    private String assignedToName;

    private String remark;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @TableField(fill = FieldFill.INSERT)
    private Long createBy;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Long updateBy;
}
