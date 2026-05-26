package com.projectmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.projectmanager.entity.finance.VoucherTemplate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper public interface VoucherTemplateMapper extends BaseMapper<VoucherTemplate> {
    @Select("SELECT * FROM biz_voucher_template WHERE business_type=#{businessType} AND status=1 AND deleted=0 LIMIT 1")
    VoucherTemplate findByBusinessType(String businessType);
}
