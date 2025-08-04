package com.blindplate.service.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blindplate.service.entity.WorkGroup;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 工作组Repository
 */
@Mapper
public interface WorkGroupRepository extends BaseMapper<WorkGroup> {
    
    /**
     * 根据组织ID查询工作组列表
     * 
     * @param organizationId 组织ID
     * @return 工作组列表
     */
    List<WorkGroup> findByOrganizationId(@Param("organizationId") String organizationId);
    
    /**
     * 根据类型和组织ID查询工作组列表
     * 
     * @param type 工作组类型
     * @param organizationId 组织ID
     * @return 工作组列表
     */
    List<WorkGroup> findByTypeAndOrganizationId(@Param("type") String type, @Param("organizationId") String organizationId);
    
    /**
     * 根据专业类别查询工作组列表
     * 
     * @param specialty 专业类别
     * @return 工作组列表
     */
    List<WorkGroup> findBySpecialty(@Param("specialty") String specialty);
    
    /**
     * 根据组长ID查询工作组列表
     * 
     * @param leaderId 组长ID
     * @return 工作组列表
     */
    List<WorkGroup> findByLeaderId(@Param("leaderId") String leaderId);
    
    /**
     * 检查工作组编码是否存在
     * 
     * @param code 工作组编码
     * @param excludeId 排除的ID（用于更新时检查）
     * @return 是否存在
     */
    boolean existsByCode(@Param("code") String code, @Param("excludeId") String excludeId);
}