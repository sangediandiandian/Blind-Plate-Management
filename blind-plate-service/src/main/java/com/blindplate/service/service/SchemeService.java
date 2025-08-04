package com.blindplate.service.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blindplate.service.dto.*;

import java.util.List;
import java.util.Map;

/**
 * 方案编制服务接口
 * 处理盲板抽堵方案的编制和工作包管理功能
 */
public interface SchemeService {
    
    // ==================== 工作包管理 ====================
    
    /**
     * 分页查询工作包
     * @param request 查询请求
     * @return 分页结果
     */
    IPage<WorkPackageDTO> getWorkPackages(WorkPackageQueryRequest request);
    
    /**
     * 根据ID获取工作包详情
     * @param id 工作包ID
     * @return 工作包详情
     */
    WorkPackageDTO getWorkPackageById(String id);
    
    /**
     * 创建工作包
     * @param request 创建请求
     * @return 创建的工作包
     */
    WorkPackageDTO createWorkPackage(CreateWorkPackageRequest request);
    
    /**
     * 更新工作包
     * @param id 工作包ID
     * @param workPackageDTO 更新的工作包信息
     * @return 更新后的工作包
     */
    WorkPackageDTO updateWorkPackage(String id, WorkPackageDTO workPackageDTO);
    
    /**
     * 删除工作包
     * @param id 工作包ID
     */
    void deleteWorkPackage(String id);
    
    /**
     * 批量删除工作包
     * @param ids 工作包ID列表
     */
    void batchDeleteWorkPackages(List<String> ids);
    
    /**
     * 复制工作包
     * @param id 源工作包ID
     * @param newName 新工作包名称
     * @return 复制的工作包
     */
    WorkPackageDTO copyWorkPackage(String id, String newName);
    
    /**
     * 提交工作包审批
     * @param id 工作包ID
     * @return 提交结果
     */
    Boolean submitWorkPackageForApproval(String id);
    
    /**
     * 审批工作包
     * @param id 工作包ID
     * @param approved 是否审批通过
     * @param approvalComments 审批意见
     * @return 审批结果
     */
    Boolean approveWorkPackage(String id, Boolean approved, String approvalComments);
    
    /**
     * 启动工作包
     * @param id 工作包ID
     * @return 启动结果
     */
    Boolean startWorkPackage(String id);
    
    /**
     * 完成工作包
     * @param id 工作包ID
     * @return 完成结果
     */
    Boolean completeWorkPackage(String id);
    
    /**
     * 取消工作包
     * @param id 工作包ID
     * @param cancelReason 取消原因
     * @return 取消结果
     */
    Boolean cancelWorkPackage(String id, String cancelReason);
    
    /**
     * 根据组织ID获取工作包列表
     * @param organizationId 组织ID
     * @return 工作包列表
     */
    List<WorkPackageDTO> getWorkPackagesByOrganizationId(String organizationId);
    
    /**
     * 根据负责人ID获取工作包列表
     * @param responsiblePersonId 负责人ID
     * @return 工作包列表
     */
    List<WorkPackageDTO> getWorkPackagesByResponsiblePersonId(String responsiblePersonId);
    
    /**
     * 根据流程图ID获取工作包列表
     * @param diagramId 流程图ID
     * @return 工作包列表
     */
    List<WorkPackageDTO> getWorkPackagesByDiagramId(String diagramId);
    
    /**
     * 获取工作包编号
     * @param packageType 工作包类型
     * @param organizationId 组织ID
     * @return 工作包编号
     */
    String generateWorkPackageNo(String packageType, String organizationId);
    
    // ==================== 工作包模板管理 ====================
    
    /**
     * 分页查询工作包模板
     * @param request 查询请求
     * @return 分页结果
     */
    IPage<WorkPackageTemplateDTO> getWorkPackageTemplates(WorkPackageQueryRequest request);
    
    /**
     * 根据ID获取工作包模板详情
     * @param id 模板ID
     * @return 模板详情
     */
    WorkPackageTemplateDTO getWorkPackageTemplateById(String id);
    
    /**
     * 创建工作包模板
     * @param templateDTO 模板信息
     * @return 创建的模板
     */
    WorkPackageTemplateDTO createWorkPackageTemplate(WorkPackageTemplateDTO templateDTO);
    
    /**
     * 更新工作包模板
     * @param id 模板ID
     * @param templateDTO 更新的模板信息
     * @return 更新后的模板
     */
    WorkPackageTemplateDTO updateWorkPackageTemplate(String id, WorkPackageTemplateDTO templateDTO);
    
    /**
     * 删除工作包模板
     * @param id 模板ID
     */
    void deleteWorkPackageTemplate(String id);
    
    /**
     * 启用/禁用工作包模板
     * @param id 模板ID
     * @param enabled 是否启用
     * @return 操作结果
     */
    Boolean toggleWorkPackageTemplate(String id, Boolean enabled);
    
    /**
     * 根据组织ID和类型获取可用模板列表
     * @param organizationId 组织ID
     * @param templateType 模板类型（可选）
     * @return 可用模板列表
     */
    List<WorkPackageTemplateDTO> getAvailableTemplates(String organizationId, String templateType);
    
    /**
     * 根据模板创建工作包
     * @param templateId 模板ID
     * @param request 创建请求
     * @return 创建的工作包
     */
    WorkPackageDTO createWorkPackageFromTemplate(String templateId, CreateWorkPackageRequest request);
    
