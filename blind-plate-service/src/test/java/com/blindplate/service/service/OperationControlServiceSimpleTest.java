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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 作业管控服务简单测试
 */
@ExtendWith(MockitoExtension.class)
class OperationControlServiceSimpleTest {

    @Mock
    private InspectionTemplateRepository inspectionTemplateRepository;

    @Mock
    private InspectionNodeRepository inspectionNodeRepository;

    @Mock
    private InspectionStandardRepository inspectionStandardRepository;

    @InjectMocks
    private OperationControlServiceImpl operationControlService;

    private CreateInspectionTemplateRequest createRequest;
    private InspectionTemplate template;

    @BeforeEach
    void setUp() {
        // 准备测试数据
        createRequest = new CreateInspectionTemplateRequest();
        createRequest.setName("盲板抽取验收模板");
        createRequest.setDescription("用于盲板抽取作业的验收管控模板");
        createRequest.setOrganizationId("org-001");
        createRequest.setLevel("WORKSHOP");
        createRequest.setType("BLIND_PLATE_REMOVAL");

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
    void testValidateInspectionTemplate_Success() {
        // Given
        InspectionTemplateDTO templateDTO = new InspectionTemplateDTO();
        templateDTO.setId("template-001");
        templateDTO.setName("盲板抽取验收模板");
        templateDTO.setOrganizationId("org-001");
        templateDTO.setLevel("WORKSHOP");
        templateDTO.setType("BLIND_PLATE_REMOVAL");
        templateDTO.setStatus("ACTIVE");

        // When
        Result<Void> result = operationControlService.validateInspectionTemplate(templateDTO);

        // Then
        assertTrue(result.isSuccess());
    }

    @Test
    void testValidateInspectionTemplate_EmptyName() {
        // Given
        InspectionTemplateDTO templateDTO = new InspectionTemplateDTO();
        templateDTO.setName("");
        templateDTO.setOrganizationId("org-001");
        templateDTO.setLevel("WORKSHOP");
        templateDTO.setType("BLIND_PLATE_REMOVAL");

        // When
        Result<Void> result = operationControlService.validateInspectionTemplate(templateDTO);

        // Then
        assertFalse(result.isSuccess());
        assertEquals("模板名称不能为空", result.getMessage());
    }

    @Test
    void testValidateInspectionTemplate_InvalidLevel() {
        // Given
        InspectionTemplateDTO templateDTO = new InspectionTemplateDTO();
        templateDTO.setName("测试模板");
        templateDTO.setOrganizationId("org-001");
        templateDTO.setLevel("INVALID_LEVEL");
        templateDTO.setType("BLIND_PLATE_REMOVAL");

        // When
        Result<Void> result = operationControlService.validateInspectionTemplate(templateDTO);

        // Then
        assertFalse(result.isSuccess());
        assertEquals("无效的模板层级", result.getMessage());
    }

    @Test
    void testValidateInspectionTemplate_InvalidType() {
        // Given
        InspectionTemplateDTO templateDTO = new InspectionTemplateDTO();
        templateDTO.setName("测试模板");
        templateDTO.setOrganizationId("org-001");
        templateDTO.setLevel("WORKSHOP");
        templateDTO.setType("INVALID_TYPE");

        // When
        Result<Void> result = operationControlService.validateInspectionTemplate(templateDTO);

        // Then
        assertFalse(result.isSuccess());
        assertEquals("无效的模板类型", result.getMessage());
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
}