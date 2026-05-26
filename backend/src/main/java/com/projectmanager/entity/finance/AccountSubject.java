package com.projectmanager.entity.finance;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data @TableName("biz_account_subject")
public class AccountSubject implements Serializable {
    @TableId(type=IdType.AUTO) private Long id;
    private Long parentId; private String subjectCode; private String subjectName; private String subjectFullName;
    private String subjectType; private String direction; private Integer level; private Integer isLeaf;
    private Integer isCash; private String auxType; private Integer sortOrder; private Integer status; private String remark;
    @TableLogic private Integer deleted;
    @TableField(fill=FieldFill.INSERT) @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss") private LocalDateTime createTime;
    @TableField(fill=FieldFill.INSERT_UPDATE) @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss") private LocalDateTime updateTime;
    @TableField(fill=FieldFill.INSERT) private Long createBy;
    @TableField(fill=FieldFill.INSERT_UPDATE) private Long updateBy;
    @TableField(exist=false) private List<AccountSubject> children;
}
