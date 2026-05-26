package com.projectmanager.entity.project;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("biz_station_area")
public class StationArea {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long projectId;
    private String areaName;
    private String areaCode;
    private String areaType;
    private java.math.BigDecimal totalCapacity;
    private Integer panelCount;
    private Integer inverterCount;
    private String bracketType;
    private java.math.BigDecimal landArea;
    private Integer constructionStatus;
    private LocalDate plannedStart;
    private LocalDate plannedEnd;
    private LocalDate actualStart;
    private LocalDate actualEnd;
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
