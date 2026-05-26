package com.projectmanager.entity.finance;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @TableName("biz_voucher_entry")
public class VoucherEntry implements Serializable {
    @TableId(type=IdType.AUTO) private Long id;
    private Long voucherId; private Integer entryOrder; private String direction;
    private String subject; private BigDecimal amount; private String summary;
    @TableLogic private Integer deleted;
    @TableField(fill=FieldFill.INSERT) @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss") private LocalDateTime createTime;
}
