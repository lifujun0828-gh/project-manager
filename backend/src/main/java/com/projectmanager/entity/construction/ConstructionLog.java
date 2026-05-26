package com.projectmanager.entity.construction;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("biz_construction_log")
public class ConstructionLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long projectId;
    private Long stationAreaId;
    private LocalDate logDate;
    private String weather;
    private String temperature;
    private Integer workerCount;
    private Integer equipmentCount;
    private String workContent;
    private String materialUsed;
    private String safetyIncident;
    private String qualityIssue;
    private String nextDayPlan;
    private Long recorderId;
    private String recorderName;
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
