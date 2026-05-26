package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.sys.Menu;
import com.projectmanager.mapper.MenuMapper;
import com.projectmanager.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MenuServiceImpl extends ServiceImpl<MenuMapper, Menu> implements MenuService {

    private final MenuMapper menuMapper;

    @Override
    public List<Menu> getUserMenus(Long userId) {
        List<Menu> allMenus = menuMapper.selectMenusByUserId(userId);
        return buildMenuTree(allMenus);
    }

    @Override
    public List<Menu> getMenuTree() {
        List<Menu> allMenus = menuMapper.selectList(null);
        return buildMenuTree(allMenus);
    }

    private List<Menu> buildMenuTree(List<Menu> allMenus) {
        List<Menu> topMenus = allMenus.stream()
                .filter(m -> m.getParentId() == null || m.getParentId() == 0)
                .collect(Collectors.toList());

        for (Menu top : topMenus) {
            top.setChildren(getChildren(top.getId(), allMenus));
        }
        return topMenus;
    }

    private List<Menu> getChildren(Long parentId, List<Menu> allMenus) {
        List<Menu> children = allMenus.stream()
                .filter(m -> parentId.equals(m.getParentId()))
                .collect(Collectors.toList());

        for (Menu child : children) {
            child.setChildren(getChildren(child.getId(), allMenus));
        }
        return children.isEmpty() ? null : children;
    }
}
