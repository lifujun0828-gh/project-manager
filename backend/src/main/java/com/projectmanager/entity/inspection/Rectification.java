package com.projectmanager.entity.inspection;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("biz_rectification")
public class Rectification implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long issueId;

    private Long projectId;

    private String rectificationContent;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate rectificationDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate completedDate;

    private Long rectifierId;

    private String rectifierName;

    private String beforeImages;

    private String afterImages;

    private Integer status;

    private Long reviewerId;

    private String reviewerName;

    private String reviewOpinion;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate reviewDate;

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
