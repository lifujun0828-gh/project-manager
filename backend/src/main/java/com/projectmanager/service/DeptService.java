package com.projectmanager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.projectmanager.entity.sys.Dept;

import java.util.List;

public interface DeptService extends IService<Dept> {

    List<Dept> getDeptTree();
}
