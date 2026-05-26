package com.projectmanager.entity.ops;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("biz_work_ticket")
public class WorkTicket {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long projectId;
    private Long componentId;
    private String ticketNo;
    private String ticketType;
    private Integer priority;
    private String description;
    private String faultType;
    private Long creatorId;
    private String creatorName;
    private Long assigneeId;
    private String assigneeName;
    private LocalDateTime createdTime;
    private LocalDateTime assignedTime;
    private LocalDateTime plannedStart;
    private LocalDateTime plannedEnd;
    private LocalDateTime actualStart;
    private LocalDateTime actualEnd;
    private String resolution;
    private String partsUsed;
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
