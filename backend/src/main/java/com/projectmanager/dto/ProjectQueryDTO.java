package com.projectmanager.dto;

import lombok.Data;

@Data
public class ProjectQueryDTO {

    private String name;
    private String code;
    private String type;
    private Integer status;
    private String managerName;
    private String startDate;
    private String endDate;
    private Integer page;
    private Integer size;
}
