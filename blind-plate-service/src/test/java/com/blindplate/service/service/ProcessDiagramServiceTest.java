package com.blindplate.service.service;

import com.blindplate.common.exception.BusinessException;
import com.blindplate.common.exception.SystemException;
import com.blindplate.service.dto.*;
import com.blindplate.service.entity.Diagram;
import com.blindplate.service.entity.DiagramElement;
import com.blindplate.service.entity.DiagramLibrary;
import com.blindplate.service.entity.Organization;
import com.blindplate.service.repository.DiagramRepository;
import com.blindplate.service.repository.DiagramElementRepository;
import com.blindplate.service.repository.DiagramLibraryRepository;
import com.blindplate.service.repository.OrganizationRepository;
import com.blindplate.service.service.impl.ProcessDiagramServiceImpl;
import com.blindplate.service.util.SvgToPdfConverter;
import org.springframework.mock.web.MockMultipartFile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ProcessDiagramService单元测试
 */
@ExtendWith(MockitoExtension.class)
class ProcessDiagramServiceTest {
    
    @Mock
    private DiagramRepository diagramRepository;
    
    @Mock
    private DiagramElementRepository diagramElementRepository;
    
    @Mock
    private DiagramLibraryRepository diagramLibraryRepository;
    
    @Mock
    private OrganizationRepository organizationRepository;
    
    @Mock
    private SvgToPdfConverter svgToPdfConverter;
    
    @Mock
    private FileProcessingService fileProcessingService;
    
    @InjectMocks
    private ProcessDiagramServiceImpl processDiagramService;
    
    private Organization testOrganization;
    private DiagramLibrary testLibrary;
    private Diagram testDiagram;
    private DiagramElement testElement;
    private CreateDiagramRequest createRequest;
    
    @BeforeEach
    void setUp() {
        // 初始化测试数据
        testOrganization = new Organization();
        testOrganization.setId("org-001");
        testOrganization.setName("测试组织");
        
        testLibrary = new DiagramLibrary();
        testLibrary.setId("lib-001");
        testLibrary.setName("测试图库");
        testLibrary.setOrganizationId("org-001");
        
        testDiagram = new Diagram();
        testDiagram.setId("diagram-001");
        testDiagram.setName("测试流程图");
        testDiagram.setOrganizationId("org-001");
        testDiagram.setType("工艺流程图");
        testDiagram.setVersion("1.0");
        testDiagram.setSvgData("<svg>test</svg>");
        testDiagram.setStatus(1);
        testDiagram.setIsTemplate(0);
        testDiagram.setCreatedAt(LocalDateTime.now());
        testDiagram.setCreatedBy("test-user");
        
        testElement = new DiagramElement();
        testElement.setId("element-001");
        testElement.setDiagramId("diagram-001");
        testElement.setName("测试图元");
        testElement.setType("设备");
        testElement.setXCoordinate(100.0);
        testElement.setYCoordinate(200.0);
        testElement.setStatus(1);
        
        createRequest = CreateDiagramRequest.builder()
                .name("新流程图")
                .organizationId("org-001")
                .type("工艺流程图")
                .version("1.0")
                .description("测试描述")
                .createdBy("test-user")
                .build();
    }
    
    @Test
    void testCreateDiagram_Success() {
        // Given
        when(organizationRepository.selectById("org-001")).thenReturn(testOrganization);
        when(diagramRepository.insert(any(Diagram.class))).thenReturn(1);
        
        // When
        DiagramDTO result = processDiagramService.createDiagram(createRequest);
        
        // Then
        assertNotNull(result);
        assertEquals("新流程图", result.getName());
        assertEquals("org-001", result.getOrganizationId());
        assertEquals("工艺流程图", result.getType());
        verify(diagramRepository).insert(any(Diagram.class));
    }
    
