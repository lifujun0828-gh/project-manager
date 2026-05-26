package com.projectmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.projectmanager.entity.finance.AccountSubject;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper public interface AccountSubjectMapper extends BaseMapper<AccountSubject> {
    @Select("SELECT * FROM biz_account_subject WHERE status=1 AND is_leaf=1 AND deleted=0 ORDER BY subject_code")
    List<AccountSubject> selectLeafSubjects();
}
