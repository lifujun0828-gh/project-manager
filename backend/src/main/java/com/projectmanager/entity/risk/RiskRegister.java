package com.projectmanager.entity.risk;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("biz_risk_register")
public class RiskRegister {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long projectId;
    private String riskNo;
    private String riskTitle;
    private String riskCategory;
    private String riskDescription;
    private Integer probability;
    private Integer impact;
    private String riskLevel;
    private String mitigationPlan;
    private String contingencyPlan;
    private Long ownerId;
    private String ownerName;
    private Long identifiedById;
    private String identifiedByName;
    private LocalDate identifiedDate;
    private LocalDate dueDate;
    private LocalDate resolvedDate;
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
