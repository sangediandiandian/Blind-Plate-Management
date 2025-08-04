package com.blindplate.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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
import com.blindplate.service.service.ProcessDiagramService;
import com.blindplate.service.service.FileProcessingService;
import com.blindplate.service.service.DiagramLibraryService;
import com.blindplate.service.util.SvgToPdfConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 流程图绘制服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProcessDiagramServiceImpl implements ProcessDiagramService {
    
    private final DiagramRepository diagramRepository;
    private final DiagramElementRepository diagramElementRepository;
    private final DiagramLibraryRepository diagramLibraryRepository;
    private final OrganizationRepository organizationRepository;
    private final SvgToPdfConverter svgToPdfConverter;
    private final FileProcessingService fileProcessingService;
    private final DiagramLibraryService diagramLibraryService;
    
    @Override
    @Transactional
    public DiagramDTO createDiagram(CreateDiagramRequest request) {
        log.info("Creating diagram with name: {}", request.getName());
        
        // 验证组织是否存在
        Organization organization = organizationRepository.selectById(request.getOrganizationId());
        if (organization == null) {
            throw new BusinessException("ORGANIZATION_NOT_FOUND", "指定的组织不存在");
        }
        
        // 创建流程图实体
        Diagram diagram = new Diagram();
        diagram.setName(request.getName());
        diagram.setOrganizationId(request.getOrganizationId());
        diagram.setType(request.getType());
        diagram.setVersion(request.getVersion() != null ? request.getVersion() : "1.0");
        diagram.setDescription(request.getDescription());
        diagram.setLibraryId(request.getLibraryId());
        diagram.setIsTemplate(request.getIsTemplate() != null ? request.getIsTemplate() : 0);
        diagram.setSvgData(request.getSvgData());
        diagram.setOriginalFileUrl(request.getOriginalFileUrl());
        diagram.setOriginalFileType(request.getOriginalFileType());
        diagram.setStatus(1); // 启用状态
        diagram.setCreatedBy(request.getCreatedBy());
        diagram.setUpdatedBy(request.getCreatedBy());
        
        // 保存到数据库
        int result = diagramRepository.insert(diagram);
        if (result <= 0) {
            throw new SystemException("DIAGRAM_CREATE_FAILED", "流程图创建失败");
        }
        
        log.info("Diagram created successfully with id: {}", diagram.getId());
        return convertToDTO(diagram);
    }
    
    @Override
    @Transactional
    public void saveDiagramData(String diagramId, String svgData) {
        log.info("Saving SVG data for diagram: {}", diagramId);
        
        Diagram diagram = diagramRepository.selectById(diagramId);
        if (diagram == null) {
            throw new BusinessException("DIAGRAM_NOT_FOUND", "流程图不存在");
        }
        
        diagram.setSvgData(svgData);
        diagram.setUpdatedAt(LocalDateTime.now());
        
        int result = diagramRepository.updateById(diagram);
        if (result <= 0) {
            throw new SystemException("DIAGRAM_UPDATE_FAILED", "SVG数据保存失败");
        }
        
        log.info("SVG data saved successfully for diagram: {}", diagramId);
    }
    
    @Override
    public DiagramDTO getDiagram(String diagramId) {
        log.info("Getting diagram: {}", diagramId);
        
        Diagram diagram = diagramRepository.selectById(diagramId);
        if (diagram == null) {
            throw new BusinessException("DIAGRAM_NOT_FOUND", "流程图不存在");
        }
        
        DiagramDTO diagramDTO = convertToDTO(diagram);
        
        // 加载图元列表
        List<DiagramElement> elements = diagramElementRepository.findByDiagramId(diagramId);
        diagramDTO.setElements(elements.stream()
                .map(this::convertElementToDTO)
                .collect(Collectors.toList()));
        diagramDTO.setElementCount(elements.size());
        
        return diagramDTO;
    }
    
    @Override
    @Transactional
    public DiagramDTO updateDiagram(String diagramId, DiagramDTO diagramDTO) {
        log.info("Updating diagram: {}", diagramId);
        
        Diagram diagram = diagramRepository.selectById(diagramId);
        if (diagram == null) {
            throw new BusinessException("DIAGRAM_NOT_FOUND", "流程图不存在");
        }
        
        // 更新基本信息
        if (StringUtils.hasText(diagramDTO.getName())) {
            diagram.setName(diagramDTO.getName());
        }
        if (StringUtils.hasText(diagramDTO.getDescription())) {
            diagram.setDescription(diagramDTO.getDescription());
        }
        if (StringUtils.hasText(diagramDTO.getType())) {
            diagram.setType(diagramDTO.getType());
        }
        if (StringUtils.hasText(diagramDTO.getVersion())) {
            diagram.setVersion(diagramDTO.getVersion());
        }
        if (diagramDTO.getStatus() != null) {
            diagram.setStatus(diagramDTO.getStatus());
        }
        if (diagramDTO.getIsTemplate() != null) {
            diagram.setIsTemplate(diagramDTO.getIsTemplate());
        }
        if (StringUtils.hasText(diagramDTO.getSvgData())) {
            diagram.setSvgData(diagramDTO.getSvgData());
        }
        
        diagram.setUpdatedBy(diagramDTO.getUpdatedBy());
        diagram.setUpdatedAt(LocalDateTime.now());
        
        int result = diagramRepository.updateById(diagram);
        if (result <= 0) {
            throw new SystemException("DIAGRAM_UPDATE_FAILED", "流程图更新失败");
        }
        
        log.info("Diagram updated successfully: {}", diagramId);
        return convertToDTO(diagram);
    }
    
    @Override
    @Transactional
    public void deleteDiagram(String diagramId) {
        log.info("Deleting diagram: {}", diagramId);
        
        Diagram diagram = diagramRepository.selectById(diagramId);
        if (diagram == null) {
            throw new BusinessException("DIAGRAM_NOT_FOUND", "流程图不存在");
        }
        
        // 逻辑删除流程图
        int result = diagramRepository.deleteById(diagramId);
        if (result <= 0) {
            throw new SystemException("DIAGRAM_DELETE_FAILED", "流程图删除失败");
        }
        
        // 逻辑删除相关图元
        QueryWrapper<DiagramElement> elementQuery = new QueryWrapper<>();
        elementQuery.eq("diagram_id", diagramId);
        diagramElementRepository.delete(elementQuery);
        
        log.info("Diagram deleted successfully: {}", diagramId);
    }
    
    @Override
    public byte[] convertToPdf(String diagramId) {
        log.info("Converting diagram to PDF: {}", diagramId);
        
        Diagram diagram = diagramRepository.selectById(diagramId);
        if (diagram == null) {
            throw new BusinessException("DIAGRAM_NOT_FOUND", "流程图不存在");
        }
        
        if (!StringUtils.hasText(diagram.getSvgData())) {
            throw new BusinessException("SVG_DATA_NOT_FOUND", "流程图SVG数据不存在");
        }
        
        try {
            byte[] pdfData = svgToPdfConverter.convert(diagram.getSvgData());
            log.info("Diagram converted to PDF successfully: {}", diagramId);
            return pdfData;
        } catch (Exception e) {
            log.error("Failed to convert diagram to PDF: {}", diagramId, e);
            throw new SystemException("PDF_CONVERSION_FAILED", "PDF转换失败: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public void linkElementToEquipment(String elementId, String equipmentId) {
        log.info("Linking element {} to equipment {}", elementId, equipmentId);
        
        DiagramElement element = diagramElementRepository.selectById(elementId);
        if (element == null) {
            throw new BusinessException("ELEMENT_NOT_FOUND", "图元不存在");
        }
        
        element.setEquipmentId(equipmentId);
        element.setUpdatedAt(LocalDateTime.now());
        
        int result = diagramElementRepository.updateById(element);
        if (result <= 0) {
            throw new SystemException("ELEMENT_UPDATE_FAILED", "图元关联设备失败");
        }
        
        log.info("Element linked to equipment successfully");
    }
    
    @Override
    @Transactional
    public void linkElementToPipeline(String elementId, String pipelineId) {
        log.info("Linking element {} to pipeline {}", elementId, pipelineId);
        
        DiagramElement element = diagramElementRepository.selectById(elementId);
        if (element == null) {
            throw new BusinessException("ELEMENT_NOT_FOUND", "图元不存在");
        }
        
        element.setPipelineId(pipelineId);
        element.setUpdatedAt(LocalDateTime.now());
        
        int result = diagramElementRepository.updateById(element);
        if (result <= 0) {
            throw new SystemException("ELEMENT_UPDATE_FAILED", "图元关联管线失败");
        }
        
        log.info("Element linked to pipeline successfully");
    }
    
    @Override
    @Transactional
    public void linkElementToFlangePoint(String elementId, String flangePointId) {
        log.info("Linking element {} to flange point {}", elementId, flangePointId);
        
        DiagramElement element = diagramElementRepository.selectById(elementId);
        if (element == null) {
            throw new BusinessException("ELEMENT_NOT_FOUND", "图元不存在");
        }
        
        element.setFlangePointId(flangePointId);
        element.setUpdatedAt(LocalDateTime.now());
        
        int result = diagramElementRepository.updateById(element);
        if (result <= 0) {
            throw new SystemException("ELEMENT_UPDATE_FAILED", "图元关联法兰副点位失败");
        }
        
        log.info("Element linked to flange point successfully");
    }
    
    @Override
    public List<DiagramTreeNode> getDiagramLibrary(String organizationId) {
        log.info("Getting diagram library for organization: {}", organizationId);
        
        // 使用专门的DiagramLibraryService获取完整的树形结构
        return diagramLibraryService.getLibraryTree(organizationId);
    }
    
    @Override
    public List<DiagramDTO> getDiagramsByOrganization(String organizationId) {
        log.info("Getting diagrams by organization: {}", organizationId);
        
        List<Diagram> diagrams = diagramRepository.findByOrganizationId(organizationId);
        return diagrams.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<DiagramDTO> getDiagramsByType(String type) {
        log.info("Getting diagrams by type: {}", type);
        
        List<Diagram> diagrams = diagramRepository.findByType(type);
        return diagrams.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<DiagramDTO> getTemplateDiagrams() {
        log.info("Getting template diagrams");
        
        List<Diagram> diagrams = diagramRepository.findTemplates();
        return diagrams.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public DiagramElementDTO addElement(String diagramId, DiagramElementDTO elementDTO) {
        log.info("Adding element to diagram: {}", diagramId);
        
        // 验证流程图是否存在
        Diagram diagram = diagramRepository.selectById(diagramId);
        if (diagram == null) {
            throw new BusinessException("DIAGRAM_NOT_FOUND", "流程图不存在");
        }
        
        DiagramElement element = new DiagramElement();
        BeanUtils.copyProperties(elementDTO, element);
        element.setDiagramId(diagramId);
        element.setStatus(1); // 启用状态
        
        int result = diagramElementRepository.insert(element);
        if (result <= 0) {
            throw new SystemException("ELEMENT_CREATE_FAILED", "图元创建失败");
        }
        
        log.info("Element added successfully with id: {}", element.getId());
        return convertElementToDTO(element);
    }
    
    @Override
    @Transactional
    public DiagramElementDTO updateElement(String elementId, DiagramElementDTO elementDTO) {
        log.info("Updating element: {}", elementId);
        
        DiagramElement element = diagramElementRepository.selectById(elementId);
        if (element == null) {
            throw new BusinessException("ELEMENT_NOT_FOUND", "图元不存在");
        }
        
        // 更新属性
        if (StringUtils.hasText(elementDTO.getName())) {
            element.setName(elementDTO.getName());
        }
        if (StringUtils.hasText(elementDTO.getType())) {
            element.setType(elementDTO.getType());
        }
        if (elementDTO.getXCoordinate() != null) {
            element.setXCoordinate(elementDTO.getXCoordinate());
        }
        if (elementDTO.getYCoordinate() != null) {
            element.setYCoordinate(elementDTO.getYCoordinate());
        }
        
        element.setUpdatedAt(LocalDateTime.now());
        element.setUpdatedBy(elementDTO.getUpdatedBy());
        
        int result = diagramElementRepository.updateById(element);
        if (result <= 0) {
            throw new SystemException("ELEMENT_UPDATE_FAILED", "图元更新失败");
        }
        
        log.info("Element updated successfully: {}", elementId);
        return convertElementToDTO(element);
    }
    
    @Override
    @Transactional
    public void deleteElement(String elementId) {
        log.info("Deleting element: {}", elementId);
        
        DiagramElement element = diagramElementRepository.selectById(elementId);
        if (element == null) {
            throw new BusinessException("ELEMENT_NOT_FOUND", "图元不存在");
        }
        
        int result = diagramElementRepository.deleteById(elementId);
        if (result <= 0) {
            throw new SystemException("ELEMENT_DELETE_FAILED", "图元删除失败");
        }
        
        log.info("Element deleted successfully: {}", elementId);
    }
    
    @Override
    public List<DiagramElementDTO> getDiagramElements(String diagramId) {
        log.info("Getting elements for diagram: {}", diagramId);
        
        List<DiagramElement> elements = diagramElementRepository.findByDiagramId(diagramId);
        return elements.stream()
                .map(this::convertElementToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public void batchUpdateElementPositions(List<DiagramElementDTO> elements) {
        log.info("Batch updating element positions, count: {}", elements.size());
        
        for (DiagramElementDTO elementDTO : elements) {
            DiagramElement element = diagramElementRepository.selectById(elementDTO.getId());
            if (element != null) {
                element.setXCoordinate(elementDTO.getXCoordinate());
                element.setYCoordinate(elementDTO.getYCoordinate());
                element.setUpdatedAt(LocalDateTime.now());
                
                diagramElementRepository.updateById(element);
            }
        }
        
        log.info("Batch update completed");
    }
    
    @Override
    @Transactional
    public DiagramDTO copyDiagram(String sourceId, String targetName, String organizationId) {
        log.info("Copying diagram {} to new diagram {}", sourceId, targetName);
        
        // 获取源流程图
        Diagram sourceDiagram = diagramRepository.selectById(sourceId);
        if (sourceDiagram == null) {
            throw new BusinessException("DIAGRAM_NOT_FOUND", "源流程图不存在");
        }
        
        // 创建新流程图
        Diagram newDiagram = new Diagram();
        BeanUtils.copyProperties(sourceDiagram, newDiagram);
        newDiagram.setId(null); // 清空ID，让数据库自动生成
        newDiagram.setName(targetName);
        newDiagram.setOrganizationId(organizationId);
        newDiagram.setCreatedAt(null);
        newDiagram.setUpdatedAt(null);
        
        int result = diagramRepository.insert(newDiagram);
        if (result <= 0) {
            throw new SystemException("DIAGRAM_COPY_FAILED", "流程图复制失败");
        }
        
        // 复制图元
        List<DiagramElement> sourceElements = diagramElementRepository.findByDiagramId(sourceId);
        for (DiagramElement sourceElement : sourceElements) {
            DiagramElement newElement = new DiagramElement();
            BeanUtils.copyProperties(sourceElement, newElement);
            newElement.setId(null); // 清空ID
            newElement.setDiagramId(newDiagram.getId());
            newElement.setCreatedAt(null);
            newElement.setUpdatedAt(null);
            
            diagramElementRepository.insert(newElement);
        }
        
        log.info("Diagram copied successfully, new id: {}", newDiagram.getId());
        return convertToDTO(newDiagram);
    }
    
    /**
     * 转换实体为DTO
     */
    private DiagramDTO convertToDTO(Diagram diagram) {
        DiagramDTO dto = new DiagramDTO();
        BeanUtils.copyProperties(diagram, dto);
        
        // 设置组织名称
        if (StringUtils.hasText(diagram.getOrganizationId())) {
            Organization organization = organizationRepository.selectById(diagram.getOrganizationId());
            if (organization != null) {
                dto.setOrganizationName(organization.getName());
            }
        }
        
        // 设置图库名称
        if (StringUtils.hasText(diagram.getLibraryId())) {
            DiagramLibrary library = diagramLibraryRepository.selectById(diagram.getLibraryId());
            if (library != null) {
                dto.setLibraryName(library.getName());
            }
        }
        
        return dto;
    }
    
    /**
     * 转换图元实体为DTO
     */
    private DiagramElementDTO convertElementToDTO(DiagramElement element) {
        DiagramElementDTO dto = new DiagramElementDTO();
        BeanUtils.copyProperties(element, dto);
        return dto;
    }
    
    @Override
    @Transactional
    public FileProcessingResult uploadDiagramFile(MultipartFile file, String organizationId, String diagramId) {
        log.info("Uploading diagram file: {}, organization: {}, diagram: {}", 
                file.getOriginalFilename(), organizationId, diagramId);
        
        // 验证组织是否存在
        Organization organization = organizationRepository.selectById(organizationId);
        if (organization == null) {
            throw new BusinessException("ORGANIZATION_NOT_FOUND", "指定的组织不存在");
        }
        
        // 如果指定了流程图ID，验证流程图是否存在
        if (StringUtils.hasText(diagramId)) {
            Diagram diagram = diagramRepository.selectById(diagramId);
            if (diagram == null) {
                throw new BusinessException("DIAGRAM_NOT_FOUND", "指定的流程图不存在");
            }
        }
        
        return fileProcessingService.uploadAndProcessFile(file, organizationId, diagramId);
    }
    
    @Override
    @Transactional
    public DiagramDTO createDiagramFromFile(FileProcessingResult fileProcessingResult, String diagramName, 
                                          String organizationId, String createdBy) {
        log.info("Creating diagram from file: {}, name: {}", 
                fileProcessingResult.getFileName(), diagramName);
        
        if (fileProcessingResult.getStatus() == FileProcessingResult.ProcessingStatus.FAILED ||
            fileProcessingResult.getStatus() == FileProcessingResult.ProcessingStatus.UNSUPPORTED) {
            throw new BusinessException("FILE_PROCESSING_FAILED", 
                    "无法从处理失败的文件创建流程图: " + fileProcessingResult.getErrorMessage());
        }
        
        // 创建流程图请求
        CreateDiagramRequest request = new CreateDiagramRequest();
        request.setName(diagramName);
        request.setOrganizationId(organizationId);
        request.setType("uploaded"); // 标记为上传类型
        request.setVersion("1.0");
        request.setDescription("从文件 " + fileProcessingResult.getFileName() + " 创建");
        request.setCreatedBy(createdBy);
        request.setOriginalFileUrl(fileProcessingResult.getOriginalFileUrl());
        request.setOriginalFileType(fileProcessingResult.getFileType());
        
        // 如果有SVG数据，设置SVG数据
        if (StringUtils.hasText(fileProcessingResult.getSvgData())) {
            request.setSvgData(fileProcessingResult.getSvgData());
        }
        
        DiagramDTO diagramDTO = createDiagram(request);
        
        log.info("Diagram created from file successfully: {}", diagramDTO.getId());
        return diagramDTO;
    }
    
    @Override
    public String getDiagramPreviewUrl(String diagramId) {
        log.info("Getting preview URL for diagram: {}", diagramId);
        
        Diagram diagram = diagramRepository.selectById(diagramId);
        if (diagram == null) {
            throw new BusinessException("DIAGRAM_NOT_FOUND", "流程图不存在");
        }
        
        // 如果有原始文件，返回原始文件的预览URL
        if (StringUtils.hasText(diagram.getOriginalFileUrl()) && 
            StringUtils.hasText(diagram.getOriginalFileType())) {
            return fileProcessingService.generatePreviewUrl(
                    diagram.getOriginalFileUrl(), diagram.getOriginalFileType());
        }
        
        // 如果只有SVG数据，可以直接预览SVG
        if (StringUtils.hasText(diagram.getSvgData())) {
            // 返回SVG预览的特殊URL
            return "/api/diagrams/" + diagramId + "/preview/svg";
        }
        
        return null;
    }
    
    @Override
    public byte[] convertDiagramToFormat(String diagramId, String targetFormat) {
        log.info("Converting diagram {} to format: {}", diagramId, targetFormat);
        
        Diagram diagram = diagramRepository.selectById(diagramId);
        if (diagram == null) {
            throw new BusinessException("DIAGRAM_NOT_FOUND", "流程图不存在");
        }
        
        if (!StringUtils.hasText(diagram.getSvgData())) {
            throw new BusinessException("SVG_DATA_NOT_FOUND", "流程图SVG数据不存在，无法转换");
        }
        
        try {
            switch (targetFormat.toLowerCase()) {
                case "pdf":
                    return svgToPdfConverter.convert(diagram.getSvgData());
                case "png":
                    return convertSvgToPng(diagram.getSvgData());
                case "jpg":
                case "jpeg":
                    return convertSvgToJpeg(diagram.getSvgData());
                case "svg":
                    return diagram.getSvgData().getBytes("UTF-8");
                default:
                    throw new BusinessException("UNSUPPORTED_FORMAT", 
                            "不支持的转换格式: " + targetFormat);
            }
        } catch (Exception e) {
            log.error("Failed to convert diagram to format {}: {}", targetFormat, e.getMessage(), e);
            throw new SystemException("FORMAT_CONVERSION_FAILED", 
                    "格式转换失败: " + e.getMessage());
        }
    }
    
    /**
     * 将SVG转换为PNG格式
     * 注意：这是一个简化的实现，实际项目中可能需要使用专门的图形处理库
     */
    private byte[] convertSvgToPng(String svgData) throws Exception {
        // 这里应该使用图形处理库如Apache Batik进行实际转换
        // 当前返回一个占位符实现
        log.warn("PNG conversion not fully implemented, returning placeholder");
        throw new SystemException("PNG_CONVERSION_NOT_IMPLEMENTED", 
                "PNG转换功能需要集成专门的图形处理库");
    }
    
    /**
     * 将SVG转换为JPEG格式
     * 注意：这是一个简化的实现，实际项目中可能需要使用专门的图形处理库
     */
    private byte[] convertSvgToJpeg(String svgData) throws Exception {
        // 这里应该使用图形处理库如Apache Batik进行实际转换
        // 当前返回一个占位符实现
        log.warn("JPEG conversion not fully implemented, returning placeholder");
        throw new SystemException("JPEG_CONVERSION_NOT_IMPLEMENTED", 
                "JPEG转换功能需要集成专门的图形处理库");
    }
    
    @Override
    public List<DiagramDTO> searchDiagrams(String keyword, String organizationId, String type, String libraryId) {
        log.info("Searching diagrams with keyword: {}, organization: {}, type: {}, library: {}", 
                keyword, organizationId, type, libraryId);
        
        QueryWrapper<Diagram> wrapper = new QueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like("name", keyword)
                    .or().like("description", keyword));
        }
        
        if (StringUtils.hasText(organizationId)) {
            wrapper.eq("organization_id", organizationId);
        }
        
        if (StringUtils.hasText(type)) {
            wrapper.eq("type", type);
        }
        
        if (StringUtils.hasText(libraryId)) {
            wrapper.eq("library_id", libraryId);
        }
        
        wrapper.orderByDesc("created_at");
        
        List<Diagram> diagrams = diagramRepository.selectList(wrapper);
        return diagrams.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<DiagramDTO> getDiagramsByLibrary(String libraryId) {
        log.info("Getting diagrams by library: {}", libraryId);
        
        List<Diagram> diagrams = diagramRepository.findByLibraryId(libraryId);
        return diagrams.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
}