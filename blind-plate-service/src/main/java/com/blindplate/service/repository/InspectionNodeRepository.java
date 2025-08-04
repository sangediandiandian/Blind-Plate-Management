package com.blindplate.service.repository;

import com.blindplate.service.entity.InspectionNode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 验收节点Repository
 */
@Mapper
public interface InspectionNodeRepository {
    
    /**
     * 插入验收节点
     */
    void insert(InspectionNode node);
    
    /**
     * 批量插入验收节点
     */
    void batchInsert(@Param("nodes") List<InspectionNode> nodes);
    
    /**
     * 根据ID查询验收节点
     */
    InspectionNode findById(@Param("id") String id);
    
    /**
     * 更新验收节点
     */
    void update(InspectionNode node);
    
    /**
     * 删除验收节点
     */
    void deleteById(@Param("id") String id);
    
    /**
     * 根据模板ID查询验收节点列表
     */
    List<InspectionNode> findByTemplateId(@Param("templateId") String templateId);
    
    /**
     * 根据模板ID删除验收节点
     */
    void deleteByTemplateId(@Param("templateId") String templateId);
    
    /**
     * 根据模板ID和节点类型查询验收节点
     */
    List<InspectionNode> findByTemplateIdAndNodeType(@Param("templateId") String templateId, 
                                                     @Param("nodeType") String nodeType);
}