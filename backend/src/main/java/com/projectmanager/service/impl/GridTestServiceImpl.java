package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.grid.GridTest;
import com.projectmanager.mapper.GridTestMapper;
import com.projectmanager.service.GridTestService;
import org.springframework.stereotype.Service;

@Service
public class GridTestServiceImpl extends ServiceImpl<GridTestMapper, GridTest> implements GridTestService {
}
