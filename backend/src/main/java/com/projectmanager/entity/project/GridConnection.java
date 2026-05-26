package com.projectmanager.entity.project;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("biz_grid_connection")
public class GridConnection {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long projectId;
    private String connectionType;
    private String voltageLevel;
    private String substationName;
    private java.math.BigDecimal accessCapacity;
    private String gridCompany;
    private LocalDate accessAgreementDate;
    private LocalDate gridConnectionDate;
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
