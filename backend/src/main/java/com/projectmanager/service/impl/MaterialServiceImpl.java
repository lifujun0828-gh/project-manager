package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.common.exception.BusinessException;
import com.projectmanager.entity.material.Inbound;
import com.projectmanager.entity.material.Material;
import com.projectmanager.entity.material.Outbound;
import com.projectmanager.mapper.InboundMapper;
import com.projectmanager.mapper.MaterialMapper;
import com.projectmanager.mapper.OutboundMapper;
import com.projectmanager.service.MaterialService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MaterialServiceImpl extends ServiceImpl<MaterialMapper, Material> implements MaterialService {

    private final MaterialMapper materialMapper;
    private final InboundMapper inboundMapper;
    private final OutboundMapper outboundMapper;

    @Override
    @Transactional
    public void inbound(Inbound inbound) {
        Material material = materialMapper.selectById(inbound.getMaterialId());
        if (material == null) {
            throw new BusinessException("物料不存在");
        }
        BigDecimal currentStock = material.getCurrentStock() != null ? material.getCurrentStock() : BigDecimal.ZERO;
        BigDecimal quantity = inbound.getQuantity() != null ? inbound.getQuantity() : BigDecimal.ZERO;
        material.setCurrentStock(currentStock.add(quantity));
        materialMapper.updateById(material);
    }

    @Override
    @Transactional
    public void outbound(Outbound outbound) {
        Material material = materialMapper.selectById(outbound.getMaterialId());
        if (material == null) {
            throw new BusinessException("物料不存在");
        }

        BigDecimal currentStock = material.getCurrentStock() != null ? material.getCurrentStock() : BigDecimal.ZERO;
        BigDecimal quantity = outbound.getQuantity() != null ? outbound.getQuantity() : BigDecimal.ZERO;

        if (currentStock.compareTo(quantity) < 0) {
            throw new BusinessException("库存不足，当前库存：" + currentStock);
        }

        material.setCurrentStock(currentStock.subtract(quantity));
        materialMapper.updateById(material);
    }

    @Override
    public List<Material> getLowStock() {
        return materialMapper.selectLowStockMaterials();
    }
}
