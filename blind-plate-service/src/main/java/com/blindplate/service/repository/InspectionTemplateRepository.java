package com.blindplate.service.repository;

import com.blindplate.service.entity.InspectionTemplate;
import com.blindplate.service.dto.InspectionTemplateQueryRequest;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 验收管控模板Repository
 */
@Mapper
public interface InspectionTemplateRepository {
    
    /**
     * 插入验收模板
     */
    void insert(InspectionTemplate template);
    
    /**
     * 根据ID查询验收模板
     */
    InspectionTemplate findById(@Param("id") String id);
    
    /**
     * 更新验收模板
     */
    void update(InspectionTemplate template);
    
    /**
     * 删除验收模板
     */
    void deleteById(@Param("id") String id);
    
    /**
     * 根据条件查询验收模板列表
     */
    List<InspectionTemplate> findByCondition(InspectionTemplateQueryRequest request);
    
    /**
     * 根据组织ID查询验收模板
     */
    List<InspectionTemplate> findByOrganizationId(@Param("organizationId") String organizationId);
    
    /**
     * 根据层级和类型查询验收模板
     */
    List<InspectionTemplate> findByLevelAndType(@Param("level") String level, @Param("type") String type);
    
    /**
     * 检查模板名称是否存在
     */
    boolean existsByName(@Param("name") String name, @Param("organizationId") String organizationId);
    
    /**
     * 统计查询结果数量
     */
    int countByCondition(InspectionTemplateQueryRequest request);
}