    /**
     * 获取最受欢迎的模板列表
     * @param organizationId 组织ID
     * @param limit 限制数量
     * @return 模板列表
     */
    List<WorkPackageTemplateDTO> getPopularTemplates(String organizationId, Integer limit);
    
    /**
     * 生成模板编号
     * @param templateType 模板类型
     * @param organizationId 组织ID
     * @return 模板编号
     */
    String generateTemplateNo(String templateType, String organizationId);
    
    // ==================== 统计和查询功能 ====================
    
    /**
     * 统计各状态的工作包数量
     * @param organizationId 组织ID
     * @return 状态统计结果
     */
    List<Map<String, Object>> countWorkPackagesByStatus(String organizationId);
    
    /**
     * 统计各类型的工作包数量
     * @param organizationId 组织ID
     * @return 类型统计结果
     */
    List<Map<String, Object>> countWorkPackagesByType(String organizationId);
    
    /**
     * 获取待审批的工作包列表
     * @param organizationId 组织ID
     * @return 待审批工作包列表
     */
    List<WorkPackageDTO> getPendingApprovalWorkPackages(String organizationId);
    
    /**
     * 获取进行中的工作包列表
     * @param organizationId 组织ID
     * @return 进行中工作包列表
     */
    List<WorkPackageDTO> getInProgressWorkPackages(String organizationId);
    
    /**
     * 获取超期未完成的工作包列表
     * @param organizationId 组织ID
     * @return 超期工作包列表
     */
    List<WorkPackageDTO> getOverdueWorkPackages(String organizationId);
    
    /**
     * 获取工作包进度统计
     * @param organizationId 组织ID
     * @return 进度统计结果
     */
    Map<String, Object> getWorkPackageProgressStatistics(String organizationId);
    
    /**
     * 获取工作包趋势数据
     * @param organizationId 组织ID
     * @param days 统计天数
     * @return 趋势数据
     */
    List<Map<String, Object>> getWorkPackageTrend(String organizationId, Integer days);
    
    // ==================== 盲板计划自动生成功能 ====================
    
    /**
     * 从流程图自动生成盲板计划
     * @param request 生成请求
     * @return 生成的盲板计划列表
     */
    List<BlindPlatePlanDTO> generateBlindPlatePlansFromDiagram(BlindPlatePlanGenerationRequest request);
    
    /**
     * 获取工作包的盲板计划列表
     * @param workPackageId 工作包ID
     * @return 盲板计划列表
     */
    List<BlindPlatePlanDTO> getBlindPlatePlansByWorkPackageId(String workPackageId);
    
    /**
     * 根据ID获取盲板计划详情
     * @param planId 计划ID
     * @return 盲板计划详情
     */
    BlindPlatePlanDTO getBlindPlatePlanById(String planId);
    
    /**
     * 创建盲板计划
     * @param planDTO 盲板计划信息
     * @return 创建的盲板计划
     */
    BlindPlatePlanDTO createBlindPlatePlan(BlindPlatePlanDTO planDTO);
    
    /**
     * 更新盲板计划
     * @param planId 计划ID
     * @param planDTO 更新的盲板计划信息
     * @return 更新后的盲板计划
     */
    BlindPlatePlanDTO updateBlindPlatePlan(String planId, BlindPlatePlanDTO planDTO);
    
    /**
     * 删除盲板计划
     * @param planId 计划ID
     */
    void deleteBlindPlatePlan(String planId);
    
    /**
     * 批量编辑盲板计划
     * @param request 批量编辑请求
     * @return 操作结果
     */
    Boolean batchEditBlindPlatePlans(BlindPlatePlanBatchEditRequest request);
    
    /**
     * 创建图元与计划的映射关系
     * @param elementId 图元ID
     * @param planId 计划ID
     * @param mappingType 映射类型
     * @return 映射关系
     */
    ElementPlanMappingDTO createElementPlanMapping(String elementId, String planId, String mappingType);
    
    /**
     * 更新图元与计划的映射关系
     * @param mappingId 映射关系ID
     * @param mappingDTO 更新的映射信息
     * @return 更新后的映射关系
     */
    ElementPlanMappingDTO updateElementPlanMapping(String mappingId, ElementPlanMappingDTO mappingDTO);
    
    /**
     * 删除图元与计划的映射关系
     * @param mappingId 映射关系ID
     */
    void deleteElementPlanMapping(String mappingId);
    
    /**
     * 获取工作包的图元计划映射关系列表
     * @param workPackageId 工作包ID
     * @return 映射关系列表
     */
    List<ElementPlanMappingDTO> getElementPlanMappingsByWorkPackageId(String workPackageId);
    
    /**
     * 根据图元ID获取关联的计划列表
     * @param elementId 图元ID
     * @return 关联的计划列表
     */
    List<BlindPlatePlanDTO> getBlindPlatePlansByElementId(String elementId);
    
    /**
     * 根据计划ID获取关联的图元信息
     * @param planId 计划ID
     * @return 关联的图元信息
     */
    DiagramElementDTO getDiagramElementByPlanId(String planId);
    
    /**
     * 为盲板计划生成二维码
     * @param planId 计划ID
     * @return 二维码内容
     */
    String generateQRCodeForBlindPlatePlan(String planId);
    
    /**
     * 批量为盲板计划生成二维码
     * @param planIds 计划ID列表
     * @return 二维码内容映射
     */
    Map<String, String> batchGenerateQRCodesForBlindPlatePlans(List<String> planIds);
}