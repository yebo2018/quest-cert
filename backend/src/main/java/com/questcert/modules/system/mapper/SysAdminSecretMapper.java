package com.questcert.modules.system.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysAdminSecretMapper {

    /**
     * 取出所有启用的密钥哈希（BCrypt），由调用方逐个 matches 比对。
     * 不再明文等值查询，防止密钥在数据库中以明文暴露。
     */
    @Select("SELECT secret_key FROM sys_admin_secret WHERE status = 1")
    List<String> selectActiveSecretHashes();
}
