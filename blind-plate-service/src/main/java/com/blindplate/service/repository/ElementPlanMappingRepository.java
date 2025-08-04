package com.blindplate.service.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blindplate.service.entity.ElementPlanMapping;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 图元与计划条目映射关系数据访问接口
 */
@Mapper
public interface ElementPlanMappingRepository extends BaseMapper<ElementPlanMapping> {
    
    /**
     * 根据工作包ID查询映射关系列表
     * @param workPackageId 工作包ID
     * @return 映射关系列表
     */
    List<ElementPlanMapping> selectByWorkPackageId(@Param("workPackageId") String workPackageId);
    
    /**
     * 根据图元ID查询映射关系列表
     * @param elementId 图元ID
     * @return 映射关系列表
     */
    List<ElementPlanMapping> selectByDiagramElementId(@Param("elementId") String elementId);
    
    /**
     * 根据计划ID查询映射关系列表
     * @param planId 计划ID
     * @return 映射关系列表
     */
    List<ElementPlanMapping> selectByBlindPlatePlanId(@Param("planId") String planId);
    
    /**
     * 根据图元ID和计划ID查询映射关系
     * @param elementId 图元ID
     * @param planId 计划ID
     * @return 映射关系
     */
    ElementPlanMapping selectByElementIdAndPlanId(@Param("elementId") String elementId, @Param("planId") String planId);
    
    /**
     * 检查映射关系是否存在
     * @param elementId 图元ID
     * @param planId 计划ID
     * @return 是否存在
     */
    Boolean existsByElementIdAndPlanId(@Param("elementId") String elementId, @Param("planId") String planId);
    
    /**
     * 批量创建映射关系
     * @param mappings 映射关系列表
     * @return 创建数量
     */
    Integer batchInsert(@Param("mappings") List<ElementPlanMapping> mappings);
    
    /**
     * 批量删除映射关系
     * @param mappingIds 映射关系ID列表
     * @param updatedBy 更新人
     * @return 删除数量
     */
    Integer batchDelete(@Param("mappingIds") List<String> mappingIds, @Param("updatedBy") String updatedBy);
    
    /**
     * 根据工作包ID删除所有映射关系
     * @param workPackageId 工作包ID
     * @param updatedBy 更新人
     * @return 删除数量
     */
    Integer deleteByWorkPackageId(@Param("workPackageId") String workPackageId, @Param("updatedBy") String updatedBy);
    
    /**
     * 根据计划ID删除映射关系
     * @param planId 计划ID
     * @param updatedBy 更新人
     * @return 删除数量
     */
    Integer deleteByBlindPlatePlanId(@Param("planId") String planId, @Param("updatedBy") String updatedBy);
}