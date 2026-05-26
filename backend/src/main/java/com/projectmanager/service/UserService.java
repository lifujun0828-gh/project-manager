package com.projectmanager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.projectmanager.entity.sys.User;
import com.projectmanager.security.UserDetailsServiceImpl.LoginUser;

import java.util.List;

public interface UserService extends IService<User> {

    LoginUser login(String username, String password);

    void updatePassword(Long userId, String oldPwd, String newPwd);

    void assignRoles(Long userId, List<Long> roleIds);

    List<String> getUserPerms(Long userId);
}
