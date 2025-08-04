package com.blindplate.service.repository;

import com.blindplate.service.entity.InspectionStandard;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 验收标准Repository
 */
@Mapper
public interface InspectionStandardRepository {
    
    /**
     * 插入验收标准
     */
    void insert(InspectionStandard standard);
    
    /**
     * 批量插入验收标准
     */
    void batchInsert(@Param("standards") List<InspectionStandard> standards);
    
    /**
     * 根据ID查询验收标准
     */
    InspectionStandard findById(@Param("id") String id);
    
    /**
     * 更新验收标准
     */
    void update(InspectionStandard standard);
    
    /**
     * 删除验收标准
     */
    void deleteById(@Param("id") String id);
    
    /**
     * 根据节点ID查询验收标准列表
     */
    List<InspectionStandard> findByNodeId(@Param("nodeId") String nodeId);
    
    /**
     * 根据节点ID删除验收标准
     */
    void deleteByNodeId(@Param("nodeId") String nodeId);
    
    /**
     * 根据节点ID列表删除验收标准
     */
    void deleteByNodeIds(@Param("nodeIds") List<String> nodeIds);
}