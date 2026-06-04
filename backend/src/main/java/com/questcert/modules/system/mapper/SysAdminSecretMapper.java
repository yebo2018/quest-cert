package com.questcert.modules.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SysAdminSecretMapper {

    @Select("SELECT COUNT(*) FROM sys_admin_secret WHERE secret_key = #{key} AND status = 1")
    int verifySecretKey(String key);
}
