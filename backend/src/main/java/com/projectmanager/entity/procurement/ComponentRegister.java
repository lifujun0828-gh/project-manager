package com.projectmanager.entity.procurement;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("biz_component_register")
public class ComponentRegister {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long projectId;
    private Long stationAreaId;
    private String componentType;
    private String brand;
    private String model;
    private String serialNo;
    private String barcode;
    private java.math.BigDecimal ratedPower;
    private LocalDate productionDate;
    private LocalDate arrivalDate;
    private Long warehouseId;
    private String storageLocation;
    private LocalDate installationDate;
    private String installPosition;
    private Integer status;
    private String qrCode;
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
