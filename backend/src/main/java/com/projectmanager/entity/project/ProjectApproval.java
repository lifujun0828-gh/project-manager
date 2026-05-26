package com.projectmanager.entity.project;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("biz_project_approval")
public class ProjectApproval {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long projectId;
    private String approvalType;
    private String approvalNo;
    private LocalDate approvalDate;
    private LocalDate expiryDate;
    private String issuingAuthority;
    private Integer status;
    private String attachmentUrls;
    private String remark;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableField(fill = FieldFill.INSERT)
    private Long createBy;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Long updateBy;
    @TableLogic
    private Integer deleted;
}
