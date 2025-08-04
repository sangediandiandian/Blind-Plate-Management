package com.blindplate.service.service;

import com.blindplate.service.service.impl.OperationControlServiceImpl;
import com.blindplate.service.dto.*;
import com.blindplate.service.entity.*;
import com.blindplate.service.repository.*;
import com.blindplate.common.response.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 作业管控服务测试
 */
@ExtendWith(MockitoExtension.class)
class OperationControlServiceTest {

    @Mock
    private InspectionTemplateRepository inspectionTemplateRepository;

    @Mock
    private InspectionNodeRepository inspectionNodeRepository;

    @Mock
    private InspectionStandardRepository inspectionStandardRepository;

    @InjectMocks
    private OperationControlServiceImpl operationControlService;

    private CreateInspectionTemplateRequest createRequest;
    private InspectionTemplateDTO templateDTO;
    private InspectionTemplate template;
    private InspectionNodeDTO nodeDTO;
    private InspectionStandardDTO standardDTO;

    @BeforeEach
    void setUp() {
        // 准备测试数据
        createRequest = new CreateInspectionTemplateRequest();
        createRequest.setName("盲板抽取验收模板");
        createRequest.setDescription("用于盲板抽取作业的验收管控模板");
        createRequest.setOrganizationId("org-001");
        createRequest.setLevel("WORKSHOP");
        createRequest.setType("BLIND_PLATE_REMOVAL");

        // 创建验收标准
        standardDTO = new InspectionStandardDTO();
        standardDTO.setName("法兰副密封检查");
        standardDTO.setDescription("检查法兰副密封是否完好");
        standardDTO.setStandardType("VISUAL");
        standardDTO.setAcceptanceCriteria("法兰副密封完好，无泄漏");
        standardDTO.setRequired(true);
        standardDTO.setSequence(1);

        // 创建验收节点
        nodeDTO = new InspectionNodeDTO();
        nodeDTO.setName("安全技术交底");
        nodeDTO.setDescription("进行安全技术交底");
        nodeDTO.setNodeType("SAFETY_BRIEFING");
        nodeDTO.setSequence(1);
        nodeDTO.setRequired(true);
        nodeDTO.setRequiresPhoto(true);
        nodeDTO.setRequiresSignature(true);
        nodeDTO.setInspectionStandards(Arrays.asList(standardDTO));

        createRequest.setInspectionNodes(Arrays.asList(nodeDTO));

        // 创建模板DTO
        templateDTO = new InspectionTemplateDTO();
        templateDTO.setId("template-001");
        templateDTO.setName("盲板抽取验收模板");
        templateDTO.setDescription("用于盲板抽取作业的验收管控模板");
        templateDTO.setOrganizationId("org-001");
        templateDTO.setLevel("WORKSHOP");
        templateDTO.setType("BLIND_PLATE_REMOVAL");
        templateDTO.setStatus("ACTIVE");
        templateDTO.setInspectionNodes(Arrays.asList(nodeDTO));

        // 创建模板实体
        template = new InspectionTemplate();
        template.setId("template-001");
        template.setName("盲板抽取验收模板");
        template.setDescription("用于盲板抽取作业的验收管控模板");
        template.setOrganizationId("org-001");
        template.setLevel("WORKSHOP");
        template.setType("BLIND_PLATE_REMOVAL");
        template.setStatus("ACTIVE");
        template.setCreatedAt(LocalDateTime.now());
        template.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void testCreateInspectionTemplate_Success() {
        // Given
        when(inspectionTemplateRepository.existsByName(anyString(), anyString())).thenReturn(false);
        when(inspectionTemplateRepository.findById(anyString())).thenReturn(template);
        when(inspectionNodeRepository.findByTemplateId(anyString())).thenReturn(Collections.emptyList());

        // When
        Result<InspectionTemplateDTO> result = operationControlService.createInspectionTemplate(createRequest);

        // Then
        assertTrue(result.isSuccess());
        assertNotNull(result.getData());
        assertEquals("盲板抽取验收模板", result.getData().getName());
        assertEquals("WORKSHOP", result.getData().getLevel());
        assertEquals("BLIND_PLATE_REMOVAL", result.getData().getType());

        verify(inspectionTemplateRepository).insert(any(InspectionTemplate.class));
        verify(inspectionNodeRepository).batchInsert(anyList());
    }

    @Test
    void testCreateInspectionTemplate_NameExists() {
        // Given
        when(inspectionTemplateRepository.existsByName(anyString(), anyString())).thenReturn(true);

        // When
        Result<InspectionTemplateDTO> result = operationControlService.createInspectionTemplate(createRequest);

        // Then
        assertFalse(result.isSuccess());
        assertEquals("模板名称已存在", result.getMessage());

        verify(inspectionTemplateRepository, never()).insert(any(InspectionTemplate.class));
    }

    @Test
    void testCreateInspectionTemplate_EmptyName() {
        // Given
        createRequest.setName("");

        // When
        Result<InspectionTemplateDTO> result = operationControlService.createInspectionTemplate(createRequest);

        // Then
        assertFalse(result.isSuccess());
        assertEquals("模板名称不能为空", result.getMessage());
    }

    @Test
    void testConfigureInspectionTemplate_Success() {
        // Given
        when(inspectionTemplateRepository.findById(anyString())).thenReturn(template);

        // When
        Result<Void> result = operationControlService.configureInspectionTemplate(templateDTO);

        // Then
        assertTrue(result.isSuccess());

        verify(inspectionTemplateRepository).update(any(InspectionTemplate.class));
        verify(inspectionNodeRepository).deleteByTemplateId(anyString());
        verify(inspectionNodeRepository).batchInsert(anyList());
    }

    @Test
    void testConfigureInspectionTemplate_TemplateNotExists() {
        // Given
        when(inspectionTemplateRepository.findById(anyString())).thenReturn(null);

        // When
        Result<Void> result = operationControlService.configureInspectionTemplate(templateDTO);

        // Then
        assertFalse(result.isSuccess());
        assertEquals("验收模板不存在", result.getMessage());
    }

    @Test
    void testUpdateInspectionTemplate_Success() {
        // Given
        when(inspectionTemplateRepository.findById(anyString())).thenReturn(template);

        // When
        Result<InspectionTemplateDTO> result = operationControlService.updateInspectionTemplate("template-001", templateDTO);

        // Then
        assertTrue(result.isSuccess());
        verify(inspectionTemplateRepository).update(any(InspectionTemplate.class));
    }

    @Test
    void testDeleteInspectionTemplate_Success() {
        // Given
        when(inspectionTemplateRepository.findById(anyString())).thenReturn(template);

        // When
        Result<Void> result = operationControlService.deleteInspectionTemplate("template-001");

        // Then
        assertTrue(result.isSuccess());

        verify(inspectionNodeRepository).deleteByTemplateId("template-001");
        verify(inspectionTemplateRepository).deleteById("template-001");
    }

    @Test
    void testDeleteInspectionTemplate_TemplateNotExists() {
        // Given
        when(inspectionTemplateRepository.findById(anyString())).thenReturn(null);

        // When
        Result<Void> result = operationControlService.deleteInspectionTemplate("template-001");

        // Then
        assertFalse(result.isSuccess());
        assertEquals("验收模板不存在", result.getMessage());
    }

    @Test
    void testGetInspectionTemplate_Success() {
        // Given
        when(inspectionTemplateRepository.findById(anyString())).thenReturn(template);
        when(inspectionNodeRepository.findByTemplateId(anyString())).thenReturn(Collections.emptyList());

        // When
        Result<InspectionTemplateDTO> result = operationControlService.getInspectionTemplate("template-001");

        // Then
        assertTrue(result.isSuccess());
        assertNotNull(result.getData());
        assertEquals("template-001", result.getData().getId());
    }

    @Test
    void testGetInspectionTemplate_TemplateNotExists() {
        // Given
        when(inspectionTemplateRepository.findById(anyString())).thenReturn(null);

        // When
        Result<InspectionTemplateDTO> result = operationControlService.getInspectionTemplate("template-001");

        // Then
        assertFalse(result.isSuccess());
        assertEquals("验收模板不存在", result.getMessage());
    }

    @Test
    void testGetInspectionTemplates_Success() {
        // Given
        InspectionTemplateQueryRequest queryRequest = new InspectionTemplateQueryRequest();
        queryRequest.setOrganizationId("org-001");
        queryRequest.setLevel("WORKSHOP");

        List<InspectionTemplate> templates = Arrays.asList(template);
        when(inspectionTemplateRepository.findByCondition(any())).thenReturn(templates);
        when(inspectionNodeRepository.findByTemplateId(anyString())).thenReturn(Collections.emptyList());

        // When
        Result<List<InspectionTemplateDTO>> result = operationControlService.getInspectionTemplates(queryRequest);

        // Then
        assertTrue(result.isSuccess());
        assertNotNull(result.getData());
        assertEquals(1, result.getData().size());
        assertEquals("template-001", result.getData().get(0).getId());
    }

    @Test
    void testGetInspectionTemplatesByOrganization_Success() {
        // Given
        List<InspectionTemplate> templates = Arrays.asList(template);
        when(inspectionTemplateRepository.findByOrganizationId(anyString())).thenReturn(templates);
        when(inspectionNodeRepository.findByTemplateId(anyString())).thenReturn(Collections.emptyList());

        // When
        Result<List<InspectionTemplateDTO>> result = operationControlService.getInspectionTemplatesByOrganization("org-001");

        // Then
        assertTrue(result.isSuccess());
        assertNotNull(result.getData());
        assertEquals(1, result.getData().size());
    }

    @Test
    void testEnableInspectionTemplate_Success() {
        // Given
        when(inspectionTemplateRepository.findById(anyString())).thenReturn(template);

        // When
        Result<Void> result = operationControlService.enableInspectionTemplate("template-001");

        // Then
        assertTrue(result.isSuccess());
        verify(inspectionTemplateRepository).update(any(InspectionTemplate.class));
    }

    @Test
    void testDisableInspectionTemplate_Success() {
        // Given
        when(inspectionTemplateRepository.findById(anyString())).thenReturn(template);

        // When
        Result<Void> result = operationControlService.disableInspectionTemplate("template-001");

        // Then
        assertTrue(result.isSuccess());
        verify(inspectionTemplateRepository).update(any(InspectionTemplate.class));
    }

    @Test
    void testCopyInspectionTemplate_Success() {
        // Given
        when(inspectionTemplateRepository.findById(anyString())).thenReturn(template);
        when(inspectionNodeRepository.findByTemplateId(anyString())).thenReturn(Collections.emptyList());
        when(inspectionTemplateRepository.existsByName(anyString(), anyString())).thenReturn(false);

        // When
        Result<InspectionTemplateDTO> result = operationControlService.copyInspectionTemplate("template-001", "复制的模板");

        // Then
        assertTrue(result.isSuccess());
        verify(inspectionTemplateRepository).insert(any(InspectionTemplate.class));
    }

    @Test
    void testCopyInspectionTemplate_NameExists() {
        // Given
        when(inspectionTemplateRepository.findById(anyString())).thenReturn(template);
        when(inspectionNodeRepository.findByTemplateId(anyString())).thenReturn(Collections.emptyList());
        when(inspectionTemplateRepository.existsByName(anyString(), anyString())).thenReturn(true);

        // When
        Result<InspectionTemplateDTO> result = operationControlService.copyInspectionTemplate("template-001", "复制的模板");

        // Then
        assertFalse(result.isSuccess());
        assertEquals("模板名称已存在", result.getMessage());
    }

    @Test
    void testValidateInspectionTemplate_Success() {
        // When
        Result<Void> result = operationControlService.validateInspectionTemplate(templateDTO);

        // Then
        assertTrue(result.isSuccess());
    }

    @Test
    void testValidateInspectionTemplate_EmptyName() {
        // Given
        templateDTO.setName("");

        // When
        Result<Void> result = operationControlService.validateInspectionTemplate(templateDTO);

        // Then
        assertFalse(result.isSuccess());
        assertEquals("模板名称不能为空", result.getMessage());
    }

    @Test
    void testValidateInspectionTemplate_InvalidLevel() {
        // Given
        templateDTO.setLevel("INVALID_LEVEL");

        // When
        Result<Void> result = operationControlService.validateInspectionTemplate(templateDTO);

        // Then
        assertFalse(result.isSuccess());
        assertEquals("无效的模板层级", result.getMessage());
    }

    @Test
    void testValidateInspectionTemplate_InvalidType() {
        // Given
        templateDTO.setType("INVALID_TYPE");

        // When
        Result<Void> result = operationControlService.validateInspectionTemplate(templateDTO);

        // Then
        assertFalse(result.isSuccess());
        assertEquals("无效的模板类型", result.getMessage());
    }

    @Test
    void testValidateInspectionTemplate_InvalidNodeType() {
        // Given
        nodeDTO.setNodeType("INVALID_NODE_TYPE");

        // When
        Result<Void> result = operationControlService.validateInspectionTemplate(templateDTO);

        // Then
        assertFalse(result.isSuccess());
        assertEquals("无效的验收节点类型", result.getMessage());
    }

    @Test
    void testValidateInspectionTemplate_EmptyNodeName() {
        // Given
        nodeDTO.setName("");

        // When
        Result<Void> result = operationControlService.validateInspectionTemplate(templateDTO);

        // Then
        assertFalse(result.isSuccess());
        assertEquals("验收节点名称不能为空", result.getMessage());
    }
}