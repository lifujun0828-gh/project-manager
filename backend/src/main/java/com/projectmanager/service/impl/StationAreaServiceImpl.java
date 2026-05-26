package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.project.StationArea;
import com.projectmanager.mapper.StationAreaMapper;
import com.projectmanager.service.StationAreaService;
import org.springframework.stereotype.Service;

@Service
public class StationAreaServiceImpl extends ServiceImpl<StationAreaMapper, StationArea> implements StationAreaService {
}
