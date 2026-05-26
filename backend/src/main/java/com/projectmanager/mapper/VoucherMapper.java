package com.projectmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.projectmanager.entity.finance.Voucher;
import com.projectmanager.entity.finance.VoucherEntry;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper public interface VoucherMapper extends BaseMapper<Voucher> {
    @Select("SELECT * FROM biz_voucher_entry WHERE voucher_id=#{voucherId} AND deleted=0 ORDER BY entry_order")
    List<VoucherEntry> selectEntries(Long voucherId);
}
