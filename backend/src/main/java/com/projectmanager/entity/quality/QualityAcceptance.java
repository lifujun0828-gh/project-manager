package com.projectmanager.entity.quality;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("biz_quality_acceptance")
public class QualityAcceptance {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long projectId;
    private Long stationAreaId;
    private String acceptanceType;
    private String acceptanceItem;
    private String acceptanceStandard;
    private LocalDate plannedDate;
    private LocalDate actualDate;
    private Integer acceptanceResult;
    private LocalDate rectificationDeadline;
    private String acceptanceOrg;
    private String inspectorNames;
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
