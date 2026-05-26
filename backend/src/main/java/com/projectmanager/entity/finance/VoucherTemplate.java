package com.projectmanager.entity.finance;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data @TableName("biz_voucher_template")
public class VoucherTemplate implements Serializable {
    @TableId(type=IdType.AUTO) private Long id;
    private String templateName; private String templateCode; private String businessType;
    private String drSubject; private String crSubject; private String drFormula; private String crFormula;
    private Long drSubjectId; private Long crSubjectId;
    private String summaryTemplate; private Integer status; private String remark;
    @TableLogic private Integer deleted;
    @TableField(fill=FieldFill.INSERT) @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss") private LocalDateTime createTime;
    @TableField(fill=FieldFill.INSERT_UPDATE) @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss") private LocalDateTime updateTime;
    @TableField(fill=FieldFill.INSERT) private Long createBy;
    @TableField(fill=FieldFill.INSERT_UPDATE) private Long updateBy;
}
