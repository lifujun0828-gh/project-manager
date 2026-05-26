package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.material.Inbound;
import com.projectmanager.mapper.InboundMapper;
import com.projectmanager.service.InboundService;
import org.springframework.stereotype.Service;

@Service
public class InboundServiceImpl extends ServiceImpl<InboundMapper, Inbound> implements InboundService {
}
