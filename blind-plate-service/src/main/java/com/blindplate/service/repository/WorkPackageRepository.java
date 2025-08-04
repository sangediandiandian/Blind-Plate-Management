package com.blindplate.service.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blindplate.service.dto.WorkPackageQueryRequest;
import com.blindplate.service.entity.WorkPackage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 工作包数据访问接口
 */
@Mapper
public interface WorkPackageRepository extends BaseMapper<WorkPackage> {
    
    /**
     * 分页查询工作包（带关联信息）
     * @param page 分页参数
     * @param request 查询条件
     * @return 分页结果
     */
    IPage<WorkPackage> selectWorkPackagesWithDetails(Page<WorkPackage> page, @Param("request") WorkPackageQueryRequest request);
    
    /**
     * 根据组织ID查询工作包列表
     * @param organizationId 组织ID
     * @return 工作包列表
     */
    List<WorkPackage> selectByOrganizationId(@Param("organizationId") String organizationId);
    
    /**
     * 根据负责人ID查询工作包列表
     * @param responsiblePersonId 负责人ID
     * @return 工作包列表
     */
    List<WorkPackage> selectByResponsiblePersonId(@Param("responsiblePersonId") String responsiblePersonId);
    
    /**
     * 根据流程图ID查询工作包列表
     * @param diagramId 流程图ID
     * @return 工作包列表
     */
    List<WorkPackage> selectByDiagramId(@Param("diagramId") String diagramId);
    
    /**
     * 根据模板ID查询工作包列表
     * @param templateId 模板ID
     * @return 工作包列表
     */
    List<WorkPackage> selectByTemplateId(@Param("templateId") String templateId);
    
    /**
     * 统计各状态的工作包数量
     * @param organizationId 组织ID
     * @return 状态统计结果
     */
    List<Map<String, Object>> countWorkPackagesByStatus(@Param("organizationId") String organizationId);
    
    /**
     * 统计各类型的工作包数量
     * @param organizationId 组织ID
     * @return 类型统计结果
     */
    List<Map<String, Object>> countWorkPackagesByType(@Param("organizationId") String organizationId);
    
    /**
     * 获取待审批的工作包列表
     * @param organizationId 组织ID
     * @return 待审批工作包列表
     */
    List<WorkPackage> selectPendingApprovalWorkPackages(@Param("organizationId") String organizationId);
    
    /**
     * 获取进行中的工作包列表
     * @param organizationId 组织ID
     * @return 进行中工作包列表
     */
    List<WorkPackage> selectInProgressWorkPackages(@Param("organizationId") String organizationId);
    
    /**
     * 获取超期未完成的工作包列表
     * @param organizationId 组织ID
     * @return 超期工作包列表
     */
    List<WorkPackage> selectOverdueWorkPackages(@Param("organizationId") String organizationId);
    
    /**
     * 根据工作包编号查询工作包
     * @param packageNo 工作包编号
     * @return 工作包
     */
    WorkPackage selectByPackageNo(@Param("packageNo") String packageNo);
    
    /**
     * 生成工作包编号
     * @param packageType 工作包类型
     * @param organizationId 组织ID
     * @return 工作包编号
     */
    String generatePackageNo(@Param("packageType") String packageType, @Param("organizationId") String organizationId);
}