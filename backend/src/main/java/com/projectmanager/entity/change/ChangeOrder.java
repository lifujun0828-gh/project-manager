package com.projectmanager.entity.change;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("biz_change_order")
public class ChangeOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long projectId;
    private String changeNo;
    private String changeType;
    private String changeReason;
    private String changeContent;
    private java.math.BigDecimal originalAmount;
    private java.math.BigDecimal changeAmount;
    private Integer affectDays;
    private Long applicantId;
    private String applicantName;
    private LocalDate applyDate;
    private Long approvalFlowId;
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
