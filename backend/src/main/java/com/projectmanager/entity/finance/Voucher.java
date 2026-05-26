package com.projectmanager.entity.finance;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data @TableName("biz_voucher")
public class Voucher implements Serializable {
    @TableId(type=IdType.AUTO) private Long id;
    private String voucherNo; @JsonFormat(pattern="yyyy-MM-dd") private LocalDate voucherDate;
    private String businessType; private Long businessId; private String summary;
    private BigDecimal totalAmount; private Integer status;
    private Long auditorId; private String auditorName; @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss") private LocalDateTime auditTime;
    @TableLogic private Integer deleted;
    @TableField(fill=FieldFill.INSERT) @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss") private LocalDateTime createTime;
    @TableField(fill=FieldFill.INSERT_UPDATE) @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss") private LocalDateTime updateTime;
    @TableField(fill=FieldFill.INSERT) private Long createBy;
    @TableField(fill=FieldFill.INSERT_UPDATE) private Long updateBy;
    @TableField(exist=false) private List<VoucherEntry> entries;
}
