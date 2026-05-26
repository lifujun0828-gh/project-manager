package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.material.Outbound;
import com.projectmanager.mapper.OutboundMapper;
import com.projectmanager.service.OutboundService;
import org.springframework.stereotype.Service;

@Service
public class OutboundServiceImpl extends ServiceImpl<OutboundMapper, Outbound> implements OutboundService {
}
