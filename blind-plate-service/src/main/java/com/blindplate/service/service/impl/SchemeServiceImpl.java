package com.blindplate.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blindplate.common.exception.BusinessException;
import com.blindplate.service.dto.*;
import com.blindplate.service.entity.*;
import com.blindplate.service.repository.*;
import com.blindplate.service.service.SchemeService;
import com.blindplate.service.service.QRCodeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 方案编制服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SchemeServiceImpl implements SchemeService {
    
    private final WorkPackageRepository workPackageRepository;
    private final WorkPackageTemplateRepository workPackageTemplateRepository;
    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final DiagramRepository diagramRepository;
    private final BlindPlateLedgerRepository blindPlateLedgerRepository;
    private final BlindPlatePlanRepository blindPlatePlanRepository;
    private final ElementPlanMappingRepository elementPlanMappingRepository;
    private final DiagramElementRepository diagramElementRepository;
    private final FlangePointRepository flangePointRepository;
    private final QRCodeService qrCodeService;
    
    // ==================== 工作包管理 ====================
    
    @Override
    public IPage<WorkPackageDTO> getWorkPackages(WorkPackageQueryRequest request) {
        Page<WorkPackage> page = new Page<>(request.getPageNum(), request.getPageSize());
        IPage<WorkPackage> workPackagePage = workPackageRepository.selectWorkPackagesWithDetails(page, request);
        
        return workPackagePage.convert(this::convertToWorkPackageDTO);
    }
    
    @Override
    public WorkPackageDTO getWorkPackageById(String id) {
        WorkPackage workPackage = workPackageRepository.selectById(id);
        if (workPackage == null) {
            throw new BusinessException("工作包不存在");
        }
        
        WorkPackageDTO dto = convertToWorkPackageDTO(workPackage);
        
        // 加载关联的盲板计划
        List<BlindPlateLedger> blindPlatePlans = blindPlateLedgerRepository.selectList(
            new LambdaQueryWrapper<BlindPlateLedger>()
                .eq(BlindPlateLedger::getWorkPackageId, id)
        );
        
        if (!CollectionUtils.isEmpty(blindPlatePlans)) {
            List<BlindPlateLedgerDTO> planDTOs = blindPlatePlans.stream()
                .map(this::convertToBlindPlateLedgerDTO)
                .collect(Collectors.toList());
            dto.setBlindPlatePlans(planDTOs);
            
            // 计算进度
            long completedCount = blindPlatePlans.stream()
                .filter(plan -> "COMPLETED".equals(plan.getOperationStatus()))
                .count();
            dto.setBlindPlatePlanCount(blindPlatePlans.size());
            dto.setCompletedPlanCount((int) completedCount);
            dto.setProgressPercentage(blindPlatePlans.size() > 0 ? 
                (double) completedCount / blindPlatePlans.size() * 100 : 0.0);
        }
        
        return dto;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkPackageDTO createWorkPackage(CreateWorkPackageRequest request) {
        // 验证组织是否存在
        Organization organization = organizationRepository.selectById(request.getOrganizationId());
        if (organization == null) {
            throw new BusinessException("所属组织不存在");
        }
        
        // 验证负责人是否存在
        User responsiblePerson = userRepository.selectById(request.getResponsiblePersonId());
        if (responsiblePerson == null) {
            throw new BusinessException("负责人不存在");
        }
        
        // 验证流程图是否存在（如果指定了）
        if (StringUtils.hasText(request.getDiagramId())) {
            Diagram diagram = diagramRepository.selectById(request.getDiagramId());
            if (diagram == null) {
                throw new BusinessException("关联的流程图不存在");
            }
        }
        
        // 创建工作包
        WorkPackage workPackage = new WorkPackage();
        BeanUtils.copyProperties(request, workPackage);
        
        // 生成工作包编号
        String packageNo = generateWorkPackageNo(request.getPackageType(), request.getOrganizationId());
        workPackage.setPackageNo(packageNo);
        workPackage.setResponsiblePersonName(responsiblePerson.getRealName());
        workPackage.setStatus("DRAFT");
        workPackage.setApprovalStatus("PENDING");
        
        // 如果基于模板创建，应用模板设置
        if (StringUtils.hasText(request.getTemplateId())) {
            applyTemplateToWorkPackage(workPackage, request.getTemplateId());
        }
        
        workPackageRepository.insert(workPackage);
        
        log.info("创建工作包成功，ID: {}, 编号: {}", workPackage.getId(), workPackage.getPackageNo());
        
        return convertToWorkPackageDTO(workPackage);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkPackageDTO updateWorkPackage(String id, WorkPackageDTO workPackageDTO) {
        WorkPackage existingWorkPackage = workPackageRepository.selectById(id);
        if (existingWorkPackage == null) {
            throw new BusinessException("工作包不存在");
        }
        
        // 检查工作包状态，已审批或进行中的工作包不能修改基本信息
        if ("APPROVED".equals(existingWorkPackage.getStatus()) || 
            "IN_PROGRESS".equals(existingWorkPackage.getStatus())) {
            throw new BusinessException("已审批或进行中的工作包不能修改");
        }
        
        WorkPackage workPackage = new WorkPackage();
        BeanUtils.copyProperties(workPackageDTO, workPackage);
        workPackage.setId(id);
        
        // 如果更换了负责人，更新负责人姓名
        if (!Objects.equals(existingWorkPackage.getResponsiblePersonId(), workPackage.getResponsiblePersonId())) {
            User responsiblePerson = userRepository.selectById(workPackage.getResponsiblePersonId());
            if (responsiblePerson == null) {
                throw new BusinessException("负责人不存在");
            }
            workPackage.setResponsiblePersonName(responsiblePerson.getRealName());
        }
        
        workPackageRepository.updateById(workPackage);
        
        log.info("更新工作包成功，ID: {}", id);
        
        return convertToWorkPackageDTO(workPackage);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteWorkPackage(String id) {
        WorkPackage workPackage = workPackageRepository.selectById(id);
        if (workPackage == null) {
            throw new BusinessException("工作包不存在");
        }
        
        // 检查工作包状态，只有草稿状态的工作包可以删除
        if (!"DRAFT".equals(workPackage.getStatus())) {
            throw new BusinessException("只有草稿状态的工作包可以删除");
        }
        
        // 检查是否有关联的盲板计划
        long planCount = blindPlateLedgerRepository.selectCount(
            new LambdaQueryWrapper<BlindPlateLedger>()
                .eq(BlindPlateLedger::getWorkPackageId, id)
        );
        
        if (planCount > 0) {
            throw new BusinessException("工作包下存在盲板计划，不能删除");
        }
        
        workPackageRepository.deleteById(id);
        
        log.info("删除工作包成功，ID: {}", id);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteWorkPackages(List<String> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return;
        }
        
        for (String id : ids) {
            deleteWorkPackage(id);
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkPackageDTO copyWorkPackage(String id, String newName) {
        WorkPackage sourceWorkPackage = workPackageRepository.selectById(id);
        if (sourceWorkPackage == null) {
            throw new BusinessException("源工作包不存在");
        }
        
        WorkPackage newWorkPackage = new WorkPackage();
        BeanUtils.copyProperties(sourceWorkPackage, newWorkPackage);
        newWorkPackage.setId(null);
        newWorkPackage.setName(newName);
        newWorkPackage.setPackageNo(generateWorkPackageNo(sourceWorkPackage.getPackageType(), 
            sourceWorkPackage.getOrganizationId()));
        newWorkPackage.setStatus("DRAFT");
        newWorkPackage.setApprovalStatus("PENDING");
        newWorkPackage.setActualStartTime(null);
        newWorkPackage.setActualEndTime(null);
        newWorkPackage.setCreatedAt(null);
        newWorkPackage.setUpdatedAt(null);
        
        workPackageRepository.insert(newWorkPackage);
        
        log.info("复制工作包成功，源ID: {}, 新ID: {}", id, newWorkPackage.getId());
        
        return convertToWorkPackageDTO(newWorkPackage);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean submitWorkPackageForApproval(String id) {
        WorkPackage workPackage = workPackageRepository.selectById(id);
        if (workPackage == null) {
            throw new BusinessException("工作包不存在");
        }
        
        if (!"DRAFT".equals(workPackage.getStatus())) {
            throw new BusinessException("只有草稿状态的工作包可以提交审批");
        }
        
        workPackage.setStatus("SUBMITTED");
        workPackage.setApprovalStatus("PENDING");
        workPackageRepository.updateById(workPackage);
        
        log.info("提交工作包审批成功，ID: {}", id);
        
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean approveWorkPackage(String id, Boolean approved, String approvalComments) {
        WorkPackage workPackage = workPackageRepository.selectById(id);
        if (workPackage == null) {
            throw new BusinessException("工作包不存在");
        }
        
        if (!"SUBMITTED".equals(workPackage.getStatus())) {
            throw new BusinessException("只有已提交的工作包可以审批");
        }
        
        if (approved) {
            workPackage.setStatus("APPROVED");
            workPackage.setApprovalStatus("APPROVED");
        } else {
            workPackage.setStatus("DRAFT");
            workPackage.setApprovalStatus("REJECTED");
        }
        
        workPackage.setRemarks(approvalComments);
        workPackageRepository.updateById(workPackage);
        
        log.info("审批工作包成功，ID: {}, 结果: {}", id, approved ? "通过" : "驳回");
        
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean startWorkPackage(String id) {
        WorkPackage workPackage = workPackageRepository.selectById(id);
        if (workPackage == null) {
            throw new BusinessException("工作包不存在");
        }
        
        if (!"APPROVED".equals(workPackage.getStatus())) {
            throw new BusinessException("只有已审批的工作包可以启动");
        }
        
        workPackage.setStatus("IN_PROGRESS");
        workPackage.setActualStartTime(LocalDateTime.now());
        workPackageRepository.updateById(workPackage);
        
        log.info("启动工作包成功，ID: {}", id);
        
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean completeWorkPackage(String id) {
        WorkPackage workPackage = workPackageRepository.selectById(id);
        if (workPackage == null) {
            throw new BusinessException("工作包不存在");
        }
        
        if (!"IN_PROGRESS".equals(workPackage.getStatus())) {
            throw new BusinessException("只有进行中的工作包可以完成");
        }
        
        // 检查所有盲板计划是否都已完成
        long totalPlans = blindPlateLedgerRepository.selectCount(
            new LambdaQueryWrapper<BlindPlateLedger>()
                .eq(BlindPlateLedger::getWorkPackageId, id)
        );
        
        long completedPlans = blindPlateLedgerRepository.selectCount(
            new LambdaQueryWrapper<BlindPlateLedger>()
                .eq(BlindPlateLedger::getWorkPackageId, id)
                .eq(BlindPlateLedger::getOperationStatus, "COMPLETED")
        );
        
        if (totalPlans > 0 && completedPlans < totalPlans) {
            throw new BusinessException("工作包下还有未完成的盲板计划，不能完成工作包");
        }
        
        workPackage.setStatus("COMPLETED");
        workPackage.setActualEndTime(LocalDateTime.now());
        workPackageRepository.updateById(workPackage);
        
        log.info("完成工作包成功，ID: {}", id);
        
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean cancelWorkPackage(String id, String cancelReason) {
        WorkPackage workPackage = workPackageRepository.selectById(id);
        if (workPackage == null) {
            throw new BusinessException("工作包不存在");
        }
        
        if ("COMPLETED".equals(workPackage.getStatus()) || "CANCELLED".equals(workPackage.getStatus())) {
            throw new BusinessException("已完成或已取消的工作包不能取消");
        }
        
        workPackage.setStatus("CANCELLED");
        workPackage.setRemarks(cancelReason);
        workPackageRepository.updateById(workPackage);
        
        log.info("取消工作包成功，ID: {}, 原因: {}", id, cancelReason);
        
        return true;
    }
    
    @Override
    public List<WorkPackageDTO> getWorkPackagesByOrganizationId(String organizationId) {
        List<WorkPackage> workPackages = workPackageRepository.selectByOrganizationId(organizationId);
        return workPackages.stream()
            .map(this::convertToWorkPackageDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<WorkPackageDTO> getWorkPackagesByResponsiblePersonId(String responsiblePersonId) {
        List<WorkPackage> workPackages = workPackageRepository.selectByResponsiblePersonId(responsiblePersonId);
        return workPackages.stream()
            .map(this::convertToWorkPackageDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<WorkPackageDTO> getWorkPackagesByDiagramId(String diagramId) {
        List<WorkPackage> workPackages = workPackageRepository.selectByDiagramId(diagramId);
        return workPackages.stream()
            .map(this::convertToWorkPackageDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    public String generateWorkPackageNo(String packageType, String organizationId) {
        return workPackageRepository.generatePackageNo(packageType, organizationId);
    }
    
    // ==================== 工作包模板管理 ====================
    
    @Override
    public IPage<WorkPackageTemplateDTO> getWorkPackageTemplates(WorkPackageQueryRequest request) {
        Page<WorkPackageTemplate> page = new Page<>(request.getPageNum(), request.getPageSize());
        IPage<WorkPackageTemplate> templatePage = workPackageTemplateRepository.selectTemplatesWithDetails(page, request);
        
        return templatePage.convert(this::convertToWorkPackageTemplateDTO);
    }
    
    @Override
    public WorkPackageTemplateDTO getWorkPackageTemplateById(String id) {
        WorkPackageTemplate template = workPackageTemplateRepository.selectById(id);
        if (template == null) {
            throw new BusinessException("工作包模板不存在");
        }
        
        return convertToWorkPackageTemplateDTO(template);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkPackageTemplateDTO createWorkPackageTemplate(WorkPackageTemplateDTO templateDTO) {
        // 验证组织是否存在
        Organization organization = organizationRepository.selectById(templateDTO.getOrganizationId());
        if (organization == null) {
            throw new BusinessException("适用组织不存在");
        }
        
        WorkPackageTemplate template = new WorkPackageTemplate();
        BeanUtils.copyProperties(templateDTO, template);
        
        // 生成模板编号
        String templateNo = generateTemplateNo(templateDTO.getTemplateType(), templateDTO.getOrganizationId());
        template.setTemplateNo(templateNo);
        template.setUsageCount(0);
        template.setVersion("1.0");
        
        workPackageTemplateRepository.insert(template);
        
        log.info("创建工作包模板成功，ID: {}, 编号: {}", template.getId(), template.getTemplateNo());
        
        return convertToWorkPackageTemplateDTO(template);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkPackageTemplateDTO updateWorkPackageTemplate(String id, WorkPackageTemplateDTO templateDTO) {
        WorkPackageTemplate existingTemplate = workPackageTemplateRepository.selectById(id);
        if (existingTemplate == null) {
            throw new BusinessException("工作包模板不存在");
        }
        
        WorkPackageTemplate template = new WorkPackageTemplate();
        BeanUtils.copyProperties(templateDTO, template);
        template.setId(id);
        
        workPackageTemplateRepository.updateById(template);
        
        log.info("更新工作包模板成功，ID: {}", id);
        
        return convertToWorkPackageTemplateDTO(template);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteWorkPackageTemplate(String id) {
        WorkPackageTemplate template = workPackageTemplateRepository.selectById(id);
        if (template == null) {
            throw new BusinessException("工作包模板不存在");
        }
        
        // 检查是否有工作包使用了该模板
        long workPackageCount = workPackageRepository.selectCount(
            new LambdaQueryWrapper<WorkPackage>()
                .eq(WorkPackage::getTemplateId, id)
        );
        
        if (workPackageCount > 0) {
            throw new BusinessException("该模板已被工作包使用，不能删除");
        }
        
        workPackageTemplateRepository.deleteById(id);
        
        log.info("删除工作包模板成功，ID: {}", id);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean toggleWorkPackageTemplate(String id, Boolean enabled) {
        WorkPackageTemplate template = workPackageTemplateRepository.selectById(id);
        if (template == null) {
            throw new BusinessException("工作包模板不存在");
        }
        
        template.setEnabled(enabled ? 1 : 0);
        workPackageTemplateRepository.updateById(template);
        
        log.info("{}工作包模板成功，ID: {}", enabled ? "启用" : "禁用", id);
        
        return true;
    }
    
    @Override
    public List<WorkPackageTemplateDTO> getAvailableTemplates(String organizationId, String templateType) {
        List<WorkPackageTemplate> templates = workPackageTemplateRepository.selectAvailableTemplates(organizationId, templateType);
        return templates.stream()
            .map(this::convertToWorkPackageTemplateDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkPackageDTO createWorkPackageFromTemplate(String templateId, CreateWorkPackageRequest request) {
        WorkPackageTemplate template = workPackageTemplateRepository.selectById(templateId);
        if (template == null) {
            throw new BusinessException("工作包模板不存在");
        }
        
        if (template.getEnabled() == 0) {
            throw new BusinessException("工作包模板已禁用");
        }
        
        // 设置模板ID
        request.setTemplateId(templateId);
        
        // 应用模板的默认设置
        if (!StringUtils.hasText(request.getPriority())) {
            request.setPriority(template.getDefaultPriority());
        }
        if (!StringUtils.hasText(request.getRiskLevel())) {
            request.setRiskLevel(template.getDefaultRiskLevel());
        }
        
        // 创建工作包
        WorkPackageDTO workPackageDTO = createWorkPackage(request);
        
        // 增加模板使用次数
        workPackageTemplateRepository.incrementUsageCount(templateId);
        
        log.info("基于模板创建工作包成功，模板ID: {}, 工作包ID: {}", templateId, workPackageDTO.getId());
        
        return workPackageDTO;
    }
    
    @Override
    public List<WorkPackageTemplateDTO> getPopularTemplates(String organizationId, Integer limit) {
        List<WorkPackageTemplate> templates = workPackageTemplateRepository.selectPopularTemplates(organizationId, limit);
        return templates.stream()
            .map(this::convertToWorkPackageTemplateDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    public String generateTemplateNo(String templateType, String organizationId) {
        return workPackageTemplateRepository.generateTemplateNo(templateType, organizationId);
    }
    
    // ==================== 统计和查询功能 ====================
    
    @Override
    public List<Map<String, Object>> countWorkPackagesByStatus(String organizationId) {
        return workPackageRepository.countWorkPackagesByStatus(organizationId);
    }
    
    @Override
    public List<Map<String, Object>> countWorkPackagesByType(String organizationId) {
        return workPackageRepository.countWorkPackagesByType(organizationId);
    }
    
    @Override
    public List<WorkPackageDTO> getPendingApprovalWorkPackages(String organizationId) {
        List<WorkPackage> workPackages = workPackageRepository.selectPendingApprovalWorkPackages(organizationId);
        return workPackages.stream()
            .map(this::convertToWorkPackageDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<WorkPackageDTO> getInProgressWorkPackages(String organizationId) {
        List<WorkPackage> workPackages = workPackageRepository.selectInProgressWorkPackages(organizationId);
        return workPackages.stream()
            .map(this::convertToWorkPackageDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<WorkPackageDTO> getOverdueWorkPackages(String organizationId) {
        List<WorkPackage> workPackages = workPackageRepository.selectOverdueWorkPackages(organizationId);
        return workPackages.stream()
            .map(this::convertToWorkPackageDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    public Map<String, Object> getWorkPackageProgressStatistics(String organizationId) {
        Map<String, Object> statistics = new HashMap<>();
        
        // 获取各状态统计
        List<Map<String, Object>> statusStats = countWorkPackagesByStatus(organizationId);
        statistics.put("statusStatistics", statusStats);
        
        // 获取各类型统计
        List<Map<String, Object>> typeStats = countWorkPackagesByType(organizationId);
        statistics.put("typeStatistics", typeStats);
        
        // 计算总体进度
        long totalWorkPackages = workPackageRepository.selectCount(
            new LambdaQueryWrapper<WorkPackage>()
                .eq(WorkPackage::getOrganizationId, organizationId)
        );
        
        long completedWorkPackages = workPackageRepository.selectCount(
            new LambdaQueryWrapper<WorkPackage>()
                .eq(WorkPackage::getOrganizationId, organizationId)
                .eq(WorkPackage::getStatus, "COMPLETED")
        );
        
        statistics.put("totalWorkPackages", totalWorkPackages);
        statistics.put("completedWorkPackages", completedWorkPackages);
        statistics.put("completionRate", totalWorkPackages > 0 ? 
            (double) completedWorkPackages / totalWorkPackages * 100 : 0.0);
        
        return statistics;
    }
    
    @Override
    public List<Map<String, Object>> getWorkPackageTrend(String organizationId, Integer days) {
        // 这里应该实现具体的趋势统计逻辑
        // 为了简化，返回空列表
        return new ArrayList<>();
    }
    
    // ==================== 盲板计划自动生成功能 ====================
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<BlindPlatePlanDTO> generateBlindPlatePlansFromDiagram(BlindPlatePlanGenerationRequest request) {
        // 验证工作包是否存在
        WorkPackage workPackage = workPackageRepository.selectById(request.getWorkPackageId());
        if (workPackage == null) {
            throw new BusinessException("工作包不存在");
        }
        
        // 验证流程图是否存在
        Diagram diagram = diagramRepository.selectById(request.getDiagramId());
        if (diagram == null) {
            throw new BusinessException("流程图不存在");
        }
        
        // 获取流程图中的所有图元
        List<DiagramElement> elements;
        if ("SELECTIVE".equals(request.getGenerationMode()) && !CollectionUtils.isEmpty(request.getSelectedElementIds())) {
            // 选择性生成：只处理指定的图元
            elements = diagramElementRepository.selectBatchIds(request.getSelectedElementIds());
        } else {
            // 自动生成：处理所有符合条件的图元
            elements = diagramElementRepository.selectList(
                new LambdaQueryWrapper<DiagramElement>()
                    .eq(DiagramElement::getDiagramId, request.getDiagramId())
                    .eq(DiagramElement::getStatus, 1)
            );
        }
        
        if (CollectionUtils.isEmpty(elements)) {
            throw new BusinessException("流程图中没有可用的图元");
        }
        
        // 过滤符合生成条件的图元
        List<DiagramElement> filteredElements = filterElementsForPlanGeneration(elements, request.getGenerationRule());
        
        if (CollectionUtils.isEmpty(filteredElements)) {
            throw new BusinessException("没有符合生成条件的图元");
        }
        
        List<BlindPlatePlanDTO> generatedPlans = new ArrayList<>();
        List<ElementPlanMapping> mappings = new ArrayList<>();
        
        for (DiagramElement element : filteredElements) {
            // 检查是否已存在计划
            if (!request.getOverrideExisting() && 
                blindPlatePlanRepository.existsByElementIdAndWorkPackageId(element.getId(), request.getWorkPackageId())) {
                log.warn("图元 {} 已存在关联的盲板计划，跳过生成", element.getId());
                continue;
            }
            
            // 生成盲板计划
            BlindPlatePlan plan = createBlindPlatePlanFromElement(element, request);
            blindPlatePlanRepository.insert(plan);
            
            // 创建映射关系
            ElementPlanMapping mapping = new ElementPlanMapping();
            mapping.setDiagramElementId(element.getId());
            mapping.setBlindPlatePlanId(plan.getId());
            mapping.setWorkPackageId(request.getWorkPackageId());
            mapping.setMappingType("AUTO");
            mapping.setMappingStatus("ACTIVE");
            mapping.setMappingDescription("自动生成的映射关系");
            mappings.add(mapping);
            
            // 转换为DTO
            BlindPlatePlanDTO planDTO = convertToBlindPlatePlanDTO(plan);
            planDTO.setDiagramElement(convertToDiagramElementDTO(element));
            generatedPlans.add(planDTO);
            
            log.info("为图元 {} 生成盲板计划 {}", element.getId(), plan.getId());
        }
        
        // 批量创建映射关系
        if (!CollectionUtils.isEmpty(mappings)) {
            elementPlanMappingRepository.batchInsert(mappings);
        }
        
        log.info("从流程图 {} 为工作包 {} 生成了 {} 个盲板计划", 
            request.getDiagramId(), request.getWorkPackageId(), generatedPlans.size());
        
        return generatedPlans;
    }
    
    @Override
    public List<BlindPlatePlanDTO> getBlindPlatePlansByWorkPackageId(String workPackageId) {
        List<BlindPlatePlan> plans = blindPlatePlanRepository.selectByWorkPackageId(workPackageId);
        return plans.stream()
            .map(this::convertToBlindPlatePlanDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    public BlindPlatePlanDTO getBlindPlatePlanById(String planId) {
        BlindPlatePlan plan = blindPlatePlanRepository.selectById(planId);
        if (plan == null) {
            throw new BusinessException("盲板计划不存在");
        }
        
        BlindPlatePlanDTO dto = convertToBlindPlatePlanDTO(plan);
        
        // 加载关联的图元信息
        if (StringUtils.hasText(plan.getDiagramElementId())) {
            DiagramElement element = diagramElementRepository.selectById(plan.getDiagramElementId());
            if (element != null) {
                dto.setDiagramElement(convertToDiagramElementDTO(element));
            }
        }
        
        // 加载关联的法兰副点位信息
        if (StringUtils.hasText(plan.getFlangePointId())) {
            FlangePoint flangePoint = flangePointRepository.selectById(plan.getFlangePointId());
            if (flangePoint != null) {
                dto.setFlangePoint(convertToFlangePointDTO(flangePoint));
            }
        }
        
        return dto;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BlindPlatePlanDTO createBlindPlatePlan(BlindPlatePlanDTO planDTO) {
        // 验证工作包是否存在
        WorkPackage workPackage = workPackageRepository.selectById(planDTO.getWorkPackageId());
        if (workPackage == null) {
            throw new BusinessException("工作包不存在");
        }
        
        BlindPlatePlan plan = new BlindPlatePlan();
        BeanUtils.copyProperties(planDTO, plan);
        
        // 生成计划编号
        if (!StringUtils.hasText(plan.getPlanNo())) {
            String planNo = blindPlatePlanRepository.generatePlanNo(plan.getWorkPackageId(), plan.getOperationType());
            plan.setPlanNo(planNo);
        }
        
        // 设置默认状态
        if (!StringUtils.hasText(plan.getStatus())) {
            plan.setStatus("DRAFT");
        }
        
        // 生成二维码
        if (!StringUtils.hasText(plan.getQrCode())) {
            plan.setQrCode(generateQRCodeContent(plan));
        }
        
        blindPlatePlanRepository.insert(plan);
        
        log.info("创建盲板计划成功，ID: {}, 编号: {}", plan.getId(), plan.getPlanNo());
        
        return convertToBlindPlatePlanDTO(plan);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BlindPlatePlanDTO updateBlindPlatePlan(String planId, BlindPlatePlanDTO planDTO) {
        BlindPlatePlan existingPlan = blindPlatePlanRepository.selectById(planId);
        if (existingPlan == null) {
            throw new BusinessException("盲板计划不存在");
        }
        
        // 检查计划状态，已完成的计划不能修改
        if ("COMPLETED".equals(existingPlan.getStatus())) {
            throw new BusinessException("已完成的盲板计划不能修改");
        }
        
        BlindPlatePlan plan = new BlindPlatePlan();
        BeanUtils.copyProperties(planDTO, plan);
        plan.setId(planId);
        
        blindPlatePlanRepository.updateById(plan);
        
        log.info("更新盲板计划成功，ID: {}", planId);
        
        return convertToBlindPlatePlanDTO(plan);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBlindPlatePlan(String planId) {
        BlindPlatePlan plan = blindPlatePlanRepository.selectById(planId);
        if (plan == null) {
            throw new BusinessException("盲板计划不存在");
        }
        
        // 检查计划状态，进行中或已完成的计划不能删除
        if ("IN_PROGRESS".equals(plan.getStatus()) || "COMPLETED".equals(plan.getStatus())) {
            throw new BusinessException("进行中或已完成的盲板计划不能删除");
        }
        
        // 删除关联的映射关系
        elementPlanMappingRepository.deleteByBlindPlatePlanId(planId, "SYSTEM");
        
        // 删除计划
        blindPlatePlanRepository.deleteById(planId);
        
        log.info("删除盲板计划成功，ID: {}", planId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchEditBlindPlatePlans(BlindPlatePlanBatchEditRequest request) {
        if (CollectionUtils.isEmpty(request.getPlanIds())) {
            throw new BusinessException("计划ID列表不能为空");
        }
        
        switch (request.getEditOperation()) {
            case "UPDATE":
                return batchUpdateBlindPlatePlans(request);
            case "DELETE":
                return batchDeleteBlindPlatePlans(request);
            case "COPY":
                return batchCopyBlindPlatePlans(request);
            default:
                throw new BusinessException("不支持的批量操作类型: " + request.getEditOperation());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ElementPlanMappingDTO createElementPlanMapping(String elementId, String planId, String mappingType) {
        // 验证图元是否存在
        DiagramElement element = diagramElementRepository.selectById(elementId);
        if (element == null) {
            throw new BusinessException("流程图元素不存在");
        }
        
        // 验证计划是否存在
        BlindPlatePlan plan = blindPlatePlanRepository.selectById(planId);
        if (plan == null) {
            throw new BusinessException("盲板计划不存在");
        }
        
        // 检查映射关系是否已存在
        if (elementPlanMappingRepository.existsByElementIdAndPlanId(elementId, planId)) {
            throw new BusinessException("映射关系已存在");
        }
        
        ElementPlanMapping mapping = new ElementPlanMapping();
        mapping.setDiagramElementId(elementId);
        mapping.setBlindPlatePlanId(planId);
        mapping.setWorkPackageId(plan.getWorkPackageId());
        mapping.setMappingType(mappingType);
        mapping.setMappingStatus("ACTIVE");
        
        elementPlanMappingRepository.insert(mapping);
        
        log.info("创建图元计划映射关系成功，图元ID: {}, 计划ID: {}", elementId, planId);
        
        return convertToElementPlanMappingDTO(mapping);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ElementPlanMappingDTO updateElementPlanMapping(String mappingId, ElementPlanMappingDTO mappingDTO) {
        ElementPlanMapping existingMapping = elementPlanMappingRepository.selectById(mappingId);
        if (existingMapping == null) {
            throw new BusinessException("映射关系不存在");
        }
        
        ElementPlanMapping mapping = new ElementPlanMapping();
        BeanUtils.copyProperties(mappingDTO, mapping);
        mapping.setId(mappingId);
        
        elementPlanMappingRepository.updateById(mapping);
        
        log.info("更新图元计划映射关系成功，ID: {}", mappingId);
        
        return convertToElementPlanMappingDTO(mapping);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteElementPlanMapping(String mappingId) {
        ElementPlanMapping mapping = elementPlanMappingRepository.selectById(mappingId);
        if (mapping == null) {
            throw new BusinessException("映射关系不存在");
        }
        
        elementPlanMappingRepository.deleteById(mappingId);
        
        log.info("删除图元计划映射关系成功，ID: {}", mappingId);
    }
    
    @Override
    public List<ElementPlanMappingDTO> getElementPlanMappingsByWorkPackageId(String workPackageId) {
        List<ElementPlanMapping> mappings = elementPlanMappingRepository.selectByWorkPackageId(workPackageId);
        return mappings.stream()
            .map(this::convertToElementPlanMappingDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<BlindPlatePlanDTO> getBlindPlatePlansByElementId(String elementId) {
        List<BlindPlatePlan> plans = blindPlatePlanRepository.selectByDiagramElementId(elementId);
        return plans.stream()
            .map(this::convertToBlindPlatePlanDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    public DiagramElementDTO getDiagramElementByPlanId(String planId) {
        BlindPlatePlan plan = blindPlatePlanRepository.selectById(planId);
        if (plan == null || !StringUtils.hasText(plan.getDiagramElementId())) {
            return null;
        }
        
        DiagramElement element = diagramElementRepository.selectById(plan.getDiagramElementId());
        return element != null ? convertToDiagramElementDTO(element) : null;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String generateQRCodeForBlindPlatePlan(String planId) {
        BlindPlatePlan plan = blindPlatePlanRepository.selectById(planId);
        if (plan == null) {
            throw new BusinessException("盲板计划不存在");
        }
        
        String qrCode = generateQRCodeContent(plan);
        
        // 更新计划的二维码
        plan.setQrCode(qrCode);
        blindPlatePlanRepository.updateById(plan);
        
        log.info("为盲板计划 {} 生成二维码: {}", planId, qrCode);
        
        return qrCode;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, String> batchGenerateQRCodesForBlindPlatePlans(List<String> planIds) {
        if (CollectionUtils.isEmpty(planIds)) {
            return new HashMap<>();
        }
        
        Map<String, String> qrCodes = new HashMap<>();
        
        for (String planId : planIds) {
            try {
                String qrCode = generateQRCodeForBlindPlatePlan(planId);
                qrCodes.put(planId, qrCode);
            } catch (Exception e) {
                log.error("为盲板计划 {} 生成二维码失败", planId, e);
            }
        }
        
        log.info("批量生成二维码完成，成功: {}, 总数: {}", qrCodes.size(), planIds.size());
        
        return qrCodes;
    }
    
    // ==================== 私有辅助方法 ====================
    
    /**
     * 将WorkPackage实体转换为DTO
     */
    private WorkPackageDTO convertToWorkPackageDTO(WorkPackage workPackage) {
        WorkPackageDTO dto = new WorkPackageDTO();
        BeanUtils.copyProperties(workPackage, dto);
        
        // 设置状态名称
        dto.setStatusName(getStatusName(workPackage.getStatus()));
        dto.setApprovalStatusName(getApprovalStatusName(workPackage.getApprovalStatus()));
        dto.setPriorityName(getPriorityName(workPackage.getPriority()));
        dto.setRiskLevelName(getRiskLevelName(workPackage.getRiskLevel()));
        
        // 设置关联信息名称
        if (StringUtils.hasText(workPackage.getOrganizationId())) {
            Organization organization = organizationRepository.selectById(workPackage.getOrganizationId());
            if (organization != null) {
                dto.setOrganizationName(organization.getName());
            }
        }
        
        if (StringUtils.hasText(workPackage.getDiagramId())) {
            Diagram diagram = diagramRepository.selectById(workPackage.getDiagramId());
            if (diagram != null) {
                dto.setDiagramName(diagram.getName());
            }
        }
        
        if (StringUtils.hasText(workPackage.getTemplateId())) {
            WorkPackageTemplate template = workPackageTemplateRepository.selectById(workPackage.getTemplateId());
            if (template != null) {
                dto.setTemplateName(template.getName());
            }
        }
        
        return dto;
    }
    
    /**
     * 将WorkPackageTemplate实体转换为DTO
     */
    private WorkPackageTemplateDTO convertToWorkPackageTemplateDTO(WorkPackageTemplate template) {
        WorkPackageTemplateDTO dto = new WorkPackageTemplateDTO();
        BeanUtils.copyProperties(template, dto);
        
        // 设置状态名称
        dto.setTemplateTypeName(getPackageTypeName(template.getTemplateType()));
        dto.setDefaultPriorityName(getPriorityName(template.getDefaultPriority()));
        dto.setDefaultRiskLevelName(getRiskLevelName(template.getDefaultRiskLevel()));
        dto.setEnabledName(template.getEnabled() == 1 ? "启用" : "禁用");
        
        // 设置组织名称
        if (StringUtils.hasText(template.getOrganizationId())) {
            Organization organization = organizationRepository.selectById(template.getOrganizationId());
            if (organization != null) {
                dto.setOrganizationName(organization.getName());
            }
        }
        
        return dto;
    }
    
    /**
     * 将BlindPlateLedger实体转换为DTO（简化版本）
     */
    private BlindPlateLedgerDTO convertToBlindPlateLedgerDTO(BlindPlateLedger ledger) {
        BlindPlateLedgerDTO dto = new BlindPlateLedgerDTO();
        BeanUtils.copyProperties(ledger, dto);
        return dto;
    }
    
    /**
     * 应用模板设置到工作包
     */
    private void applyTemplateToWorkPackage(WorkPackage workPackage, String templateId) {
        WorkPackageTemplate template = workPackageTemplateRepository.selectById(templateId);
        if (template == null) {
            return;
        }
        
        // 应用模板的默认设置
        if (!StringUtils.hasText(workPackage.getPriority())) {
            workPackage.setPriority(template.getDefaultPriority());
        }
        if (!StringUtils.hasText(workPackage.getRiskLevel())) {
            workPackage.setRiskLevel(template.getDefaultRiskLevel());
        }
        
        // 如果模板有标准工期，设置计划结束时间
        if (template.getStandardDuration() != null && workPackage.getPlannedStartTime() != null) {
            workPackage.setPlannedEndTime(workPackage.getPlannedStartTime().plusHours(template.getStandardDuration()));
        }
        
        // 增加模板使用次数
        workPackageTemplateRepository.incrementUsageCount(templateId);
    }
    
    /**
     * 获取状态名称
     */
    private String getStatusName(String status) {
        if (status == null) return "";
        switch (status) {
            case "DRAFT": return "草稿";
            case "SUBMITTED": return "已提交";
            case "APPROVED": return "已审批";
            case "IN_PROGRESS": return "进行中";
            case "COMPLETED": return "已完成";
            case "CANCELLED": return "已取消";
            default: return status;
        }
    }
    
    /**
     * 获取审批状态名称
     */
    private String getApprovalStatusName(String approvalStatus) {
        if (approvalStatus == null) return "";
        switch (approvalStatus) {
            case "PENDING": return "待审批";
            case "APPROVED": return "已审批";
            case "REJECTED": return "已驳回";
            default: return approvalStatus;
        }
    }
    
    /**
     * 获取优先级名称
     */
    private String getPriorityName(String priority) {
        if (priority == null) return "";
        switch (priority) {
            case "HIGH": return "高";
            case "MEDIUM": return "中";
            case "LOW": return "低";
            default: return priority;
        }
    }
    
    /**
     * 获取风险等级名称
     */
    private String getRiskLevelName(String riskLevel) {
        if (riskLevel == null) return "";
        switch (riskLevel) {
            case "HIGH": return "高风险";
            case "MEDIUM": return "中风险";
            case "LOW": return "低风险";
            default: return riskLevel;
        }
    }
    
    /**
     * 获取工作包类型名称
     */
    private String getPackageTypeName(String packageType) {
        if (packageType == null) return "";
        switch (packageType) {
            case "DAILY": return "日常维护";
            case "MAINTENANCE": return "大修";
            case "EMERGENCY": return "紧急抢修";
            default: return packageType;
        }
    }
    
    // ==================== 盲板计划生成相关私有方法 ====================
    
    /**
     * 过滤符合生成条件的图元
     */
    private List<DiagramElement> filterElementsForPlanGeneration(List<DiagramElement> elements, 
                                                                BlindPlatePlanGenerationRuleDTO rule) {
        if (rule == null) {
            // 默认规则：只处理盲板相关的图元类型
            return elements.stream()
                .filter(element -> isBlindPlateRelatedElement(element.getType()))
                .collect(Collectors.toList());
        }
        
        return elements.stream()
            .filter(element -> {
                String elementType = element.getType();
                
                // 检查包含的类型
                if (!CollectionUtils.isEmpty(rule.getIncludedElementTypes()) && 
                    !rule.getIncludedElementTypes().contains(elementType)) {
                    return false;
                }
                
                // 检查排除的类型
                if (!CollectionUtils.isEmpty(rule.getExcludedElementTypes()) && 
                    rule.getExcludedElementTypes().contains(elementType)) {
                    return false;
                }
                
                return true;
            })
            .collect(Collectors.toList());
    }
    
    /**
     * 判断是否为盲板相关的图元类型
     */
    private boolean isBlindPlateRelatedElement(String elementType) {
        if (elementType == null) return false;
        
        // 定义盲板相关的图元类型
        List<String> blindPlateTypes = Arrays.asList(
            "BLIND_PLATE",      // 盲板
            "VALVE",            // 阀门
            "FLANGE",           // 法兰
            "PIPE_CONNECTION",  // 管道连接点
            "ISOLATION_POINT"   // 隔离点
        );
        
        return blindPlateTypes.contains(elementType.toUpperCase());
    }
    
    /**
     * 从图元创建盲板计划
     */
    private BlindPlatePlan createBlindPlatePlanFromElement(DiagramElement element, 
                                                          BlindPlatePlanGenerationRequest request) {
        BlindPlatePlan plan = new BlindPlatePlan();
        
        // 基本信息
        plan.setWorkPackageId(request.getWorkPackageId());
        plan.setDiagramElementId(element.getId());
        plan.setBlindPointName(element.getName());
        plan.setBlindPointDescription(element.getDescription());
        
        // 生成计划编号
        String planNo = blindPlatePlanRepository.generatePlanNo(
            request.getWorkPackageId(), 
            request.getDefaultOperationType()
        );
        plan.setPlanNo(planNo);
        
        // 设置操作类型
        String operationType = getOperationTypeFromRule(element.getType(), request.getGenerationRule());
        plan.setOperationType(StringUtils.hasText(operationType) ? operationType : request.getDefaultOperationType());
        
        // 设置盲板类型
        String blindPlateType = getBlindPlateTypeFromRule(element.getType(), request.getGenerationRule());
        plan.setBlindPlateType(StringUtils.hasText(blindPlateType) ? blindPlateType : "8字盲板");
        
        // 设置优先级
        String priority = getPriorityFromRule(element.getType(), request.getGenerationRule());
        plan.setPriority(StringUtils.hasText(priority) ? priority : request.getDefaultPriority());
        
        // 设置风险等级
        String riskLevel = getRiskLevelFromRule(element.getType(), request.getGenerationRule());
        plan.setRiskLevel(StringUtils.hasText(riskLevel) ? riskLevel : request.getDefaultRiskLevel());
        
        // 设置时间
        plan.setPlannedStartTime(request.getPlannedStartTime());
        plan.setPlannedEndTime(request.getPlannedEndTime());
        
        // 关联法兰副点位
        if (StringUtils.hasText(element.getFlangePointId())) {
            plan.setFlangePointId(element.getFlangePointId());
        }
        
        // 从图元属性中提取管线信息
        extractPipelineInfoFromElement(element, plan);
        
        // 设置默认模板内容
        applyDefaultTemplates(plan, request.getGenerationRule());
        
        // 设置状态
        plan.setStatus("DRAFT");
        
        // 生成二维码
        plan.setQrCode(generateQRCodeContent(plan));
        
        return plan;
    }
    
    /**
     * 从规则中获取操作类型
     */
    private String getOperationTypeFromRule(String elementType, BlindPlatePlanGenerationRuleDTO rule) {
        if (rule == null || CollectionUtils.isEmpty(rule.getElementTypeToOperationTypeMapping())) {
            return null;
        }
        return rule.getElementTypeToOperationTypeMapping().get(elementType);
    }
    
    /**
     * 从规则中获取盲板类型
     */
    private String getBlindPlateTypeFromRule(String elementType, BlindPlatePlanGenerationRuleDTO rule) {
        if (rule == null || CollectionUtils.isEmpty(rule.getElementTypeToBlindPlateTypeMapping())) {
            return null;
        }
        return rule.getElementTypeToBlindPlateTypeMapping().get(elementType);
    }
    
    /**
     * 从规则中获取优先级
     */
    private String getPriorityFromRule(String elementType, BlindPlatePlanGenerationRuleDTO rule) {
        if (rule == null || CollectionUtils.isEmpty(rule.getElementTypeToPriorityMapping())) {
            return null;
        }
        return rule.getElementTypeToPriorityMapping().get(elementType);
    }
    
    /**
     * 从规则中获取风险等级
     */
    private String getRiskLevelFromRule(String elementType, BlindPlatePlanGenerationRuleDTO rule) {
        if (rule == null || CollectionUtils.isEmpty(rule.getElementTypeToRiskLevelMapping())) {
            return null;
        }
        return rule.getElementTypeToRiskLevelMapping().get(elementType);
    }
    
    /**
     * 从图元属性中提取管线信息
     */
    private void extractPipelineInfoFromElement(DiagramElement element, BlindPlatePlan plan) {
        if (!StringUtils.hasText(element.getProperties())) {
            return;
        }
        
        try {
            // 这里应该解析JSON格式的属性，提取管线相关信息
            // 为了简化，使用默认值
            plan.setPipelineNo("P-" + element.getName());
            plan.setPipelineSpec("DN100");
            plan.setMediumName("工艺介质");
            plan.setWorkingPressure("1.6MPa");
            plan.setWorkingTemperature("常温");
        } catch (Exception e) {
            log.warn("解析图元属性失败，使用默认值", e);
        }
    }
    
    /**
     * 应用默认模板内容
     */
    private void applyDefaultTemplates(BlindPlatePlan plan, BlindPlatePlanGenerationRuleDTO rule) {
        if (rule == null) {
            // 使用系统默认模板
            plan.setSafetyNotes("1. 确认管线内无压力；2. 佩戴个人防护用品；3. 按照作业程序执行");
            plan.setWorkRequirements("1. 检查盲板规格；2. 确认安装位置；3. 紧固螺栓到规定扭矩");
            plan.setAcceptanceCriteria("1. 盲板安装到位；2. 无泄漏；3. 标识清晰");
            return;
        }
        
        if (StringUtils.hasText(rule.getDefaultSafetyNotesTemplate())) {
            plan.setSafetyNotes(rule.getDefaultSafetyNotesTemplate());
        }
        
        if (StringUtils.hasText(rule.getDefaultWorkRequirementsTemplate())) {
            plan.setWorkRequirements(rule.getDefaultWorkRequirementsTemplate());
        }
        
        if (StringUtils.hasText(rule.getDefaultAcceptanceCriteriaTemplate())) {
            plan.setAcceptanceCriteria(rule.getDefaultAcceptanceCriteriaTemplate());
        }
    }
    
    /**
     * 生成二维码内容
     */
    private String generateQRCodeContent(BlindPlatePlan plan) {
        // 生成包含计划信息的二维码内容
        return String.format("BP_%s_%s_%s", 
            plan.getWorkPackageId(), 
            plan.getPlanNo(), 
            System.currentTimeMillis());
    }
    
    /**
     * 批量更新盲板计划
     */
    private Boolean batchUpdateBlindPlatePlans(BlindPlatePlanBatchEditRequest request) {
        // 验证计划是否存在且可编辑
        List<BlindPlatePlan> plans = blindPlatePlanRepository.selectBatchIds(request.getPlanIds());
        if (plans.size() != request.getPlanIds().size()) {
            throw new BusinessException("部分盲板计划不存在");
        }
        
        // 检查计划状态
        long completedCount = plans.stream()
            .filter(plan -> "COMPLETED".equals(plan.getStatus()))
            .count();
        
        if (completedCount > 0) {
            throw new BusinessException("已完成的盲板计划不能批量编辑");
        }
        
        // 执行批量更新
        for (BlindPlatePlan plan : plans) {
            updatePlanFields(plan, request.getUpdateFields());
            blindPlatePlanRepository.updateById(plan);
        }
        
        log.info("批量更新盲板计划成功，数量: {}", plans.size());
        
        return true;
    }
    
    /**
     * 批量删除盲板计划
     */
    private Boolean batchDeleteBlindPlatePlans(BlindPlatePlanBatchEditRequest request) {
        // 验证计划状态
        List<BlindPlatePlan> plans = blindPlatePlanRepository.selectBatchIds(request.getPlanIds());
        
        long inProgressOrCompletedCount = plans.stream()
            .filter(plan -> "IN_PROGRESS".equals(plan.getStatus()) || "COMPLETED".equals(plan.getStatus()))
            .count();
        
        if (inProgressOrCompletedCount > 0) {
            throw new BusinessException("进行中或已完成的盲板计划不能删除");
        }
        
        // 删除映射关系
        for (String planId : request.getPlanIds()) {
            elementPlanMappingRepository.deleteByBlindPlatePlanId(planId, "SYSTEM");
        }
        
        // 批量删除计划
        blindPlatePlanRepository.batchDelete(request.getPlanIds(), "SYSTEM");
        
        log.info("批量删除盲板计划成功，数量: {}", request.getPlanIds().size());
        
        return true;
    }
    
    /**
     * 批量复制盲板计划
     */
    private Boolean batchCopyBlindPlatePlans(BlindPlatePlanBatchEditRequest request) {
        if (!StringUtils.hasText(request.getTargetWorkPackageId())) {
            throw new BusinessException("目标工作包ID不能为空");
        }
        
        // 验证目标工作包是否存在
        WorkPackage targetWorkPackage = workPackageRepository.selectById(request.getTargetWorkPackageId());
        if (targetWorkPackage == null) {
            throw new BusinessException("目标工作包不存在");
        }
        
        List<BlindPlatePlan> sourcePlans = blindPlatePlanRepository.selectBatchIds(request.getPlanIds());
        List<ElementPlanMapping> newMappings = new ArrayList<>();
        
        for (BlindPlatePlan sourcePlan : sourcePlans) {
            // 创建新的计划
            BlindPlatePlan newPlan = new BlindPlatePlan();
            BeanUtils.copyProperties(sourcePlan, newPlan);
            newPlan.setId(null);
            newPlan.setWorkPackageId(request.getTargetWorkPackageId());
            newPlan.setPlanNo(blindPlatePlanRepository.generatePlanNo(
                request.getTargetWorkPackageId(), sourcePlan.getOperationType()));
            newPlan.setStatus("DRAFT");
            newPlan.setQrCode(generateQRCodeContent(newPlan));
            newPlan.setCreatedAt(null);
            newPlan.setUpdatedAt(null);
            
            blindPlatePlanRepository.insert(newPlan);
            
            // 如果保持图元映射关系，创建新的映射
            if (request.getKeepElementMapping() && StringUtils.hasText(sourcePlan.getDiagramElementId())) {
                ElementPlanMapping mapping = new ElementPlanMapping();
                mapping.setDiagramElementId(sourcePlan.getDiagramElementId());
                mapping.setBlindPlatePlanId(newPlan.getId());
                mapping.setWorkPackageId(request.getTargetWorkPackageId());
                mapping.setMappingType("MANUAL");
                mapping.setMappingStatus("ACTIVE");
                mapping.setMappingDescription("复制操作创建的映射关系");
                newMappings.add(mapping);
            }
        }
        
        // 批量创建映射关系
        if (!CollectionUtils.isEmpty(newMappings)) {
            elementPlanMappingRepository.batchInsert(newMappings);
        }
        
        log.info("批量复制盲板计划成功，数量: {}", sourcePlans.size());
        
        return true;
    }
    
    /**
     * 更新计划字段
     */
    private void updatePlanFields(BlindPlatePlan plan, Map<String, Object> updateFields) {
        if (CollectionUtils.isEmpty(updateFields)) {
            return;
        }
        
        for (Map.Entry<String, Object> entry : updateFields.entrySet()) {
            String fieldName = entry.getKey();
            Object fieldValue = entry.getValue();
            
            switch (fieldName) {
                case "priority":
                    plan.setPriority((String) fieldValue);
                    break;
                case "riskLevel":
                    plan.setRiskLevel((String) fieldValue);
                    break;
                case "plannedStartTime":
                    plan.setPlannedStartTime((LocalDateTime) fieldValue);
                    break;
                case "plannedEndTime":
                    plan.setPlannedEndTime((LocalDateTime) fieldValue);
                    break;
                case "safetyNotes":
                    plan.setSafetyNotes((String) fieldValue);
                    break;
                case "workRequirements":
                    plan.setWorkRequirements((String) fieldValue);
                    break;
                case "acceptanceCriteria":
                    plan.setAcceptanceCriteria((String) fieldValue);
                    break;
                case "remarks":
                    plan.setRemarks((String) fieldValue);
                    break;
                default:
                    log.warn("不支持的更新字段: {}", fieldName);
                    break;
            }
        }
    }
    
    /**
     * 将BlindPlatePlan实体转换为DTO
     */
    private BlindPlatePlanDTO convertToBlindPlatePlanDTO(BlindPlatePlan plan) {
        BlindPlatePlanDTO dto = new BlindPlatePlanDTO();
        BeanUtils.copyProperties(plan, dto);
        return dto;
    }
    
    /**
     * 将ElementPlanMapping实体转换为DTO
     */
    private ElementPlanMappingDTO convertToElementPlanMappingDTO(ElementPlanMapping mapping) {
        ElementPlanMappingDTO dto = new ElementPlanMappingDTO();
        BeanUtils.copyProperties(mapping, dto);
        return dto;
    }
    
    /**
     * 将DiagramElement实体转换为DTO
     */
    private DiagramElementDTO convertToDiagramElementDTO(DiagramElement element) {
        DiagramElementDTO dto = new DiagramElementDTO();
        BeanUtils.copyProperties(element, dto);
        return dto;
    }
    
    /**
     * 将FlangePoint实体转换为DTO
     */
    private FlangePointDTO convertToFlangePointDTO(FlangePoint flangePoint) {
        FlangePointDTO dto = new FlangePointDTO();
        BeanUtils.copyProperties(flangePoint, dto);
        return dto;
    }
    
    // ==================== 二维码生成功能 ====================
    
    @Override
    public String generateQRCodeForBlindPlatePlan(String planId) {
        log.info("为盲板计划生成二维码，计划ID: {}", planId);
        
        QRCodeDTO qrCodeDTO = qrCodeService.generateQRCodeForBlindPlatePlan(planId);
        return qrCodeDTO.getContent();
    }
    
    @Override
    public Map<String, String> batchGenerateQRCodesForBlindPlatePlans(List<String> planIds) {
        log.info("批量为盲板计划生成二维码，计划数量: {}", planIds.size());
        
        List<QRCodeDTO> qrCodeDTOs = qrCodeService.batchGenerateQRCodesForBlindPlatePlans(planIds);
        
        return qrCodeDTOs.stream()
            .collect(Collectors.toMap(
                QRCodeDTO::getBlindPlatePlanId,
                QRCodeDTO::getContent
            ));
    }
}