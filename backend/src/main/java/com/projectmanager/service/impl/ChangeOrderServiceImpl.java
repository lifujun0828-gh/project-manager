package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.change.ChangeOrder;
import com.projectmanager.mapper.ChangeOrderMapper;
import com.projectmanager.service.ChangeOrderService;
import org.springframework.stereotype.Service;

@Service
public class ChangeOrderServiceImpl extends ServiceImpl<ChangeOrderMapper, ChangeOrder> implements ChangeOrderService {
}
