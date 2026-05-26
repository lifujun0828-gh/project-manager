package com.projectmanager.entity.grid;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("biz_grid_test")
public class GridTest {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long projectId;
    private String testName;
    private String testType;
    private String testStandard;
    private LocalDate plannedDate;
    private LocalDate actualDate;
    private String testOrganization;
    private Integer testResult;
    private String testReport;
    private String attachmentUrls;
    private Long responsibleId;
    private String responsibleName;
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