    @Test
    void testCreateDiagram_OrganizationNotFound() {
        // Given
        when(organizationRepository.selectById("org-001")).thenReturn(null);
        
        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> processDiagramService.createDiagram(createRequest));
        assertEquals("ORGANIZATION_NOT_FOUND", exception.getErrorCode());
        assertEquals("指定的组织不存在", exception.getMessage());
    }
    
    @Test
    void testCreateDiagram_WithLibrary() {
        // Given
        createRequest.setLibraryId("lib-001");
        when(organizationRepository.selectById("org-001")).thenReturn(testOrganization);
        when(diagramLibraryRepository.selectById("lib-001")).thenReturn(testLibrary);
        when(diagramRepository.insert(any(Diagram.class))).thenReturn(1);
        
        // When
        DiagramDTO result = processDiagramService.createDiagram(createRequest);
        
        // Then
        assertNotNull(result);
        assertEquals("lib-001", result.getLibraryId());
    }
    
    @Test
    void testCreateDiagram_LibraryNotFound() {
        // Given
        createRequest.setLibraryId("lib-001");
        when(organizationRepository.selectById("org-001")).thenReturn(testOrganization);
        when(diagramLibraryRepository.selectById("lib-001")).thenReturn(null);
        
        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> processDiagramService.createDiagram(createRequest));
        assertEquals("LIBRARY_NOT_FOUND", exception.getErrorCode());
    }
    
    @Test
    void testSaveDiagramData_Success() {
        // Given
        String svgData = "<svg><rect x='0' y='0' width='100' height='100'/></svg>";
        when(diagramRepository.selectById("diagram-001")).thenReturn(testDiagram);
        when(diagramRepository.updateById(any(Diagram.class))).thenReturn(1);
        
        // When
        processDiagramService.saveDiagramData("diagram-001", svgData);
        
        // Then
        verify(diagramRepository).updateById(any(Diagram.class));
    }
    
    @Test
    void testSaveDiagramData_DiagramNotFound() {
        // Given
        when(diagramRepository.selectById("diagram-001")).thenReturn(null);
        
        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> processDiagramService.saveDiagramData("diagram-001", "<svg></svg>"));
        assertEquals("DIAGRAM_NOT_FOUND", exception.getErrorCode());
    }
    
    @Test
    void testGetDiagram_Success() {
        // Given
        when(diagramRepository.selectById("diagram-001")).thenReturn(testDiagram);
        when(diagramElementRepository.findByDiagramId("diagram-001"))
            .thenReturn(Arrays.asList(testElement));
        when(organizationRepository.selectById("org-001")).thenReturn(testOrganization);
        
        // When
        DiagramDTO result = processDiagramService.getDiagram("diagram-001");
        
        // Then
        assertNotNull(result);
        assertEquals("diagram-001", result.getId());
        assertEquals("测试流程图", result.getName());
        assertEquals("测试组织", result.getOrganizationName());
        assertEquals(1, result.getElements().size());
        assertEquals(1, result.getElementCount());
    }
    
    @Test
    void testGetDiagram_NotFound() {
        // Given
        when(diagramRepository.selectById("diagram-001")).thenReturn(null);
        
        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> processDiagramService.getDiagram("diagram-001"));
        assertEquals("DIAGRAM_NOT_FOUND", exception.getErrorCode());
    }
    
    @Test
    void testUpdateDiagram_Success() {
        // Given
        DiagramDTO updateDTO = DiagramDTO.builder()
                .name("更新后的流程图")
                .description("更新后的描述")
                .status(1)
                .updatedBy("update-user")
                .build();
        
        when(diagramRepository.selectById("diagram-001")).thenReturn(testDiagram);
        when(diagramRepository.updateById(any(Diagram.class))).thenReturn(1);
        when(organizationRepository.selectById("org-001")).thenReturn(testOrganization);
        
        // When
        DiagramDTO result = processDiagramService.updateDiagram("diagram-001", updateDTO);
        
        // Then
        assertNotNull(result);
        assertEquals("更新后的流程图", result.getName());
        verify(diagramRepository).updateById(any(Diagram.class));
    }
    
    @Test
    void testDeleteDiagram_Success() {
        // Given
        when(diagramRepository.selectById("diagram-001")).thenReturn(testDiagram);
        when(diagramRepository.deleteById("diagram-001")).thenReturn(1);
        
        // When
        processDiagramService.deleteDiagram("diagram-001");
        
        // Then
        verify(diagramRepository).deleteById("diagram-001");
        verify(diagramElementRepository).delete(any());
    }
    
    @Test
    void testConvertToPdf_Success() throws Exception {
        // Given
        byte[] expectedPdf = "PDF content".getBytes();
        when(diagramRepository.selectById("diagram-001")).thenReturn(testDiagram);
        when(svgToPdfConverter.convert(testDiagram.getSvgData())).thenReturn(expectedPdf);
        
        // When
        byte[] result = processDiagramService.convertToPdf("diagram-001");
        
        // Then
        assertNotNull(result);
        assertArrayEquals(expectedPdf, result);
        verify(svgToPdfConverter).convert(testDiagram.getSvgData());
    }
    
    @Test
    void testConvertToPdf_NoSvgData() {
        // Given
        testDiagram.setSvgData(null);
        when(diagramRepository.selectById("diagram-001")).thenReturn(testDiagram);
        
        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> processDiagramService.convertToPdf("diagram-001"));
        assertEquals("SVG_DATA_NOT_FOUND", exception.getErrorCode());
    }
    
    @Test
    void testConvertToPdf_ConversionFailed() throws Exception {
        // Given
        when(diagramRepository.selectById("diagram-001")).thenReturn(testDiagram);
        when(svgToPdfConverter.convert(testDiagram.getSvgData()))
            .thenThrow(new Exception("转换失败"));
        
        // When & Then
        SystemException exception = assertThrows(SystemException.class, 
            () -> processDiagramService.convertToPdf("diagram-001"));
        assertEquals("PDF_CONVERSION_FAILED", exception.getErrorCode());
    }
    
    @Test
    void testLinkElementToEquipment_Success() {
        // Given
        when(diagramElementRepository.selectById("element-001")).thenReturn(testElement);
        when(diagramElementRepository.updateById(any(DiagramElement.class))).thenReturn(1);
        
        // When
        processDiagramService.linkElementToEquipment("element-001", "equipment-001");
        
        // Then
        verify(diagramElementRepository).updateById(any(DiagramElement.class));
    }
    
    @Test
    void testLinkElementToEquipment_ElementNotFound() {
        // Given
        when(diagramElementRepository.selectById("element-001")).thenReturn(null);
        
        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> processDiagramService.linkElementToEquipment("element-001", "equipment-001"));
        assertEquals("ELEMENT_NOT_FOUND", exception.getErrorCode());
    }
    
    @Test
    void testAddElement_Success() {
        // Given
        DiagramElementDTO elementDTO = DiagramElementDTO.builder()
                .name("新图元")
                .type("阀门")
                .xCoordinate(150.0)
                .yCoordinate(250.0)
                .createdBy("test-user")
                .build();
        
        when(diagramRepository.selectById("diagram-001")).thenReturn(testDiagram);
        when(diagramElementRepository.insert(any(DiagramElement.class))).thenReturn(1);
        
        // When
        DiagramElementDTO result = processDiagramService.addElement("diagram-001", elementDTO);
        
        // Then
        assertNotNull(result);
        assertEquals("新图元", result.getName());
        assertEquals("阀门", result.getType());
        verify(diagramElementRepository).insert(any(DiagramElement.class));
    }
    
    @Test
    void testUpdateElement_Success() {
        // Given
        DiagramElementDTO updateDTO = DiagramElementDTO.builder()
                .name("更新后的图元")
                .xCoordinate(300.0)
                .yCoordinate(400.0)
                .updatedBy("update-user")
                .build();
        
        when(diagramElementRepository.selectById("element-001")).thenReturn(testElement);
        when(diagramElementRepository.updateById(any(DiagramElement.class))).thenReturn(1);
        
        // When
        DiagramElementDTO result = processDiagramService.updateElement("element-001", updateDTO);
        
        // Then
        assertNotNull(result);
        assertEquals("更新后的图元", result.getName());
        verify(diagramElementRepository).updateById(any(DiagramElement.class));
    }
    
    @Test
    void testDeleteElement_Success() {
        // Given
        when(diagramElementRepository.selectById("element-001")).thenReturn(testElement);
        when(diagramElementRepository.deleteById("element-001")).thenReturn(1);
        
        // When
        processDiagramService.deleteElement("element-001");
        
        // Then
        verify(diagramElementRepository).deleteById("element-001");
    }
    
    @Test
    void testGetDiagramElements_Success() {
        // Given
        List<DiagramElement> elements = Arrays.asList(testElement);
        when(diagramElementRepository.findByDiagramId("diagram-001")).thenReturn(elements);
        
        // When
        List<DiagramElementDTO> result = processDiagramService.getDiagramElements("diagram-001");
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("测试图元", result.get(0).getName());
    }
    
    @Test
    void testBatchUpdateElementPositions_Success() {
        // Given
        DiagramElementDTO element1 = DiagramElementDTO.builder()
                .id("element-001")
                .xCoordinate(100.0)
                .yCoordinate(200.0)
                .build();
        
        DiagramElementDTO element2 = DiagramElementDTO.builder()
                .id("element-002")
                .xCoordinate(300.0)
                .yCoordinate(400.0)
                .build();
        
        List<DiagramElementDTO> elements = Arrays.asList(element1, element2);
        
        when(diagramElementRepository.selectById("element-001")).thenReturn(testElement);
        when(diagramElementRepository.selectById("element-002")).thenReturn(testElement);
        when(diagramElementRepository.updateById(any(DiagramElement.class))).thenReturn(1);
        
        // When
        processDiagramService.batchUpdateElementPositions(elements);
        
        // Then
        verify(diagramElementRepository, times(2)).updateById(any(DiagramElement.class));
    }
    
    @Test
    void testCopyDiagram_Success() {
        // Given
        List<DiagramElement> sourceElements = Arrays.asList(testElement);
        when(diagramRepository.selectById("diagram-001")).thenReturn(testDiagram);
        when(diagramRepository.insert(any(Diagram.class))).thenReturn(1);
        when(diagramElementRepository.findByDiagramId("diagram-001")).thenReturn(sourceElements);
        when(diagramElementRepository.insert(any(DiagramElement.class))).thenReturn(1);
        when(organizationRepository.selectById("org-002")).thenReturn(testOrganization);
        
        // When
        DiagramDTO result = processDiagramService.copyDiagram("diagram-001", "复制的流程图", "org-002");
        
        // Then
        assertNotNull(result);
        assertEquals("复制的流程图", result.getName());
        assertEquals("org-002", result.getOrganizationId());
        verify(diagramRepository).insert(any(Diagram.class));
        verify(diagramElementRepository).insert(any(DiagramElement.class));
    }
    
    @Test
    void testGetDiagramsByOrganization_Success() {
        // Given
        List<Diagram> diagrams = Arrays.asList(testDiagram);
        when(diagramRepository.findByOrganizationId("org-001")).thenReturn(diagrams);
        when(organizationRepository.selectById("org-001")).thenReturn(testOrganization);
        
        // When
        List<DiagramDTO> result = processDiagramService.getDiagramsByOrganization("org-001");
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("测试流程图", result.get(0).getName());
    }
    
    @Test
    void testGetDiagramsByType_Success() {
        // Given
        List<Diagram> diagrams = Arrays.asList(testDiagram);
        when(diagramRepository.findByType("工艺流程图")).thenReturn(diagrams);
        when(organizationRepository.selectById("org-001")).thenReturn(testOrganization);
        
        // When
        List<DiagramDTO> result = processDiagramService.getDiagramsByType("工艺流程图");
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("工艺流程图", result.get(0).getType());
    }
    
    @Test
    void testGetTemplateDiagrams_Success() {
        // Given
        testDiagram.setIsTemplate(1);
        List<Diagram> diagrams = Arrays.asList(testDiagram);
        when(diagramRepository.findTemplates()).thenReturn(diagrams);
        when(organizationRepository.selectById("org-001")).thenReturn(testOrganization);
        
        // When
        List<DiagramDTO> result = processDiagramService.getTemplateDiagrams();
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getIsTemplate());
    }
    
    // ========== 新增的文件处理和转换功能测试 ==========
    
    @Test
    void testUploadDiagramFile_Success() {
        // Given
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.svg", "image/svg+xml", "<svg>test</svg>".getBytes());
        
        FileProcessingResult expectedResult = FileProcessingResult.builder()
                .fileName("test.svg")
                .fileType("svg")
                .fileSize(file.getSize())
                .status(FileProcessingResult.ProcessingStatus.SUCCESS)
                .originalFileUrl("/uploads/test.svg")
                .previewUrl("http://localhost:8080/api/files/preview/test.svg")
                .svgData("<svg>test</svg>")
                .build();
        
        when(organizationRepository.selectById("org-001")).thenReturn(testOrganization);
        when(fileProcessingService.uploadAndProcessFile(file, "org-001", null))
                .thenReturn(expectedResult);
        
        // When
        FileProcessingResult result = processDiagramService.uploadDiagramFile(file, "org-001", null);
        
        // Then
        assertNotNull(result);
        assertEquals(FileProcessingResult.ProcessingStatus.SUCCESS, result.getStatus());
        assertEquals("test.svg", result.getFileName());
        assertEquals("svg", result.getFileType());
        assertNotNull(result.getSvgData());
        verify(fileProcessingService).uploadAndProcessFile(file, "org-001", null);
    }
    
    @Test
    void testUploadDiagramFile_OrganizationNotFound() {
        // Given
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.svg", "image/svg+xml", "<svg>test</svg>".getBytes());
        
        when(organizationRepository.selectById("org-001")).thenReturn(null);
        
        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> processDiagramService.uploadDiagramFile(file, "org-001", null));
        assertEquals("ORGANIZATION_NOT_FOUND", exception.getErrorCode());
        assertEquals("指定的组织不存在", exception.getMessage());
    }
    
    @Test
    void testUploadDiagramFile_WithDiagramId() {
        // Given
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.png", "image/png", "fake png data".getBytes());
        
        FileProcessingResult expectedResult = FileProcessingResult.builder()
                .fileName("test.png")
                .fileType("png")
                .status(FileProcessingResult.ProcessingStatus.SUCCESS)
                .build();
        
        when(organizationRepository.selectById("org-001")).thenReturn(testOrganization);
        when(diagramRepository.selectById("diagram-001")).thenReturn(testDiagram);
        when(fileProcessingService.uploadAndProcessFile(file, "org-001", "diagram-001"))
                .thenReturn(expectedResult);
        
        // When
        FileProcessingResult result = processDiagramService.uploadDiagramFile(file, "org-001", "diagram-001");
        
        // Then
        assertNotNull(result);
        assertEquals(FileProcessingResult.ProcessingStatus.SUCCESS, result.getStatus());
        verify(fileProcessingService).uploadAndProcessFile(file, "org-001", "diagram-001");
    }
    
    @Test
    void testUploadDiagramFile_DiagramNotFound() {
        // Given
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.svg", "image/svg+xml", "<svg>test</svg>".getBytes());
        
        when(organizationRepository.selectById("org-001")).thenReturn(testOrganization);
        when(diagramRepository.selectById("diagram-001")).thenReturn(null);
        
        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> processDiagramService.uploadDiagramFile(file, "org-001", "diagram-001"));
        assertEquals("DIAGRAM_NOT_FOUND", exception.getErrorCode());
        assertEquals("指定的流程图不存在", exception.getMessage());
    }
    
    @Test
    void testCreateDiagramFromFile_Success() {
        // Given
        FileProcessingResult fileResult = FileProcessingResult.builder()
                .fileName("test.svg")
                .fileType("svg")
                .originalFileUrl("/uploads/test.svg")
                .svgData("<svg>test content</svg>")
                .status(FileProcessingResult.ProcessingStatus.SUCCESS)
                .build();
        
        when(organizationRepository.selectById("org-001")).thenReturn(testOrganization);
        when(diagramRepository.insert(any(Diagram.class))).thenReturn(1);
        
        // When
        DiagramDTO result = processDiagramService.createDiagramFromFile(
                fileResult, "从文件创建的流程图", "org-001", "test-user");
        
        // Then
        assertNotNull(result);
        assertEquals("从文件创建的流程图", result.getName());
        assertEquals("org-001", result.getOrganizationId());
        assertEquals("uploaded", result.getType());
        verify(diagramRepository).insert(any(Diagram.class));
    }
    
    @Test
    void testCreateDiagramFromFile_ProcessingFailed() {
        // Given
        FileProcessingResult fileResult = FileProcessingResult.builder()
                .fileName("test.exe")
                .fileType("exe")
                .status(FileProcessingResult.ProcessingStatus.FAILED)
                .errorMessage("不支持的文件类型")
                .build();
        
        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> processDiagramService.createDiagramFromFile(
                    fileResult, "测试流程图", "org-001", "test-user"));
        assertEquals("FILE_PROCESSING_FAILED", exception.getErrorCode());
        assertTrue(exception.getMessage().contains("无法从处理失败的文件创建流程图"));
    }
    
    @Test
    void testCreateDiagramFromFile_UnsupportedFile() {
        // Given
        FileProcessingResult fileResult = FileProcessingResult.builder()
                .fileName("test.exe")
                .fileType("exe")
                .status(FileProcessingResult.ProcessingStatus.UNSUPPORTED)
                .errorMessage("不支持的文件类型")
                .build();
        
        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> processDiagramService.createDiagramFromFile(
                    fileResult, "测试流程图", "org-001", "test-user"));
        assertEquals("FILE_PROCESSING_FAILED", exception.getErrorCode());
    }
    
    @Test
    void testGetDiagramPreviewUrl_WithOriginalFile() {
        // Given
        testDiagram.setOriginalFileUrl("/uploads/test.pdf");
        testDiagram.setOriginalFileType("pdf");
        
        when(diagramRepository.selectById("diagram-001")).thenReturn(testDiagram);
        when(fileProcessingService.generatePreviewUrl("/uploads/test.pdf", "pdf"))
                .thenReturn("http://localhost:8080/api/files/preview/test.pdf");
        
        // When
        String result = processDiagramService.getDiagramPreviewUrl("diagram-001");
        
        // Then
        assertNotNull(result);
        assertEquals("http://localhost:8080/api/files/preview/test.pdf", result);
        verify(fileProcessingService).generatePreviewUrl("/uploads/test.pdf", "pdf");
    }
    
    @Test
    void testGetDiagramPreviewUrl_WithSvgOnly() {
        // Given
        testDiagram.setOriginalFileUrl(null);
        testDiagram.setOriginalFileType(null);
        testDiagram.setSvgData("<svg>test</svg>");
        
        when(diagramRepository.selectById("diagram-001")).thenReturn(testDiagram);
        
        // When
        String result = processDiagramService.getDiagramPreviewUrl("diagram-001");
        
        // Then
        assertNotNull(result);
        assertEquals("/api/diagrams/diagram-001/preview/svg", result);
    }
    
    @Test
    void testGetDiagramPreviewUrl_NoPreviewAvailable() {
        // Given
        testDiagram.setOriginalFileUrl(null);
        testDiagram.setOriginalFileType(null);
        testDiagram.setSvgData(null);
        
        when(diagramRepository.selectById("diagram-001")).thenReturn(testDiagram);
        
        // When
        String result = processDiagramService.getDiagramPreviewUrl("diagram-001");
        
        // Then
        assertNull(result);
    }
    
    @Test
    void testGetDiagramPreviewUrl_DiagramNotFound() {
        // Given
        when(diagramRepository.selectById("diagram-001")).thenReturn(null);
        
        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> processDiagramService.getDiagramPreviewUrl("diagram-001"));
        assertEquals("DIAGRAM_NOT_FOUND", exception.getErrorCode());
    }
    
    @Test
    void testConvertDiagramToFormat_Pdf() throws Exception {
        // Given
        byte[] expectedPdf = "PDF content".getBytes();
        when(diagramRepository.selectById("diagram-001")).thenReturn(testDiagram);
        when(svgToPdfConverter.convert(testDiagram.getSvgData())).thenReturn(expectedPdf);
        
        // When
        byte[] result = processDiagramService.convertDiagramToFormat("diagram-001", "pdf");
        
        // Then
        assertNotNull(result);
        assertArrayEquals(expectedPdf, result);
        verify(svgToPdfConverter).convert(testDiagram.getSvgData());
    }
    
    @Test
    void testConvertDiagramToFormat_Svg() throws Exception {
        // Given
        when(diagramRepository.selectById("diagram-001")).thenReturn(testDiagram);
        
        // When
        byte[] result = processDiagramService.convertDiagramToFormat("diagram-001", "svg");
        
        // Then
        assertNotNull(result);
        assertEquals(testDiagram.getSvgData(), new String(result, "UTF-8"));
    }
    
    @Test
    void testConvertDiagramToFormat_UnsupportedFormat() {
        // Given
        when(diagramRepository.selectById("diagram-001")).thenReturn(testDiagram);
        
        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> processDiagramService.convertDiagramToFormat("diagram-001", "xyz"));
        assertEquals("UNSUPPORTED_FORMAT", exception.getErrorCode());
        assertTrue(exception.getMessage().contains("不支持的转换格式"));
    }
    
    @Test
    void testConvertDiagramToFormat_NoSvgData() {
        // Given
        testDiagram.setSvgData(null);
        when(diagramRepository.selectById("diagram-001")).thenReturn(testDiagram);
        
        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> processDiagramService.convertDiagramToFormat("diagram-001", "pdf"));
        assertEquals("SVG_DATA_NOT_FOUND", exception.getErrorCode());
        assertEquals("流程图SVG数据不存在，无法转换", exception.getMessage());
    }
    
    @Test
    void testConvertDiagramToFormat_DiagramNotFound() {
        // Given
        when(diagramRepository.selectById("diagram-001")).thenReturn(null);
        
        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> processDiagramService.convertDiagramToFormat("diagram-001", "pdf"));
        assertEquals("DIAGRAM_NOT_FOUND", exception.getErrorCode());
    }
    
    @Test
    void testConvertDiagramToFormat_PngNotImplemented() {
        // Given
        when(diagramRepository.selectById("diagram-001")).thenReturn(testDiagram);
        
        // When & Then
        SystemException exception = assertThrows(SystemException.class, 
            () -> processDiagramService.convertDiagramToFormat("diagram-001", "png"));
        assertEquals("FORMAT_CONVERSION_FAILED", exception.getErrorCode());
        assertTrue(exception.getMessage().contains("PNG转换功能需要集成专门的图形处理库"));
    }
    
    @Test
    void testConvertDiagramToFormat_JpegNotImplemented() {
        // Given
        when(diagramRepository.selectById("diagram-001")).thenReturn(testDiagram);
        
        // When & Then
        SystemException exception = assertThrows(SystemException.class, 
            () -> processDiagramService.convertDiagramToFormat("diagram-001", "jpeg"));
        assertEquals("FORMAT_CONVERSION_FAILED", exception.getErrorCode());
        assertTrue(exception.getMessage().contains("JPEG转换功能需要集成专门的图形处理库"));
    }
}