package com.projectmanager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.projectmanager.entity.material.Inbound;
import com.projectmanager.entity.material.Material;
import com.projectmanager.entity.material.Outbound;

import java.util.List;

public interface MaterialService extends IService<Material> {

    void inbound(Inbound inbound);

    void outbound(Outbound outbound);

    List<Material> getLowStock();
}
