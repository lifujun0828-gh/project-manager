package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.procurement.ComponentRegister;
import com.projectmanager.mapper.ComponentRegisterMapper;
import com.projectmanager.service.ComponentRegisterService;
import org.springframework.stereotype.Service;

@Service
public class ComponentRegisterServiceImpl extends ServiceImpl<ComponentRegisterMapper, ComponentRegister> implements ComponentRegisterService {
}
