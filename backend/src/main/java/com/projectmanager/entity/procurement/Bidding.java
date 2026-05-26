package com.projectmanager.entity.procurement;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("biz_bidding")
public class Bidding {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long projectId;
    private String bidNo;
    private String bidName;
    private String bidType;
    private String bidScope;
    private java.math.BigDecimal bidAmount;
    private LocalDate openDate;
    private LocalDate closeDate;
    private Integer bidStatus;
    private String winnerBidder;
    private java.math.BigDecimal contractAmount;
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
