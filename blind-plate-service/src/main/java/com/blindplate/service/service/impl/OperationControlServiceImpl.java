package com.blindplate.service.service.impl;

import com.blindplate.service.service.OperationControlService;
import com.blindplate.service.dto.*;
import com.blindplate.service.entity.*;
import com.blindplate.service.repository.*;
import com.blindplate.common.response.Result;
import com.blindplate.common.exception.BusinessException;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 作业管控服务实现
 */
@Service
public class OperationControlServiceImpl implements OperationControlService {
    
    @Autowired
    private InspectionTemplateRepository inspectionTemplateRepository;
    
    @Autowired
    private InspectionNodeRepository inspectionNodeRepository;
    
    @Autowired
    private InspectionStandardRepository inspectionStandardRepository;
    
    @Autowired
    private WorkGroupRepository workGroupRepository;
    
    @Autowired
    private WorkGroupMemberRepository workGroupMemberRepository;
    
    @Autowired
    private PersonnelAssignmentRepository personnelAssignmentRepository;
    
    @Autowired
    private PersonnelQualificationRepository personnelQualificationRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private BlindPlatePlanRepository blindPlatePlanRepository;
    
    @Autowired
    private WorkPackageRepository workPackageRepository;
    
    @Autowired
    private InspectionRecordRepository inspectionRecordRepository;
    
    @Autowired
    private InspectionPhotoRepository inspectionPhotoRepository;
    
    @Autowired
    private PhotoAnnotationRepository photoAnnotationRepository;
    
    @Autowired
    private InspectionStandardResultRepository inspectionStandardResultRepository;
    
    @Override
    @Transactional
    public Result<InspectionTemplateDTO> createInspectionTemplate(CreateInspectionTemplateRequest request) {
        // 参数验证
        if (!StringUtils.hasText(request.getName())) {
            return Result.error("模板名称不能为空");
        }
        if (!StringUtils.hasText(request.getOrganizationId())) {
            return Result.error("组织ID不能为空");
        }
        if (!StringUtils.hasText(request.getLevel())) {
            return Result.error("模板层级不能为空");
        }
        if (!StringUtils.hasText(request.getType())) {
            return Result.error("模板类型不能为空");
        }
        
        // 检查模板名称是否已存在
        if (inspectionTemplateRepository.existsByName(request.getName(), request.getOrganizationId())) {
            return Result.error("模板名称已存在");
        }
        
        // 创建模板实体
        InspectionTemplate template = new InspectionTemplate();
        template.setId(UUID.randomUUID().toString());
        template.setName(request.getName());
        template.setDescription(request.getDescription());
        template.setOrganizationId(request.getOrganizationId());
        template.setLevel(request.getLevel());
        template.setType(request.getType());
        template.setStatus("ACTIVE");
        template.setCreatedAt(LocalDateTime.now());
        template.setUpdatedAt(LocalDateTime.now());
        
        // 保存模板
        inspectionTemplateRepository.insert(template);
        
        // 保存验收节点
        if (request.getInspectionNodes() != null && !request.getInspectionNodes().isEmpty()) {
            saveInspectionNodes(template.getId(), request.getInspectionNodes());
        }
        
        // 查询完整的模板信息
        InspectionTemplateDTO result = getInspectionTemplateById(template.getId());
        return Result.success(result);
    }
    
    @Override
    @Transactional
    public Result<Void> configureInspectionTemplate(InspectionTemplateDTO template) {
        // 参数验证
        Result<Void> validationResult = validateInspectionTemplate(template);
        if (!validationResult.isSuccess()) {
            return validationResult;
        }
        
        // 检查模板是否存在
        InspectionTemplate existingTemplate = inspectionTemplateRepository.findById(template.getId());
        if (existingTemplate == null) {
            return Result.error("验收模板不存在");
        }
        
        // 更新模板基本信息
        existingTemplate.setName(template.getName());
        existingTemplate.setDescription(template.getDescription());
        existingTemplate.setLevel(template.getLevel());
        existingTemplate.setType(template.getType());
        existingTemplate.setStatus(template.getStatus());
        existingTemplate.setUpdatedAt(LocalDateTime.now());
        
        inspectionTemplateRepository.update(existingTemplate);
        
        // 删除原有的验收节点和标准
        inspectionNodeRepository.deleteByTemplateId(template.getId());
        
        // 保存新的验收节点
        if (template.getInspectionNodes() != null && !template.getInspectionNodes().isEmpty()) {
            saveInspectionNodes(template.getId(), template.getInspectionNodes());
        }
        
        return Result.success();
    }
    
    @Override
    @Transactional
    public Result<InspectionTemplateDTO> updateInspectionTemplate(String templateId, InspectionTemplateDTO template) {
        if (!StringUtils.hasText(templateId)) {
            return Result.error("模板ID不能为空");
        }
        
        template.setId(templateId);
        Result<Void> configResult = configureInspectionTemplate(template);
        if (!configResult.isSuccess()) {
            return Result.error(configResult.getMessage());
        }
        
        InspectionTemplateDTO result = getInspectionTemplateById(templateId);
        return Result.success(result);
    }
    
    @Override
    @Transactional
    public Result<Void> deleteInspectionTemplate(String templateId) {
        if (!StringUtils.hasText(templateId)) {
            return Result.error("模板ID不能为空");
        }
        
        InspectionTemplate template = inspectionTemplateRepository.findById(templateId);
        if (template == null) {
            return Result.error("验收模板不存在");
        }
        
        // 删除验收节点和标准
        inspectionNodeRepository.deleteByTemplateId(templateId);
        
        // 删除模板
        inspectionTemplateRepository.deleteById(templateId);
        
        return Result.success();
    }
    
    @Override
    public Result<InspectionTemplateDTO> getInspectionTemplate(String templateId) {
        if (!StringUtils.hasText(templateId)) {
            return Result.error("模板ID不能为空");
        }
        
        InspectionTemplateDTO template = getInspectionTemplateById(templateId);
        if (template == null) {
            return Result.error("验收模板不存在");
        }
        
        return Result.success(template);
    }
    
