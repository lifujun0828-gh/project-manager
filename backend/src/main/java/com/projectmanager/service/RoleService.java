package com.projectmanager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.projectmanager.entity.sys.Role;

import java.util.List;

public interface RoleService extends IService<Role> {

    void saveMenuPerms(Long roleId, List<Long> menuIds);

    List<Long> getMenuIds(Long roleId);
}
