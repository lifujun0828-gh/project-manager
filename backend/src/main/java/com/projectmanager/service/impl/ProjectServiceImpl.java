package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.common.exception.BusinessException;
import com.projectmanager.dto.ProjectQueryDTO;
import com.projectmanager.entity.project.Project;
import com.projectmanager.mapper.ProjectMapper;
import com.projectmanager.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class ProjectServiceImpl extends ServiceImpl<ProjectMapper, Project> implements ProjectService {

    private final ProjectMapper projectMapper;

    @Override
    public IPage<Project> queryPage(ProjectQueryDTO dto) {
        Page<Project> page = new Page<>(dto.getPage() != null ? dto.getPage() : 1,
                dto.getSize() != null ? dto.getSize() : 10);
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(dto.getName())) {
            wrapper.like(Project::getName, dto.getName());
        }
        if (StringUtils.hasText(dto.getCode())) {
            wrapper.like(Project::getCode, dto.getCode());
        }
        if (StringUtils.hasText(dto.getType())) {
            wrapper.eq(Project::getType, dto.getType());
        }
        if (dto.getStatus() != null) {
            wrapper.eq(Project::getStatus, dto.getStatus());
        }
        if (StringUtils.hasText(dto.getManagerName())) {
            wrapper.like(Project::getManagerName, dto.getManagerName());
        }
        if (StringUtils.hasText(dto.getStartDate())) {
            wrapper.ge(Project::getStartDate, dto.getStartDate());
        }
        if (StringUtils.hasText(dto.getEndDate())) {
            wrapper.le(Project::getEndDate, dto.getEndDate());
        }
        wrapper.orderByDesc(Project::getCreateTime);
        return projectMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional
    public void archive(Long id) {
        Project project = projectMapper.selectById(id);
        if (project == null) {
            throw new BusinessException("项目不存在");
        }
        project.setStatus(3);
        projectMapper.updateById(project);
    }

    @Override
    @Transactional
    public void disable(Long id) {
        Project project = projectMapper.selectById(id);
        if (project == null) {
            throw new BusinessException("项目不存在");
        }
        project.setStatus(4);
        projectMapper.updateById(project);
    }
}
