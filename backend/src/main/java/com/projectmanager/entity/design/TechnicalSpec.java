package com.projectmanager.entity.design;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("biz_technical_spec")
public class TechnicalSpec {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long projectId;
    private String specNo;
    private String specName;
    private String equipmentType;
    private String specContent;
    private String attachmentUrls;
    private Long preparedById;
    private Long approvedById;
    private LocalDate preparedDate;
    private LocalDate approvedDate;
    private Integer status;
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
