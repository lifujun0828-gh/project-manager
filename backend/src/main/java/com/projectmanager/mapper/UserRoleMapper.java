package com.projectmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.projectmanager.entity.sys.UserRole;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserRoleMapper extends BaseMapper<UserRole> {

    @Delete("DELETE FROM sys_user_role WHERE user_id = #{userId}")
    void deleteByUserId(Long userId);

    @Select("SELECT role_id FROM sys_user_role WHERE user_id = #{userId}")
    List<Long> selectRoleIdsByUserId(Long userId);

    @Select("SELECT ur.user_id FROM sys_user_role ur JOIN sys_user u ON ur.user_id = u.id WHERE ur.role_id = #{roleId} AND u.status = 1 AND ur.deleted = 0 AND u.deleted = 0 LIMIT 1")
    Long selectUserIdByRoleId(Long roleId);
}
