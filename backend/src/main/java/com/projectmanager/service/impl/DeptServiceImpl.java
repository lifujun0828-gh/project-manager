package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.sys.Dept;
import com.projectmanager.mapper.DeptMapper;
import com.projectmanager.service.DeptService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeptServiceImpl extends ServiceImpl<DeptMapper, Dept> implements DeptService {

    private final DeptMapper deptMapper;

    @Override
    public List<Dept> getDeptTree() {
        List<Dept> allDepts = deptMapper.selectList(null);
        List<Dept> topDepts = allDepts.stream()
                .filter(d -> d.getParentId() == null || d.getParentId() == 0)
                .collect(Collectors.toList());

        for (Dept top : topDepts) {
            top.setChildren(getChildren(top.getId(), allDepts));
        }
        return topDepts;
    }

    private List<Dept> getChildren(Long parentId, List<Dept> allDepts) {
        List<Dept> children = allDepts.stream()
                .filter(d -> parentId.equals(d.getParentId()))
                .collect(Collectors.toList());

        for (Dept child : children) {
            child.setChildren(getChildren(child.getId(), allDepts));
        }
        return children.isEmpty() ? null : children;
    }
}
