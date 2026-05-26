package com.projectmanager.entity.project;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data @TableName("biz_wbs_task")
public class WbsTask implements Serializable {
    @TableId(type=IdType.AUTO) private Long id;
    private Long projectId; private Long phaseId; private Long parentId;
    private String taskName; private String taskCode;
    @JsonFormat(pattern="yyyy-MM-dd") private LocalDate plannedStartDate;
    @JsonFormat(pattern="yyyy-MM-dd") private LocalDate plannedEndDate;
    @JsonFormat(pattern="yyyy-MM-dd") private LocalDate actualStartDate;
    @JsonFormat(pattern="yyyy-MM-dd") private LocalDate actualEndDate;
    private Integer plannedDays; private BigDecimal progressPct;
    private BigDecimal weight; private String dependencies;
    private Long assigneeId; private String assigneeName;
    private Integer status; private Integer sortOrder; private String remark;
    @TableLogic private Integer deleted;
    @TableField(fill=FieldFill.INSERT) @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss") private LocalDateTime createTime;
    @TableField(fill=FieldFill.INSERT_UPDATE) @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss") private LocalDateTime updateTime;
    @TableField(fill=FieldFill.INSERT) private Long createBy;
    @TableField(fill=FieldFill.INSERT_UPDATE) private Long updateBy;
    @TableField(exist=false) private List<WbsTask> children;
}
