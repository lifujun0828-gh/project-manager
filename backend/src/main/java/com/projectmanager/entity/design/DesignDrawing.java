package com.projectmanager.entity.design;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("biz_design_drawing")
public class DesignDrawing {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long projectId;
    private String drawingNo;
    private String drawingName;
    private String drawingType;
    private String versionNo;
    private Integer status;
    private Long designerId;
    private Long reviewerId;
    private LocalDate designDate;
    private LocalDate reviewDate;
    private String filePath;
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
