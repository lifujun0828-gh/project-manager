package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.ops.WorkTicket;
import com.projectmanager.mapper.WorkTicketMapper;
import com.projectmanager.service.WorkTicketService;
import org.springframework.stereotype.Service;

@Service
public class WorkTicketServiceImpl extends ServiceImpl<WorkTicketMapper, WorkTicket> implements WorkTicketService {
}
