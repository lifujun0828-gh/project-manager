package com.projectmanager.dto;

import lombok.Data;

@Data
public class UserQueryDTO {

    private String username;
    private String realName;
    private Integer status;
    private Long deptId;
    private Long orgId;
    private Long roleId;
    private Integer page;
    private Integer size;
}
