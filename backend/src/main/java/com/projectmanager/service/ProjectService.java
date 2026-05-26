package com.projectmanager.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.projectmanager.dto.ProjectQueryDTO;
import com.projectmanager.entity.project.Project;

public interface ProjectService extends IService<Project> {

    IPage<Project> queryPage(ProjectQueryDTO dto);

    void archive(Long id);

    void disable(Long id);
}
