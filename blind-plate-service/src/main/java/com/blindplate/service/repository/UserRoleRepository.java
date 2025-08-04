package com.blindplate.service.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blindplate.service.entity.UserRole;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户角色关联Repository接口
 */
@Mapper
public interface UserRoleRepository extends BaseMapper<UserRole> {
    
    /**
     * 根据用户ID查询用户角色关联列表
     * @param userId 用户ID
     * @return 用户角色关联列表
     */
    @Select("SELECT * FROM user_role WHERE user_id = #{userId}")
    List<UserRole> findByUserId(@Param("userId") String userId);
    
    /**
     * 根据角色ID查询用户角色关联列表
     * @param roleId 角色ID
     * @return 用户角色关联列表
     */
    @Select("SELECT * FROM user_role WHERE role_id = #{roleId}")
    List<UserRole> findByRoleId(@Param("roleId") String roleId);
    
    /**
     * 根据用户ID和角色ID查询关联关系
     * @param userId 用户ID
     * @param roleId 角色ID
     * @return 用户角色关联
     */
    @Select("SELECT * FROM user_role WHERE user_id = #{userId} AND role_id = #{roleId}")
    UserRole findByUserIdAndRoleId(@Param("userId") String userId, @Param("roleId") String roleId);
    
    /**
     * 根据用户ID删除所有角色关联
     * @param userId 用户ID
     * @return 删除数量
     */
    @Delete("DELETE FROM user_role WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") String userId);
    
    /**
     * 根据角色ID删除所有用户关联
     * @param roleId 角色ID
     * @return 删除数量
     */
    @Delete("DELETE FROM user_role WHERE role_id = #{roleId}")
    int deleteByRoleId(@Param("roleId") String roleId);
    
    /**
     * 批量插入用户角色关联
     * @param userRoles 用户角色关联列表
     * @return 插入数量
     */
    int batchInsert(@Param("userRoles") List<UserRole> userRoles);
}