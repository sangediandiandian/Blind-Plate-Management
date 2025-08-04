package com.blindplate.service.service;

import com.blindplate.service.dto.*;
import com.blindplate.common.response.Result;

import java.util.List;

/**
 * 作业管控服务接口
 */
public interface OperationControlService {
    
    /**
     * 创建验收管控模板
     * 
     * @param request 创建请求
     * @return 创建的模板信息
     */
    Result<InspectionTemplateDTO> createInspectionTemplate(CreateInspectionTemplateRequest request);
    
    /**
     * 配置验收管控模板
     * 
     * @param template 模板信息
     * @return 配置结果
     */
    Result<Void> configureInspectionTemplate(InspectionTemplateDTO template);
    
    /**
     * 更新验收管控模板
     * 
     * @param templateId 模板ID
     * @param template 更新的模板信息
     * @return 更新结果
     */
    Result<InspectionTemplateDTO> updateInspectionTemplate(String templateId, InspectionTemplateDTO template);
    
    /**
     * 删除验收管控模板
     * 
     * @param templateId 模板ID
     * @return 删除结果
     */
    Result<Void> deleteInspectionTemplate(String templateId);
    
    /**
     * 根据ID查询验收管控模板
     * 
     * @param templateId 模板ID
     * @return 模板信息
     */
    Result<InspectionTemplateDTO> getInspectionTemplate(String templateId);
    
    /**
     * 查询验收管控模板列表
     * 
     * @param request 查询请求
     * @return 模板列表
     */
    Result<List<InspectionTemplateDTO>> getInspectionTemplates(InspectionTemplateQueryRequest request);
    
    /**
     * 根据组织ID查询验收管控模板
     * 
     * @param organizationId 组织ID
     * @return 模板列表
     */
    Result<List<InspectionTemplateDTO>> getInspectionTemplatesByOrganization(String organizationId);
    
    /**
     * 启用验收管控模板
     * 
     * @param templateId 模板ID
     * @return 操作结果
     */
    Result<Void> enableInspectionTemplate(String templateId);
    
    /**
     * 停用验收管控模板
     * 
     * @param templateId 模板ID
     * @return 操作结果
     */
    Result<Void> disableInspectionTemplate(String templateId);
    
    /**
     * 复制验收管控模板
     * 
     * @param templateId 源模板ID
     * @param newName 新模板名称
     * @return 新模板信息
     */
    Result<InspectionTemplateDTO> copyInspectionTemplate(String templateId, String newName);
    
    /**
     * 验证模板配置
     * 
     * @param template 模板信息
     * @return 验证结果
     */
    Result<Void> validateInspectionTemplate(InspectionTemplateDTO template);
    
    // ==================== 人员指派管理 ====================
    
    /**
     * 创建工作组
     * 
     * @param request 创建请求
     * @return 创建的工作组信息
     */
    Result<WorkGroupDTO> createWorkGroup(CreateWorkGroupRequest request);
    
    /**
     * 更新工作组
     * 
     * @param workGroupId 工作组ID
     * @param workGroup 工作组信息
     * @return 更新结果
     */
    Result<WorkGroupDTO> updateWorkGroup(String workGroupId, WorkGroupDTO workGroup);
    
    /**
     * 删除工作组
     * 
     * @param workGroupId 工作组ID
     * @return 删除结果
     */
    Result<Void> deleteWorkGroup(String workGroupId);
    
    /**
     * 根据ID查询工作组
     * 
     * @param workGroupId 工作组ID
     * @return 工作组信息
     */
    Result<WorkGroupDTO> getWorkGroup(String workGroupId);
    
    /**
     * 查询工作组列表
     * 
     * @param request 查询请求
     * @return 工作组列表
     */
    Result<List<WorkGroupDTO>> getWorkGroups(WorkGroupQueryRequest request);
    
    /**
     * 添加工作组成员
     * 
     * @param workGroupId 工作组ID
     * @param userIds 用户ID列表
     * @return 操作结果
     */
    Result<Void> addWorkGroupMembers(String workGroupId, List<String> userIds);
    
    /**
     * 移除工作组成员
     * 
     * @param workGroupId 工作组ID
     * @param userIds 用户ID列表
     * @return 操作结果
     */
    Result<Void> removeWorkGroupMembers(String workGroupId, List<String> userIds);
    
    /**
     * 指派作业人员
     * 
     * @param request 指派请求
     * @return 指派结果
     */
    Result<List<PersonnelAssignmentDTO>> assignPersonnel(PersonnelAssignmentRequest request);
    
    /**
     * 取消人员指派
     * 
     * @param assignmentId 指派ID
     * @return 操作结果
     */
    Result<Void> cancelPersonnelAssignment(String assignmentId);
    
    /**
     * 批量取消人员指派
     * 
     * @param assignmentIds 指派ID列表
     * @return 操作结果
     */
    Result<Void> batchCancelPersonnelAssignment(List<String> assignmentIds);
    
    /**
     * 查询人员指派列表
     * 
     * @param request 查询请求
     * @return 指派列表
     */
    Result<List<PersonnelAssignmentDTO>> getPersonnelAssignments(PersonnelAssignmentQueryRequest request);
    
