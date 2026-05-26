package com.projectmanager.entity.ops;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("biz_device_monitor")
public class DeviceMonitor {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long projectId;
    private Long componentId;
    private LocalDateTime monitorTime;
    private java.math.BigDecimal dcVoltage;
    private java.math.BigDecimal dcCurrent;
    private java.math.BigDecimal acVoltage;
    private java.math.BigDecimal acCurrent;
    private java.math.BigDecimal activePower;
    private java.math.BigDecimal reactivePower;
    private java.math.BigDecimal powerFactor;
    private java.math.BigDecimal temperature;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
}
