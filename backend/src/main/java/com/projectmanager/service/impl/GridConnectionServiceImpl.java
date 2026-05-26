package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.project.GridConnection;
import com.projectmanager.mapper.GridConnectionMapper;
import com.projectmanager.service.GridConnectionService;
import org.springframework.stereotype.Service;

@Service
public class GridConnectionServiceImpl extends ServiceImpl<GridConnectionMapper, GridConnection> implements GridConnectionService {
}
