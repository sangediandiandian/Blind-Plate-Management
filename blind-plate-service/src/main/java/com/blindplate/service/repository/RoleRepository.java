package com.blindplate.service.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blindplate.service.entity.Role;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 角色Repository接口
 */
@Mapper
public interface RoleRepository extends BaseMapper<Role> {
    
    /**
     * 根据角色编码查询角色
     * @param code 角色编码
     * @return 角色信息
     */
    @Select("SELECT * FROM role WHERE code = #{code} AND deleted = 0")
    Role findByCode(@Param("code") String code);
    
    /**
     * 根据角色类型查询角色列表
     * @param type 角色类型
     * @return 角色列表
     */
    @Select("SELECT * FROM role WHERE type = #{type} AND deleted = 0 ORDER BY sort_order ASC")
    List<Role> findByType(@Param("type") String type);
    
    /**
     * 根据组织ID查询角色列表
     * @param organizationId 组织ID
     * @return 角色列表
     */
    @Select("SELECT * FROM role WHERE (organization_id = #{organizationId} OR organization_id IS NULL) AND deleted = 0 ORDER BY sort_order ASC")
    List<Role> findByOrganizationId(@Param("organizationId") String organizationId);
    
    /**
     * 查询全局角色列表（不限制组织）
     * @return 全局角色列表
     */
    @Select("SELECT * FROM role WHERE organization_id IS NULL AND deleted = 0 ORDER BY sort_order ASC")
    List<Role> findGlobalRoles();
    
    /**
     * 根据用户ID查询用户角色列表
     * @param userId 用户ID
     * @return 角色列表
     */
    List<Role> findByUserId(@Param("userId") String userId);
}