package com.projectmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.projectmanager.entity.sys.DictData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DictDataMapper extends BaseMapper<DictData> {

    @Select("SELECT * FROM sys_dict_data " +
            "WHERE dict_type_id = (SELECT id FROM sys_dict_type WHERE dict_code = #{dictCode}) " +
            "AND status = 1 ORDER BY sort_order")
    List<DictData> selectByDictCode(String dictCode);
}
