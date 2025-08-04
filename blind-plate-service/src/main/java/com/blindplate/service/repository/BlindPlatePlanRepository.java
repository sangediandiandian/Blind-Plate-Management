package com.blindplate.service.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blindplate.service.entity.BlindPlatePlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 盲板计划数据访问接口
 */
@Mapper
public interface BlindPlatePlanRepository extends BaseMapper<BlindPlatePlan> {
    
    /**
     * 根据工作包ID查询盲板计划列表
     * @param workPackageId 工作包ID
     * @return 盲板计划列表
     */
    List<BlindPlatePlan> selectByWorkPackageId(@Param("workPackageId") String workPackageId);
    
    /**
     * 根据图元ID查询关联的盲板计划列表
     * @param elementId 图元ID
     * @return 盲板计划列表
     */
    List<BlindPlatePlan> selectByDiagramElementId(@Param("elementId") String elementId);
    
    /**
     * 根据法兰副点位ID查询盲板计划列表
     * @param flangePointId 法兰副点位ID
     * @return 盲板计划列表
     */
    List<BlindPlatePlan> selectByFlangePointId(@Param("flangePointId") String flangePointId);
    
    /**
     * 查询工作包下指定状态的盲板计划数量
     * @param workPackageId 工作包ID
     * @param status 状态
     * @return 计划数量
     */
    Long countByWorkPackageIdAndStatus(@Param("workPackageId") String workPackageId, @Param("status") String status);
    
    /**
     * 批量更新盲板计划状态
     * @param planIds 计划ID列表
     * @param status 新状态
     * @param updatedBy 更新人
     * @return 更新数量
     */
    Integer batchUpdateStatus(@Param("planIds") List<String> planIds, @Param("status") String status, @Param("updatedBy") String updatedBy);
    
    /**
     * 批量删除盲板计划
     * @param planIds 计划ID列表
     * @param updatedBy 更新人
     * @return 删除数量
     */
    Integer batchDelete(@Param("planIds") List<String> planIds, @Param("updatedBy") String updatedBy);
    
    /**
     * 生成计划编号
     * @param workPackageId 工作包ID
     * @param operationType 操作类型
     * @return 计划编号
     */
    String generatePlanNo(@Param("workPackageId") String workPackageId, @Param("operationType") String operationType);
    
    /**
     * 检查图元是否已关联计划
     * @param elementId 图元ID
     * @param workPackageId 工作包ID
     * @return 是否已关联
     */
    Boolean existsByElementIdAndWorkPackageId(@Param("elementId") String elementId, @Param("workPackageId") String workPackageId);
}