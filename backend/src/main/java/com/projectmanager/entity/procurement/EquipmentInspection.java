package com.projectmanager.entity.procurement;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("biz_equipment_inspection")
public class EquipmentInspection {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long projectId;
    private String equipmentType;
    private String batchNo;
    private String orderNo;
    private Long supplierId;
    private String manufacturer;
    private Integer quantity;
    private LocalDate inspectionDate;
    private Long inspectorId;
    private String inspectorName;
    private Integer inspectionResult;
    private String inspectionReport;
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