    /**
     * 根据盲板计划ID查询人员指派
     * 
     * @param blindPlatePlanId 盲板计划ID
     * @return 指派列表
     */
    Result<List<PersonnelAssignmentDTO>> getPersonnelAssignmentsByPlan(String blindPlatePlanId);
    
    /**
     * 根据工作包ID查询人员指派
     * 
     * @param workPackageId 工作包ID
     * @return 指派列表
     */
    Result<List<PersonnelAssignmentDTO>> getPersonnelAssignmentsByWorkPackage(String workPackageId);
    
    /**
     * 查询用户的人员资质
     * 
     * @param userId 用户ID
     * @return 资质列表
     */
    Result<List<PersonnelQualificationDTO>> getUserQualifications(String userId);
    
    /**
     * 查询人员资质列表
     * 
     * @param request 查询请求
     * @return 资质列表
     */
    Result<List<PersonnelQualificationDTO>> getPersonnelQualifications(PersonnelQualificationQueryRequest request);
    
    /**
     * 验证人员资质
     * 
     * @param userId 用户ID
     * @param qualificationType 资质类型
     * @param specialty 专业类别
     * @param workType 作业类型
     * @return 验证结果
     */
    Result<Boolean> validatePersonnelQualification(String userId, String qualificationType, String specialty, String workType);
    
    /**
     * 查询即将过期的资质
     * 
     * @param days 天数（多少天内过期）
     * @return 资质列表
     */
    Result<List<PersonnelQualificationDTO>> getExpiringSoonQualifications(int days);
    
    /**
     * 接受人员指派
     * 
     * @param assignmentId 指派ID
     * @return 操作结果
     */
    Result<Void> acceptPersonnelAssignment(String assignmentId);
    
    /**
     * 拒绝人员指派
     * 
     * @param assignmentId 指派ID
     * @param reason 拒绝原因
     * @return 操作结果
     */
    Result<Void> rejectPersonnelAssignment(String assignmentId, String reason);
    
    /**
     * 完成人员指派
     * 
     * @param assignmentId 指派ID
     * @return 操作结果
     */
    Result<Void> completePersonnelAssignment(String assignmentId);
    
    // ==================== 现场验收和电子签名 ====================
    
    /**
     * 提交现场验收记录
     * 
     * @param request 验收请求
     * @return 验收记录
     */
    Result<InspectionRecordDTO> submitInspection(SubmitInspectionRequest request);
    
    /**
     * 根据ID查询验收记录
     * 
     * @param inspectionRecordId 验收记录ID
     * @return 验收记录
     */
    Result<InspectionRecordDTO> getInspectionRecord(String inspectionRecordId);
    
    /**
     * 根据盲板计划ID查询验收记录列表
     * 
     * @param blindPlatePlanId 盲板计划ID
     * @return 验收记录列表
     */
    Result<List<InspectionRecordDTO>> getInspectionRecordsByPlan(String blindPlatePlanId);
    
    /**
     * 根据工作包ID查询验收记录列表
     * 
     * @param workPackageId 工作包ID
     * @return 验收记录列表
     */
    Result<List<InspectionRecordDTO>> getInspectionRecordsByWorkPackage(String workPackageId);
    
    /**
     * 根据验收人员ID查询验收记录列表
     * 
     * @param inspectorUserId 验收人员ID
     * @return 验收记录列表
     */
    Result<List<InspectionRecordDTO>> getInspectionRecordsByInspector(String inspectorUserId);
    
    /**
     * 验证电子签名
     * 
     * @param signatureData 签名数据
     * @param userId 用户ID
     * @param deviceInfo 设备信息
     * @return 验证结果
     */
    Result<Boolean> validateElectronicSignature(String signatureData, String userId, String deviceInfo);
    
    /**
     * 更新验收记录状态
     * 
     * @param inspectionRecordId 验收记录ID
     * @param status 新状态
     * @return 操作结果
     */
    Result<Void> updateInspectionRecordStatus(String inspectionRecordId, String status);
    
    /**
     * 删除验收记录
     * 
     * @param inspectionRecordId 验收记录ID
     * @return 操作结果
     */
    Result<Void> deleteInspectionRecord(String inspectionRecordId);
    
    /**
     * 根据二维码查询验收记录
     * 
     * @param qrCode 二维码
     * @return 验收记录
     */
    Result<InspectionRecordDTO> getInspectionRecordByQrCode(String qrCode);
    
    /**
     * 添加照片标注
     * 
     * @param photoId 照片ID
     * @param annotation 标注信息
     * @return 标注结果
     */
    Result<PhotoAnnotationDTO> addPhotoAnnotation(String photoId, PhotoAnnotationDTO annotation);
    
    /**
     * 更新照片标注
     * 
     * @param annotationId 标注ID
     * @param annotation 标注信息
     * @return 更新结果
     */
    Result<PhotoAnnotationDTO> updatePhotoAnnotation(String annotationId, PhotoAnnotationDTO annotation);
    
    /**
     * 删除照片标注
     * 
     * @param annotationId 标注ID
     * @return 删除结果
     */
    Result<Void> deletePhotoAnnotation(String annotationId);
    
    /**
     * 根据照片ID查询标注列表
     * 
     * @param photoId 照片ID
     * @return 标注列表
     */
    Result<List<PhotoAnnotationDTO>> getPhotoAnnotations(String photoId);
}