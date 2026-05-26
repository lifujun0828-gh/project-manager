package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.ops.DeviceMonitor;
import com.projectmanager.mapper.DeviceMonitorMapper;
import com.projectmanager.service.DeviceMonitorService;
import org.springframework.stereotype.Service;

@Service
public class DeviceMonitorServiceImpl extends ServiceImpl<DeviceMonitorMapper, DeviceMonitor> implements DeviceMonitorService {
}
