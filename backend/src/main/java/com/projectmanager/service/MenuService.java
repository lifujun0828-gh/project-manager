package com.projectmanager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.projectmanager.entity.sys.Menu;

import java.util.List;

public interface MenuService extends IService<Menu> {

    List<Menu> getUserMenus(Long userId);

    List<Menu> getMenuTree();
}