    @Override
    public Result<List<InspectionTemplateDTO>> getInspectionTemplates(InspectionTemplateQueryRequest request) {
        List<InspectionTemplate> templates = inspectionTemplateRepository.findByCondition(request);
        List<InspectionTemplateDTO> result = templates.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @Override
    public Result<List<InspectionTemplateDTO>> getInspectionTemplatesByOrganization(String organizationId) {
        if (!StringUtils.hasText(organizationId)) {
            return Result.error("组织ID不能为空");
        }
        
        List<InspectionTemplate> templates = inspectionTemplateRepository.findByOrganizationId(organizationId);
        List<InspectionTemplateDTO> result = templates.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @Override
    @Transactional
    public Result<Void> enableInspectionTemplate(String templateId) {
        return updateTemplateStatus(templateId, "ACTIVE");
    }
    
    @Override
    @Transactional
    public Result<Void> disableInspectionTemplate(String templateId) {
        return updateTemplateStatus(templateId, "INACTIVE");
    }
    
    @Override
    @Transactional
    public Result<InspectionTemplateDTO> copyInspectionTemplate(String templateId, String newName) {
        if (!StringUtils.hasText(templateId)) {
            return Result.error("模板ID不能为空");
        }
        if (!StringUtils.hasText(newName)) {
            return Result.error("新模板名称不能为空");
        }
        
        InspectionTemplateDTO sourceTemplate = getInspectionTemplateById(templateId);
        if (sourceTemplate == null) {
            return Result.error("源模板不存在");
        }
        
        // 检查新名称是否已存在
        if (inspectionTemplateRepository.existsByName(newName, sourceTemplate.getOrganizationId())) {
            return Result.error("模板名称已存在");
        }
        
        // 创建新模板
        CreateInspectionTemplateRequest request = new CreateInspectionTemplateRequest();
        request.setName(newName);
        request.setDescription(sourceTemplate.getDescription() + " (复制)");
        request.setOrganizationId(sourceTemplate.getOrganizationId());
        request.setLevel(sourceTemplate.getLevel());
        request.setType(sourceTemplate.getType());
        request.setInspectionNodes(sourceTemplate.getInspectionNodes());
        
        return createInspectionTemplate(request);
    }
    
    @Override
    public Result<Void> validateInspectionTemplate(InspectionTemplateDTO template) {
        if (template == null) {
            return Result.error("模板信息不能为空");
        }
        
        if (!StringUtils.hasText(template.getName())) {
            return Result.error("模板名称不能为空");
        }
        
        if (!StringUtils.hasText(template.getOrganizationId())) {
            return Result.error("组织ID不能为空");
        }
        
        if (!StringUtils.hasText(template.getLevel())) {
            return Result.error("模板层级不能为空");
        }
        
        if (!StringUtils.hasText(template.getType())) {
            return Result.error("模板类型不能为空");
        }
        
        // 验证层级值
        if (!isValidLevel(template.getLevel())) {
            return Result.error("无效的模板层级");
        }
        
        // 验证类型值
        if (!isValidType(template.getType())) {
            return Result.error("无效的模板类型");
        }
        
        // 验证验收节点
        if (template.getInspectionNodes() != null) {
            for (InspectionNodeDTO node : template.getInspectionNodes()) {
                if (!StringUtils.hasText(node.getName())) {
                    return Result.error("验收节点名称不能为空");
                }
                if (!StringUtils.hasText(node.getNodeType())) {
                    return Result.error("验收节点类型不能为空");
                }
                if (!isValidNodeType(node.getNodeType())) {
                    return Result.error("无效的验收节点类型");
                }
            }
        }
        
        return Result.success();
    }
    
    // 私有方法
    
    private void saveInspectionNodes(String templateId, List<InspectionNodeDTO> nodeDTOs) {
        List<InspectionNode> nodes = nodeDTOs.stream().map(nodeDTO -> {
            InspectionNode node = new InspectionNode();
            node.setId(UUID.randomUUID().toString());
            node.setTemplateId(templateId);
            BeanUtils.copyProperties(nodeDTO, node);
            return node;
        }).collect(Collectors.toList());
        
        inspectionNodeRepository.batchInsert(nodes);
        
        // 保存验收标准
        for (int i = 0; i < nodeDTOs.size(); i++) {
            InspectionNodeDTO nodeDTO = nodeDTOs.get(i);
            if (nodeDTO.getInspectionStandards() != null && !nodeDTO.getInspectionStandards().isEmpty()) {
                saveInspectionStandards(nodes.get(i).getId(), nodeDTO.getInspectionStandards());
            }
        }
    }
    
    private void saveInspectionStandards(String nodeId, List<InspectionStandardDTO> standardDTOs) {
        List<InspectionStandard> standards = standardDTOs.stream().map(standardDTO -> {
            InspectionStandard standard = new InspectionStandard();
            standard.setId(UUID.randomUUID().toString());
            standard.setNodeId(nodeId);
            BeanUtils.copyProperties(standardDTO, standard);
            return standard;
        }).collect(Collectors.toList());
        
        inspectionStandardRepository.batchInsert(standards);
    }
    
    private InspectionTemplateDTO getInspectionTemplateById(String templateId) {
        InspectionTemplate template = inspectionTemplateRepository.findById(templateId);
        if (template == null) {
            return null;
        }
        
        return convertToDTO(template);
    }
    
    private InspectionTemplateDTO convertToDTO(InspectionTemplate template) {
        InspectionTemplateDTO dto = new InspectionTemplateDTO();
        BeanUtils.copyProperties(template, dto);
        
        // 查询验收节点
        List<InspectionNode> nodes = inspectionNodeRepository.findByTemplateId(template.getId());
        List<InspectionNodeDTO> nodeDTOs = nodes.stream().map(node -> {
            InspectionNodeDTO nodeDTO = new InspectionNodeDTO();
            BeanUtils.copyProperties(node, nodeDTO);
            
            // 查询验收标准
            List<InspectionStandard> standards = inspectionStandardRepository.findByNodeId(node.getId());
            List<InspectionStandardDTO> standardDTOs = standards.stream().map(standard -> {
                InspectionStandardDTO standardDTO = new InspectionStandardDTO();
                BeanUtils.copyProperties(standard, standardDTO);
                return standardDTO;
            }).collect(Collectors.toList());
            
            nodeDTO.setInspectionStandards(standardDTOs);
            return nodeDTO;
        }).collect(Collectors.toList());
        
        dto.setInspectionNodes(nodeDTOs);
        return dto;
    }
    
    private Result<Void> updateTemplateStatus(String templateId, String status) {
        if (!StringUtils.hasText(templateId)) {
            return Result.error("模板ID不能为空");
        }
        
        InspectionTemplate template = inspectionTemplateRepository.findById(templateId);
        if (template == null) {
            return Result.error("验收模板不存在");
        }
        
        template.setStatus(status);
        template.setUpdatedAt(LocalDateTime.now());
        inspectionTemplateRepository.update(template);
        
        return Result.success();
    }
    
    private boolean isValidLevel(String level) {
        return "WORKSHOP".equals(level) || "UNIT".equals(level) || "DEPARTMENT".equals(level);
    }
    
    private boolean isValidType(String type) {
        return "BLIND_PLATE_REMOVAL".equals(type) || "BLIND_PLATE_INSTALLATION".equals(type);
    }
    
    private boolean isValidNodeType(String nodeType) {
        return "SAFETY_BRIEFING".equals(nodeType) || 
               "NODE_INSPECTION".equals(nodeType) || 
               "COMPLETION_VERIFICATION".equals(nodeType);
    }
    
    // ==================== 人员指派管理实现 ====================
    
    @Override
    @Transactional
    public Result<WorkGroupDTO> createWorkGroup(CreateWorkGroupRequest request) {
        // 参数验证
        if (!StringUtils.hasText(request.getName())) {
            return Result.error("工作组名称不能为空");
        }
        if (!StringUtils.hasText(request.getCode())) {
            return Result.error("工作组编码不能为空");
        }
        if (!StringUtils.hasText(request.getType())) {
            return Result.error("工作组类型不能为空");
        }
        if (!StringUtils.hasText(request.getOrganizationId())) {
            return Result.error("所属组织ID不能为空");
        }
        if (!StringUtils.hasText(request.getLeaderId())) {
            return Result.error("组长用户ID不能为空");
        }
        
        // 检查工作组编码是否已存在
        if (workGroupRepository.existsByCode(request.getCode(), null)) {
            return Result.error("工作组编码已存在");
        }
        
        // 验证组长用户是否存在
        User leader = userRepository.selectById(request.getLeaderId());
        if (leader == null) {
            return Result.error("指定的组长用户不存在");
        }
        
        // 创建工作组
        WorkGroup workGroup = new WorkGroup();
        workGroup.setId(UUID.randomUUID().toString());
        workGroup.setName(request.getName());
        workGroup.setCode(request.getCode());
        workGroup.setDescription(request.getDescription());
        workGroup.setType(request.getType());
        workGroup.setOrganizationId(request.getOrganizationId());
        workGroup.setLeaderId(request.getLeaderId());
        workGroup.setSpecialty(request.getSpecialty());
        workGroup.setQualificationLevel(request.getQualificationLevel());
        workGroup.setStatus(1);
        workGroup.setCreatedAt(LocalDateTime.now());
        workGroup.setUpdatedAt(LocalDateTime.now());
        
        workGroupRepository.insert(workGroup);
        
        // 添加组长为成员
        WorkGroupMember leaderMember = new WorkGroupMember();
        leaderMember.setId(UUID.randomUUID().toString());
        leaderMember.setWorkGroupId(workGroup.getId());
        leaderMember.setUserId(request.getLeaderId());
        leaderMember.setRole("LEADER");
        leaderMember.setJoinedAt(LocalDateTime.now());
        leaderMember.setStatus(1);
        leaderMember.setCreatedAt(LocalDateTime.now());
        leaderMember.setUpdatedAt(LocalDateTime.now());
        
        workGroupMemberRepository.insert(leaderMember);
        
        // 添加初始成员
        if (request.getMemberUserIds() != null && !request.getMemberUserIds().isEmpty()) {
            addWorkGroupMembers(workGroup.getId(), request.getMemberUserIds());
        }
        
        // 查询完整的工作组信息
        WorkGroupDTO result = getWorkGroupById(workGroup.getId());
        return Result.success(result);
    }
    
    @Override
    @Transactional
    public Result<WorkGroupDTO> updateWorkGroup(String workGroupId, WorkGroupDTO workGroup) {
        if (!StringUtils.hasText(workGroupId)) {
            return Result.error("工作组ID不能为空");
        }
        
        WorkGroup existingWorkGroup = workGroupRepository.selectById(workGroupId);
        if (existingWorkGroup == null) {
            return Result.error("工作组不存在");
        }
        
        // 检查工作组编码是否已存在（排除当前工作组）
        if (workGroupRepository.existsByCode(workGroup.getCode(), workGroupId)) {
            return Result.error("工作组编码已存在");
        }
        
        // 更新工作组信息
        existingWorkGroup.setName(workGroup.getName());
        existingWorkGroup.setCode(workGroup.getCode());
        existingWorkGroup.setDescription(workGroup.getDescription());
        existingWorkGroup.setType(workGroup.getType());
        existingWorkGroup.setLeaderId(workGroup.getLeaderId());
        existingWorkGroup.setSpecialty(workGroup.getSpecialty());
        existingWorkGroup.setQualificationLevel(workGroup.getQualificationLevel());
        existingWorkGroup.setStatus(workGroup.getStatus());
        existingWorkGroup.setUpdatedAt(LocalDateTime.now());
        
        workGroupRepository.updateById(existingWorkGroup);
        
        WorkGroupDTO result = getWorkGroupById(workGroupId);
        return Result.success(result);
    }
    
    @Override
    @Transactional
    public Result<Void> deleteWorkGroup(String workGroupId) {
        if (!StringUtils.hasText(workGroupId)) {
            return Result.error("工作组ID不能为空");
        }
        
        WorkGroup workGroup = workGroupRepository.selectById(workGroupId);
        if (workGroup == null) {
            return Result.error("工作组不存在");
        }
        
        // 检查是否有正在进行的指派
        List<PersonnelAssignment> activeAssignments = personnelAssignmentRepository.findByWorkGroupId(workGroupId);
        if (!activeAssignments.isEmpty()) {
            boolean hasActiveAssignment = activeAssignments.stream()
                    .anyMatch(assignment -> "ASSIGNED".equals(assignment.getStatus()) || 
                                          "ACCEPTED".equals(assignment.getStatus()));
            if (hasActiveAssignment) {
                return Result.error("工作组存在正在进行的人员指派，无法删除");
            }
        }
        
        // 删除工作组成员
        workGroupMemberRepository.deleteByWorkGroupId(workGroupId);
        
        // 删除工作组
        workGroupRepository.deleteById(workGroupId);
        
        return Result.success();
    }
    
    @Override
    public Result<WorkGroupDTO> getWorkGroup(String workGroupId) {
        if (!StringUtils.hasText(workGroupId)) {
            return Result.error("工作组ID不能为空");
        }
        
        WorkGroupDTO workGroup = getWorkGroupById(workGroupId);
        if (workGroup == null) {
            return Result.error("工作组不存在");
        }
        
        return Result.success(workGroup);
    }
    
    @Override
    public Result<List<WorkGroupDTO>> getWorkGroups(WorkGroupQueryRequest request) {
        List<WorkGroup> workGroups = workGroupRepository.selectList(null); // 简化实现，实际应根据查询条件
        List<WorkGroupDTO> result = workGroups.stream()
                .map(this::convertWorkGroupToDTO)
                .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @Override
    @Transactional
    public Result<Void> addWorkGroupMembers(String workGroupId, List<String> userIds) {
        if (!StringUtils.hasText(workGroupId)) {
            return Result.error("工作组ID不能为空");
        }
        if (userIds == null || userIds.isEmpty()) {
            return Result.error("用户ID列表不能为空");
        }
        
        WorkGroup workGroup = workGroupRepository.selectById(workGroupId);
        if (workGroup == null) {
            return Result.error("工作组不存在");
        }
        
        List<WorkGroupMember> members = userIds.stream()
                .filter(userId -> workGroupMemberRepository.findByWorkGroupIdAndUserId(workGroupId, userId) == null)
                .map(userId -> {
                    WorkGroupMember member = new WorkGroupMember();
                    member.setId(UUID.randomUUID().toString());
                    member.setWorkGroupId(workGroupId);
                    member.setUserId(userId);
                    member.setRole("MEMBER");
                    member.setJoinedAt(LocalDateTime.now());
                    member.setStatus(1);
                    member.setCreatedAt(LocalDateTime.now());
                    member.setUpdatedAt(LocalDateTime.now());
                    return member;
                })
                .collect(Collectors.toList());
        
        if (!members.isEmpty()) {
            workGroupMemberRepository.batchInsert(members);
        }
        
        return Result.success();
    }
    
    @Override
    @Transactional
    public Result<Void> removeWorkGroupMembers(String workGroupId, List<String> userIds) {
        if (!StringUtils.hasText(workGroupId)) {
            return Result.error("工作组ID不能为空");
        }
        if (userIds == null || userIds.isEmpty()) {
            return Result.error("用户ID列表不能为空");
        }
        
        WorkGroup workGroup = workGroupRepository.selectById(workGroupId);
        if (workGroup == null) {
            return Result.error("工作组不存在");
        }
        
        // 不能移除组长
        if (userIds.contains(workGroup.getLeaderId())) {
            return Result.error("不能移除工作组组长");
        }
        
        for (String userId : userIds) {
            WorkGroupMember member = workGroupMemberRepository.findByWorkGroupIdAndUserId(workGroupId, userId);
            if (member != null) {
                workGroupMemberRepository.deleteById(member.getId());
            }
        }
        
        return Result.success();
    }
    
    @Override
    @Transactional
    public Result<List<PersonnelAssignmentDTO>> assignPersonnel(PersonnelAssignmentRequest request) {
        // 参数验证
        if (request.getAssignments() == null || request.getAssignments().isEmpty()) {
            return Result.error("指派信息不能为空");
        }
        
        List<String> planIds = request.getBlindPlatePlanIds();
        
        // 如果指定了工作包ID，获取该工作包下的所有计划
        if (StringUtils.hasText(request.getWorkPackageId()) && (planIds == null || planIds.isEmpty())) {
            List<BlindPlatePlan> plans = blindPlatePlanRepository.findByWorkPackageId(request.getWorkPackageId());
            planIds = plans.stream().map(BlindPlatePlan::getId).collect(Collectors.toList());
        }
        
        if (planIds == null || planIds.isEmpty()) {
            return Result.error("未指定要指派的盲板计划");
        }
        
        List<PersonnelAssignment> assignments = new ArrayList<>();
        
        for (String planId : planIds) {
            for (PersonnelAssignmentRequest.AssignmentInfo assignmentInfo : request.getAssignments()) {
                // 验证用户是否存在
                User user = userRepository.selectById(assignmentInfo.getAssignedUserId());
                if (user == null) {
                    return Result.error("指派用户不存在: " + assignmentInfo.getAssignedUserId());
                }
                
                // 验证是否已经指派
                if (personnelAssignmentRepository.existsByBlindPlatePlanIdAndAssignedUserIdAndAssignmentType(
                        planId, assignmentInfo.getAssignedUserId(), assignmentInfo.getAssignmentType())) {
                    continue; // 跳过已存在的指派
                }
                
                // 验证人员资质
                if (StringUtils.hasText(assignmentInfo.getQualificationRequirement()) ||
                    StringUtils.hasText(assignmentInfo.getSpecialtyRequirement())) {
                    Result<Boolean> qualificationResult = validatePersonnelQualification(
                            assignmentInfo.getAssignedUserId(),
                            assignmentInfo.getQualificationRequirement(),
                            assignmentInfo.getSpecialtyRequirement(),
                            "BLIND_PLATE");
                    if (!qualificationResult.getData()) {
                        return Result.error("用户 " + user.getRealName() + " 不满足资质要求");
                    }
                }
                
                PersonnelAssignment assignment = new PersonnelAssignment();
                assignment.setId(UUID.randomUUID().toString());
                assignment.setBlindPlatePlanId(planId);
                assignment.setWorkPackageId(request.getWorkPackageId());
                assignment.setAssignedUserId(assignmentInfo.getAssignedUserId());
                assignment.setWorkGroupId(assignmentInfo.getWorkGroupId());
                assignment.setAssignmentType(assignmentInfo.getAssignmentType());
                assignment.setAssignmentRole(assignmentInfo.getAssignmentRole());
                assignment.setSpecialtyRequirement(assignmentInfo.getSpecialtyRequirement());
                assignment.setQualificationRequirement(assignmentInfo.getQualificationRequirement());
                assignment.setStartTime(assignmentInfo.getStartTime());
                assignment.setEndTime(assignmentInfo.getEndTime());
                assignment.setStatus("ASSIGNED");
                assignment.setRemarks(assignmentInfo.getRemarks());
                assignment.setAssignedAt(LocalDateTime.now());
                assignment.setCreatedAt(LocalDateTime.now());
                assignment.setUpdatedAt(LocalDateTime.now());
                
                assignments.add(assignment);
            }
        }
        
        if (!assignments.isEmpty()) {
            personnelAssignmentRepository.batchInsert(assignments);
        }
        
        List<PersonnelAssignmentDTO> result = assignments.stream()
                .map(this::convertPersonnelAssignmentToDTO)
                .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @Override
    @Transactional
    public Result<Void> cancelPersonnelAssignment(String assignmentId) {
        if (!StringUtils.hasText(assignmentId)) {
            return Result.error("指派ID不能为空");
        }
        
        PersonnelAssignment assignment = personnelAssignmentRepository.selectById(assignmentId);
        if (assignment == null) {
            return Result.error("人员指派不存在");
        }
        
        if ("COMPLETED".equals(assignment.getStatus())) {
            return Result.error("已完成的指派无法取消");
        }
        
        personnelAssignmentRepository.deleteById(assignmentId);
        return Result.success();
    }
    
    @Override
    @Transactional
    public Result<Void> batchCancelPersonnelAssignment(List<String> assignmentIds) {
        if (assignmentIds == null || assignmentIds.isEmpty()) {
            return Result.error("指派ID列表不能为空");
        }
        
        for (String assignmentId : assignmentIds) {
            Result<Void> result = cancelPersonnelAssignment(assignmentId);
            if (!result.isSuccess()) {
                return result;
            }
        }
        
        return Result.success();
    }
    
    @Override
    public Result<List<PersonnelAssignmentDTO>> getPersonnelAssignments(PersonnelAssignmentQueryRequest request) {
        List<PersonnelAssignment> assignments = personnelAssignmentRepository.selectList(null); // 简化实现
        List<PersonnelAssignmentDTO> result = assignments.stream()
                .map(this::convertPersonnelAssignmentToDTO)
                .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @Override
    public Result<List<PersonnelAssignmentDTO>> getPersonnelAssignmentsByPlan(String blindPlatePlanId) {
        if (!StringUtils.hasText(blindPlatePlanId)) {
            return Result.error("盲板计划ID不能为空");
        }
        
        List<PersonnelAssignment> assignments = personnelAssignmentRepository.findByBlindPlatePlanId(blindPlatePlanId);
        List<PersonnelAssignmentDTO> result = assignments.stream()
                .map(this::convertPersonnelAssignmentToDTO)
                .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @Override
    public Result<List<PersonnelAssignmentDTO>> getPersonnelAssignmentsByWorkPackage(String workPackageId) {
        if (!StringUtils.hasText(workPackageId)) {
            return Result.error("工作包ID不能为空");
        }
        
        List<PersonnelAssignment> assignments = personnelAssignmentRepository.findByWorkPackageId(workPackageId);
        List<PersonnelAssignmentDTO> result = assignments.stream()
                .map(this::convertPersonnelAssignmentToDTO)
                .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @Override
    public Result<List<PersonnelQualificationDTO>> getUserQualifications(String userId) {
        if (!StringUtils.hasText(userId)) {
            return Result.error("用户ID不能为空");
        }
        
        List<PersonnelQualification> qualifications = personnelQualificationRepository.findByUserId(userId);
        List<PersonnelQualificationDTO> result = qualifications.stream()
                .map(this::convertPersonnelQualificationToDTO)
                .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @Override
    public Result<List<PersonnelQualificationDTO>> getPersonnelQualifications(PersonnelQualificationQueryRequest request) {
        List<PersonnelQualification> qualifications = personnelQualificationRepository.selectList(null); // 简化实现
        List<PersonnelQualificationDTO> result = qualifications.stream()
                .map(this::convertPersonnelQualificationToDTO)
                .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @Override
    public Result<Boolean> validatePersonnelQualification(String userId, String qualificationType, String specialty, String workType) {
        if (!StringUtils.hasText(userId)) {
            return Result.error("用户ID不能为空");
        }
        
        List<PersonnelQualification> qualifications = personnelQualificationRepository.findByUserId(userId);
        
        boolean isValid = qualifications.stream().anyMatch(qualification -> {
            boolean typeMatch = !StringUtils.hasText(qualificationType) || 
                              qualificationType.equals(qualification.getQualificationType());
            boolean specialtyMatch = !StringUtils.hasText(specialty) || 
                                   specialty.equals(qualification.getSpecialty());
            boolean workTypeMatch = !StringUtils.hasText(workType) || 
                                  workType.equals(qualification.getWorkType());
            boolean notExpired = qualification.getExpiryDate() == null || 
                               qualification.getExpiryDate().isAfter(LocalDate.now());
            boolean active = "ACTIVE".equals(qualification.getStatus());
            
            return typeMatch && specialtyMatch && workTypeMatch && notExpired && active;
        });
        
        return Result.success(isValid);
    }
    
    @Override
    public Result<List<PersonnelQualificationDTO>> getExpiringSoonQualifications(int days) {
        LocalDate cutoffDate = LocalDate.now().plusDays(days);
        List<PersonnelQualification> qualifications = personnelQualificationRepository.findExpiringSoon(cutoffDate);
        List<PersonnelQualificationDTO> result = qualifications.stream()
                .map(this::convertPersonnelQualificationToDTO)
                .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @Override
    @Transactional
    public Result<Void> acceptPersonnelAssignment(String assignmentId) {
        return updatePersonnelAssignmentStatus(assignmentId, "ACCEPTED");
    }
    
    @Override
    @Transactional
    public Result<Void> rejectPersonnelAssignment(String assignmentId, String reason) {
        if (!StringUtils.hasText(assignmentId)) {
            return Result.error("指派ID不能为空");
        }
        
        PersonnelAssignment assignment = personnelAssignmentRepository.selectById(assignmentId);
        if (assignment == null) {
            return Result.error("人员指派不存在");
        }
        
        assignment.setStatus("REJECTED");
        assignment.setRemarks(reason);
        assignment.setUpdatedAt(LocalDateTime.now());
        
        personnelAssignmentRepository.updateById(assignment);
        return Result.success();
    }
    
    @Override
    @Transactional
    public Result<Void> completePersonnelAssignment(String assignmentId) {
        return updatePersonnelAssignmentStatus(assignmentId, "COMPLETED");
    }
    
    // ==================== 现场验收和电子签名实现 ====================
    
    @Override
    @Transactional
    public Result<InspectionRecordDTO> submitInspection(SubmitInspectionRequest request) {
        // 参数验证
        if (!StringUtils.hasText(request.getBlindPlatePlanId())) {
            return Result.error("盲板计划ID不能为空");
        }
        if (!StringUtils.hasText(request.getInspectorUserId())) {
            return Result.error("验收人员ID不能为空");
        }
        if (!StringUtils.hasText(request.getInspectionType())) {
            return Result.error("验收类型不能为空");
        }
        if (!StringUtils.hasText(request.getInspectionResult())) {
            return Result.error("验收结果不能为空");
        }
        
        // 验证盲板计划是否存在
        BlindPlatePlan plan = blindPlatePlanRepository.selectById(request.getBlindPlatePlanId());
        if (plan == null) {
            return Result.error("盲板计划不存在");
        }
        
        // 验证验收人员是否存在
        User inspector = userRepository.selectById(request.getInspectorUserId());
        if (inspector == null) {
            return Result.error("验收人员不存在");
        }
        
        // 验证电子签名
        if (StringUtils.hasText(request.getSignatureData())) {
            Result<Boolean> signatureValidation = validateElectronicSignature(
                request.getSignatureData(), 
                request.getInspectorUserId(), 
                request.getSignatureDeviceInfo()
            );
            if (!signatureValidation.getData()) {
                return Result.error("电子签名验证失败");
            }
        }
        
        // 创建验收记录
        InspectionRecord inspectionRecord = new InspectionRecord();
        inspectionRecord.setId(UUID.randomUUID().toString());
        inspectionRecord.setBlindPlatePlanId(request.getBlindPlatePlanId());
        inspectionRecord.setWorkPackageId(request.getWorkPackageId());
        inspectionRecord.setInspectionNodeId(request.getInspectionNodeId());
        inspectionRecord.setInspectionType(request.getInspectionType());
        inspectionRecord.setInspectorUserId(request.getInspectorUserId());
        inspectionRecord.setInspectorName(inspector.getRealName());
        inspectionRecord.setInspectionResult(request.getInspectionResult());
        inspectionRecord.setRemarks(request.getRemarks());
        inspectionRecord.setInspectionTime(request.getInspectionTime() != null ? 
            request.getInspectionTime() : LocalDateTime.now());
        inspectionRecord.setLocation(request.getLocation());
        inspectionRecord.setQrCode(request.getQrCode());
        inspectionRecord.setStatus("SUBMITTED");
        
        // 设置电子签名信息
        if (StringUtils.hasText(request.getSignatureData())) {
            inspectionRecord.setSignatureData(request.getSignatureData());
            inspectionRecord.setSignatureType(request.getSignatureType());
            inspectionRecord.setSignatureTime(LocalDateTime.now());
            inspectionRecord.setSignatureDeviceInfo(request.getSignatureDeviceInfo());
            inspectionRecord.setSignatureIpAddress(request.getSignatureIpAddress());
        }
        
        inspectionRecord.setCreatedAt(LocalDateTime.now());
        inspectionRecord.setUpdatedAt(LocalDateTime.now());
        
        // 保存验收记录
        inspectionRecordRepository.insert(inspectionRecord);
        
        // 保存照片信息
        if (request.getPhotos() != null && !request.getPhotos().isEmpty()) {
            saveInspectionPhotos(inspectionRecord.getId(), request.getPhotos());
        }
        
        // 保存验收标准检查结果
        if (request.getStandardResults() != null && !request.getStandardResults().isEmpty()) {
            saveInspectionStandardResults(inspectionRecord.getId(), request.getStandardResults(), request.getInspectorUserId());
        }
        
        // 查询完整的验收记录信息
        InspectionRecordDTO result = getInspectionRecordById(inspectionRecord.getId());
        return Result.success(result);
    }
    
    @Override
    public Result<InspectionRecordDTO> getInspectionRecord(String inspectionRecordId) {
        if (!StringUtils.hasText(inspectionRecordId)) {
            return Result.error("验收记录ID不能为空");
        }
        
        InspectionRecordDTO inspectionRecord = getInspectionRecordById(inspectionRecordId);
        if (inspectionRecord == null) {
            return Result.error("验收记录不存在");
        }
        
        return Result.success(inspectionRecord);
    }
    
    @Override
    public Result<List<InspectionRecordDTO>> getInspectionRecordsByPlan(String blindPlatePlanId) {
        if (!StringUtils.hasText(blindPlatePlanId)) {
            return Result.error("盲板计划ID不能为空");
        }
        
        List<InspectionRecord> records = inspectionRecordRepository.findByBlindPlatePlanId(blindPlatePlanId);
        List<InspectionRecordDTO> result = records.stream()
                .map(this::convertInspectionRecordToDTO)
                .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @Override
    public Result<List<InspectionRecordDTO>> getInspectionRecordsByWorkPackage(String workPackageId) {
        if (!StringUtils.hasText(workPackageId)) {
            return Result.error("工作包ID不能为空");
        }
        
        List<InspectionRecord> records = inspectionRecordRepository.findByWorkPackageId(workPackageId);
        List<InspectionRecordDTO> result = records.stream()
                .map(this::convertInspectionRecordToDTO)
                .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @Override
    public Result<List<InspectionRecordDTO>> getInspectionRecordsByInspector(String inspectorUserId) {
        if (!StringUtils.hasText(inspectorUserId)) {
            return Result.error("验收人员ID不能为空");
        }
        
        List<InspectionRecord> records = inspectionRecordRepository.findByInspectorUserId(inspectorUserId);
        List<InspectionRecordDTO> result = records.stream()
                .map(this::convertInspectionRecordToDTO)
                .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @Override
    public Result<Boolean> validateElectronicSignature(String signatureData, String userId, String deviceInfo) {
        if (!StringUtils.hasText(signatureData)) {
            return Result.error("签名数据不能为空");
        }
        if (!StringUtils.hasText(userId)) {
            return Result.error("用户ID不能为空");
        }
        
        // 验证用户是否存在
        User user = userRepository.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        // 简化的签名验证逻辑
        // 实际实现中应该包含更复杂的签名验证算法
        boolean isValid = signatureData.length() > 10 && // 签名数据长度检查
                         signatureData.startsWith("data:image/") && // 签名格式检查
                         StringUtils.hasText(deviceInfo); // 设备信息检查
        
        return Result.success(isValid);
    }
    
    @Override
    @Transactional
    public Result<Void> updateInspectionRecordStatus(String inspectionRecordId, String status) {
        if (!StringUtils.hasText(inspectionRecordId)) {
            return Result.error("验收记录ID不能为空");
        }
        if (!StringUtils.hasText(status)) {
            return Result.error("状态不能为空");
        }
        
        InspectionRecord inspectionRecord = inspectionRecordRepository.selectById(inspectionRecordId);
        if (inspectionRecord == null) {
            return Result.error("验收记录不存在");
        }
        
        inspectionRecord.setStatus(status);
        inspectionRecord.setUpdatedAt(LocalDateTime.now());
        
        inspectionRecordRepository.updateById(inspectionRecord);
        return Result.success();
    }
    
    @Override
    @Transactional
    public Result<Void> deleteInspectionRecord(String inspectionRecordId) {
        if (!StringUtils.hasText(inspectionRecordId)) {
            return Result.error("验收记录ID不能为空");
        }
        
        InspectionRecord inspectionRecord = inspectionRecordRepository.selectById(inspectionRecordId);
        if (inspectionRecord == null) {
            return Result.error("验收记录不存在");
        }
        
        // 删除相关的照片标注
        List<InspectionPhoto> photos = inspectionPhotoRepository.findByInspectionRecordId(inspectionRecordId);
        for (InspectionPhoto photo : photos) {
            photoAnnotationRepository.deleteByPhotoId(photo.getId());
        }
        
        // 删除照片
        inspectionPhotoRepository.deleteByInspectionRecordId(inspectionRecordId);
        
        // 删除验收标准检查结果
        inspectionStandardResultRepository.deleteByInspectionRecordId(inspectionRecordId);
        
        // 删除验收记录
        inspectionRecordRepository.deleteById(inspectionRecordId);
        
        return Result.success();
    }
    
    @Override
    public Result<InspectionRecordDTO> getInspectionRecordByQrCode(String qrCode) {
        if (!StringUtils.hasText(qrCode)) {
            return Result.error("二维码不能为空");
        }
        
        InspectionRecord inspectionRecord = inspectionRecordRepository.findByQrCode(qrCode);
        if (inspectionRecord == null) {
            return Result.error("未找到对应的验收记录");
        }
        
        InspectionRecordDTO result = convertInspectionRecordToDTO(inspectionRecord);
        return Result.success(result);
    }
    
    @Override
    @Transactional
    public Result<PhotoAnnotationDTO> addPhotoAnnotation(String photoId, PhotoAnnotationDTO annotation) {
        if (!StringUtils.hasText(photoId)) {
            return Result.error("照片ID不能为空");
        }
        if (annotation == null) {
            return Result.error("标注信息不能为空");
        }
        
        // 验证照片是否存在
        InspectionPhoto photo = inspectionPhotoRepository.selectById(photoId);
        if (photo == null) {
            return Result.error("照片不存在");
        }
        
        // 创建标注
        PhotoAnnotation photoAnnotation = new PhotoAnnotation();
        photoAnnotation.setId(UUID.randomUUID().toString());
        photoAnnotation.setPhotoId(photoId);
        BeanUtils.copyProperties(annotation, photoAnnotation);
        photoAnnotation.setCreatedAt(LocalDateTime.now());
        photoAnnotation.setUpdatedAt(LocalDateTime.now());
        
        photoAnnotationRepository.insert(photoAnnotation);
        
        PhotoAnnotationDTO result = convertPhotoAnnotationToDTO(photoAnnotation);
        return Result.success(result);
    }
    
    @Override
    @Transactional
    public Result<PhotoAnnotationDTO> updatePhotoAnnotation(String annotationId, PhotoAnnotationDTO annotation) {
        if (!StringUtils.hasText(annotationId)) {
            return Result.error("标注ID不能为空");
        }
        if (annotation == null) {
            return Result.error("标注信息不能为空");
        }
        
        PhotoAnnotation existingAnnotation = photoAnnotationRepository.selectById(annotationId);
        if (existingAnnotation == null) {
            return Result.error("标注不存在");
        }
        
        // 更新标注信息
        BeanUtils.copyProperties(annotation, existingAnnotation, "id", "photoId", "createdAt", "createdBy");
        existingAnnotation.setUpdatedAt(LocalDateTime.now());
        
        photoAnnotationRepository.updateById(existingAnnotation);
        
        PhotoAnnotationDTO result = convertPhotoAnnotationToDTO(existingAnnotation);
        return Result.success(result);
    }
    
    @Override
    @Transactional
    public Result<Void> deletePhotoAnnotation(String annotationId) {
        if (!StringUtils.hasText(annotationId)) {
            return Result.error("标注ID不能为空");
        }
        
        PhotoAnnotation annotation = photoAnnotationRepository.selectById(annotationId);
        if (annotation == null) {
            return Result.error("标注不存在");
        }
        
        photoAnnotationRepository.deleteById(annotationId);
        return Result.success();
    }
    
    @Override
    public Result<List<PhotoAnnotationDTO>> getPhotoAnnotations(String photoId) {
        if (!StringUtils.hasText(photoId)) {
            return Result.error("照片ID不能为空");
        }
        
        List<PhotoAnnotation> annotations = photoAnnotationRepository.findByPhotoId(photoId);
        List<PhotoAnnotationDTO> result = annotations.stream()
                .map(this::convertPhotoAnnotationToDTO)
                .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    // ==================== 私有辅助方法 ====================
    
    private void saveInspectionPhotos(String inspectionRecordId, List<SubmitInspectionRequest.InspectionPhotoRequest> photoRequests) {
        List<InspectionPhoto> photos = photoRequests.stream().map(photoRequest -> {
            InspectionPhoto photo = new InspectionPhoto();
            photo.setId(UUID.randomUUID().toString());
            photo.setInspectionRecordId(inspectionRecordId);
            BeanUtils.copyProperties(photoRequest, photo);
            photo.setCreatedAt(LocalDateTime.now());
            photo.setUpdatedAt(LocalDateTime.now());
            return photo;
        }).collect(Collectors.toList());
        
        inspectionPhotoRepository.batchInsert(photos);
        
        // 保存照片标注
        for (int i = 0; i < photoRequests.size(); i++) {
            SubmitInspectionRequest.InspectionPhotoRequest photoRequest = photoRequests.get(i);
            if (photoRequest.getAnnotations() != null && !photoRequest.getAnnotations().isEmpty()) {
                savePhotoAnnotations(photos.get(i).getId(), photoRequest.getAnnotations());
            }
        }
    }
    
    private void savePhotoAnnotations(String photoId, List<SubmitInspectionRequest.PhotoAnnotationRequest> annotationRequests) {
        List<PhotoAnnotation> annotations = annotationRequests.stream().map(annotationRequest -> {
            PhotoAnnotation annotation = new PhotoAnnotation();
            annotation.setId(UUID.randomUUID().toString());
            annotation.setPhotoId(photoId);
            BeanUtils.copyProperties(annotationRequest, annotation);
            annotation.setCreatedAt(LocalDateTime.now());
            annotation.setUpdatedAt(LocalDateTime.now());
            return annotation;
        }).collect(Collectors.toList());
        
        photoAnnotationRepository.batchInsert(annotations);
    }
    
    private void saveInspectionStandardResults(String inspectionRecordId, 
            List<SubmitInspectionRequest.InspectionStandardResultRequest> resultRequests, String checkedBy) {
        List<InspectionStandardResult> results = resultRequests.stream().map(resultRequest -> {
            InspectionStandardResult result = new InspectionStandardResult();
            result.setId(UUID.randomUUID().toString());
            result.setInspectionRecordId(inspectionRecordId);
            BeanUtils.copyProperties(resultRequest, result);
            result.setCheckedBy(checkedBy);
            result.setCheckedAt(LocalDateTime.now());
            result.setCreatedAt(LocalDateTime.now());
            result.setUpdatedAt(LocalDateTime.now());
            
            // 从验收标准中获取标准名称和描述
            if (StringUtils.hasText(resultRequest.getInspectionStandardId())) {
                InspectionStandard standard = inspectionStandardRepository.findById(resultRequest.getInspectionStandardId());
                if (standard != null) {
                    result.setStandardName(standard.getName());
                    result.setStandardDescription(standard.getDescription());
                }
            }
            
            return result;
        }).collect(Collectors.toList());
        
        inspectionStandardResultRepository.batchInsert(results);
    }
    
    private InspectionRecordDTO getInspectionRecordById(String inspectionRecordId) {
        InspectionRecord inspectionRecord = inspectionRecordRepository.selectById(inspectionRecordId);
        if (inspectionRecord == null) {
            return null;
        }
        
        return convertInspectionRecordToDTO(inspectionRecord);
    }
    
    private InspectionRecordDTO convertInspectionRecordToDTO(InspectionRecord inspectionRecord) {
        InspectionRecordDTO dto = new InspectionRecordDTO();
        BeanUtils.copyProperties(inspectionRecord, dto);
        
        // 查询照片信息
        List<InspectionPhoto> photos = inspectionPhotoRepository.findByInspectionRecordId(inspectionRecord.getId());
        List<InspectionPhotoDTO> photoDTOs = photos.stream().map(photo -> {
            InspectionPhotoDTO photoDTO = new InspectionPhotoDTO();
            BeanUtils.copyProperties(photo, photoDTO);
            
            // 查询照片标注
            List<PhotoAnnotation> annotations = photoAnnotationRepository.findByPhotoId(photo.getId());
            List<PhotoAnnotationDTO> annotationDTOs = annotations.stream().map(this::convertPhotoAnnotationToDTO)
                    .collect(Collectors.toList());
            photoDTO.setAnnotations(annotationDTOs);
            
            return photoDTO;
        }).collect(Collectors.toList());
        
        dto.setPhotos(photoDTOs);
        
        // 查询验收标准检查结果
        List<InspectionStandardResult> standardResults = inspectionStandardResultRepository.findByInspectionRecordId(inspectionRecord.getId());
        List<InspectionStandardResultDTO> standardResultDTOs = standardResults.stream().map(result -> {
            InspectionStandardResultDTO resultDTO = new InspectionStandardResultDTO();
            BeanUtils.copyProperties(result, resultDTO);
            return resultDTO;
        }).collect(Collectors.toList());
        
        dto.setStandardResults(standardResultDTOs);
        
        return dto;
    }
    
    private PhotoAnnotationDTO convertPhotoAnnotationToDTO(PhotoAnnotation annotation) {
        PhotoAnnotationDTO dto = new PhotoAnnotationDTO();
        BeanUtils.copyProperties(annotation, dto);
        return dto;
    }
    
    private Result<Void> updatePersonnelAssignmentStatus(String assignmentId, String status) {
        if (!StringUtils.hasText(assignmentId)) {
            return Result.error("指派ID不能为空");
        }
        
        PersonnelAssignment assignment = personnelAssignmentRepository.selectById(assignmentId);
        if (assignment == null) {
            return Result.error("人员指派不存在");
        }
        
        assignment.setStatus(status);
        assignment.setUpdatedAt(LocalDateTime.now());
        
        personnelAssignmentRepository.updateById(assignment);
        return Result.success();
    }
    
    private WorkGroupDTO getWorkGroupById(String workGroupId) {
        WorkGroup workGroup = workGroupRepository.selectById(workGroupId);
        if (workGroup == null) {
            return null;
        }
        
        return convertWorkGroupToDTO(workGroup);
    }
    
    private WorkGroupDTO convertWorkGroupToDTO(WorkGroup workGroup) {
        WorkGroupDTO dto = new WorkGroupDTO();
        BeanUtils.copyProperties(workGroup, dto);
        
        // 查询工作组成员
        List<WorkGroupMember> members = workGroupMemberRepository.findByWorkGroupId(workGroup.getId());
        List<WorkGroupMemberDTO> memberDTOs = members.stream().map(member -> {
            WorkGroupMemberDTO memberDTO = new WorkGroupMemberDTO();
            BeanUtils.copyProperties(member, memberDTO);
            
            // 查询用户信息
            User user = userRepository.selectById(member.getUserId());
            if (user != null) {
                memberDTO.setUserName(user.getUsername());
                memberDTO.setRealName(user.getRealName());
            }
            
            return memberDTO;
        }).collect(Collectors.toList());
        
        dto.setMembers(memberDTOs);
        return dto;
    }
    
    private PersonnelAssignmentDTO convertPersonnelAssignmentToDTO(PersonnelAssignment assignment) {
        PersonnelAssignmentDTO dto = new PersonnelAssignmentDTO();
        BeanUtils.copyProperties(assignment, dto);
        
        // 查询用户信息
        User user = userRepository.selectById(assignment.getAssignedUserId());
        if (user != null) {
            dto.setAssignedUserName(user.getUsername());
            dto.setAssignedUserRealName(user.getRealName());
        }
        
        // 查询工作组信息
        if (StringUtils.hasText(assignment.getWorkGroupId())) {
            WorkGroup workGroup = workGroupRepository.selectById(assignment.getWorkGroupId());
            if (workGroup != null) {
                dto.setWorkGroupName(workGroup.getName());
            }
        }
        
        return dto;
    }
    
    private PersonnelQualificationDTO convertPersonnelQualificationToDTO(PersonnelQualification qualification) {
        PersonnelQualificationDTO dto = new PersonnelQualificationDTO();
        BeanUtils.copyProperties(qualification, dto);
        
        // 查询用户信息
        User user = userRepository.selectById(qualification.getUserId());
        if (user != null) {
            dto.setUserName(user.getUsername());
            dto.setRealName(user.getRealName());
        }
        
        return dto;
        }
        
        List<PersonnelAssignment> assignments = personnelAssignmentRepository.findByWorkPackageId(workPackageId);
        List<PersonnelAssignmentDTO> result = assignments.stream()
                .map(this::convertPersonnelAssignmentToDTO)
                .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @Override
    public Result<List<PersonnelQualificationDTO>> getUserQualifications(String userId) {
        if (!StringUtils.hasText(userId)) {
            return Result.error("用户ID不能为空");
        }
        
        List<PersonnelQualification> qualifications = personnelQualificationRepository.findByUserId(userId);
        List<PersonnelQualificationDTO> result = qualifications.stream()
                .map(this::convertPersonnelQualificationToDTO)
                .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @Override
    public Result<List<PersonnelQualificationDTO>> getPersonnelQualifications(PersonnelQualificationQueryRequest request) {
        List<PersonnelQualification> qualifications = personnelQualificationRepository.selectList(null); // 简化实现
        List<PersonnelQualificationDTO> result = qualifications.stream()
                .map(this::convertPersonnelQualificationToDTO)
                .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @Override
    public Result<Boolean> validatePersonnelQualification(String userId, String qualificationType, String specialty, String workType) {
        if (!StringUtils.hasText(userId)) {
            return Result.error("用户ID不能为空");
        }
        
        boolean hasQualification = personnelQualificationRepository.hasValidQualification(
                userId, qualificationType, specialty, workType);
        
        return Result.success(hasQualification);
    }
    
    @Override
    public Result<List<PersonnelQualificationDTO>> getExpiringSoonQualifications(int days) {
        List<PersonnelQualification> qualifications = personnelQualificationRepository.findExpiringSoon(days);
        List<PersonnelQualificationDTO> result = qualifications.stream()
                .map(this::convertPersonnelQualificationToDTO)
                .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @Override
    @Transactional
    public Result<Void> acceptPersonnelAssignment(String assignmentId) {
        return updateAssignmentStatus(assignmentId, "ACCEPTED");
    }
    
    @Override
    @Transactional
    public Result<Void> rejectPersonnelAssignment(String assignmentId, String reason) {
        if (!StringUtils.hasText(assignmentId)) {
            return Result.error("指派ID不能为空");
        }
        
        PersonnelAssignment assignment = personnelAssignmentRepository.selectById(assignmentId);
        if (assignment == null) {
            return Result.error("人员指派不存在");
        }
        
        assignment.setStatus("REJECTED");
        assignment.setRemarks(StringUtils.hasText(reason) ? reason : assignment.getRemarks());
        assignment.setUpdatedAt(LocalDateTime.now());
        
        personnelAssignmentRepository.updateById(assignment);
        return Result.success();
    }
    
    @Override
    @Transactional
    public Result<Void> completePersonnelAssignment(String assignmentId) {
        return updateAssignmentStatus(assignmentId, "COMPLETED");
    }
    
    // 私有辅助方法
    
    private WorkGroupDTO getWorkGroupById(String workGroupId) {
        WorkGroup workGroup = workGroupRepository.selectById(workGroupId);
        if (workGroup == null) {
            return null;
        }
        
        return convertWorkGroupToDTO(workGroup);
    }
    
    private WorkGroupDTO convertWorkGroupToDTO(WorkGroup workGroup) {
        WorkGroupDTO dto = new WorkGroupDTO();
        BeanUtils.copyProperties(workGroup, dto);
        
        // 查询组长信息
        if (StringUtils.hasText(workGroup.getLeaderId())) {
            User leader = userRepository.selectById(workGroup.getLeaderId());
            if (leader != null) {
                dto.setLeaderName(leader.getRealName());
            }
        }
        
        // 查询成员列表
        List<WorkGroupMember> members = workGroupMemberRepository.findByWorkGroupId(workGroup.getId());
        List<WorkGroupMemberDTO> memberDTOs = members.stream()
                .map(this::convertWorkGroupMemberToDTO)
                .collect(Collectors.toList());
        
        dto.setMembers(memberDTOs);
        dto.setMemberCount(memberDTOs.size());
        
        return dto;
    }
    
    private WorkGroupMemberDTO convertWorkGroupMemberToDTO(WorkGroupMember member) {
        WorkGroupMemberDTO dto = new WorkGroupMemberDTO();
        BeanUtils.copyProperties(member, dto);
        
        // 查询用户信息
        if (StringUtils.hasText(member.getUserId())) {
            User user = userRepository.selectById(member.getUserId());
            if (user != null) {
                dto.setUserName(user.getRealName());
                dto.setEmployeeNo(user.getEmployeeNo());
                dto.setDepartment(user.getDepartment());
                dto.setPosition(user.getPosition());
            }
        }
        
        return dto;
    }
    
    private PersonnelAssignmentDTO convertPersonnelAssignmentToDTO(PersonnelAssignment assignment) {
        PersonnelAssignmentDTO dto = new PersonnelAssignmentDTO();
        BeanUtils.copyProperties(assignment, dto);
        
        // 查询相关信息
        if (StringUtils.hasText(assignment.getBlindPlatePlanId())) {
            BlindPlatePlan plan = blindPlatePlanRepository.selectById(assignment.getBlindPlatePlanId());
            if (plan != null) {
                dto.setBlindPlatePlanNo(plan.getPlanNo());
                dto.setBlindPointName(plan.getBlindPointName());
            }
        }
        
        if (StringUtils.hasText(assignment.getWorkPackageId())) {
            WorkPackage workPackage = workPackageRepository.selectById(assignment.getWorkPackageId());
            if (workPackage != null) {
                dto.setWorkPackageName(workPackage.getName());
            }
        }
        
        if (StringUtils.hasText(assignment.getAssignedUserId())) {
            User user = userRepository.selectById(assignment.getAssignedUserId());
            if (user != null) {
                dto.setAssignedUserName(user.getRealName());
                dto.setAssignedUserEmployeeNo(user.getEmployeeNo());
                dto.setAssignedUserDepartment(user.getDepartment());
            }
        }
        
        if (StringUtils.hasText(assignment.getWorkGroupId())) {
            WorkGroup workGroup = workGroupRepository.selectById(assignment.getWorkGroupId());
            if (workGroup != null) {
                dto.setWorkGroupName(workGroup.getName());
            }
        }
        
        return dto;
    }
    
    private PersonnelQualificationDTO convertPersonnelQualificationToDTO(PersonnelQualification qualification) {
        PersonnelQualificationDTO dto = new PersonnelQualificationDTO();
        BeanUtils.copyProperties(qualification, dto);
        
        // 查询用户信息
        if (StringUtils.hasText(qualification.getUserId())) {
            User user = userRepository.selectById(qualification.getUserId());
            if (user != null) {
                dto.setUserName(user.getRealName());
                dto.setEmployeeNo(user.getEmployeeNo());
            }
        }
        
        // 计算剩余有效天数
        if (qualification.getValidTo() != null) {
            long remainingDays = java.time.temporal.ChronoUnit.DAYS.between(
                    LocalDate.now(), qualification.getValidTo());
            dto.setRemainingDays(remainingDays);
            dto.setIsExpiringSoon(remainingDays <= 30 && remainingDays >= 0);
        }
        
        return dto;
    }
    
    private Result<Void> updateAssignmentStatus(String assignmentId, String status) {
        if (!StringUtils.hasText(assignmentId)) {
            return Result.error("指派ID不能为空");
        }
        
        PersonnelAssignment assignment = personnelAssignmentRepository.selectById(assignmentId);
        if (assignment == null) {
            return Result.error("人员指派不存在");
        }
        
        assignment.setStatus(status);
        assignment.setUpdatedAt(LocalDateTime.now());
        
        if ("ACCEPTED".equals(status)) {
            assignment.setAcceptedAt(LocalDateTime.now());
        } else if ("COMPLETED".equals(status)) {
            assignment.setCompletedAt(LocalDateTime.now());
        }
        
        personnelAssignmentRepository.updateById(assignment);
        return Result.success();
    }
}