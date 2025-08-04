package com.blindplate.service.service;

import com.blindplate.service.dto.DiagramDTO;
import com.blindplate.service.dto.DiagramElementDTO;
import com.blindplate.service.dto.DiagramTreeNode;
import com.blindplate.service.dto.CreateDiagramRequest;
import com.blindplate.service.dto.FileProcessingResult;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 流程图绘制服务接口
 * 处理工艺流程图的绘制、存储、转换和管理
 */
public interface ProcessDiagramService {
    
    /**
     * 创建流程图
     * @param request 创建流程图请求
     * @return 流程图DTO
     */
    DiagramDTO createDiagram(CreateDiagramRequest request);
    
    /**
     * 保存矢量图数据
     * @param diagramId 流程图ID
     * @param svgData SVG数据
     */
    void saveDiagramData(String diagramId, String svgData);
    
    /**
     * 获取流程图详情
     * @param diagramId 流程图ID
     * @return 流程图DTO
     */
    DiagramDTO getDiagram(String diagramId);
    
    /**
     * 更新流程图基本信息
     * @param diagramId 流程图ID
     * @param diagramDTO 流程图数据
     * @return 更新后的流程图DTO
     */
    DiagramDTO updateDiagram(String diagramId, DiagramDTO diagramDTO);
    
    /**
     * 删除流程图
     * @param diagramId 流程图ID
     */
    void deleteDiagram(String diagramId);
    
    /**
     * 转换为PDF
     * @param diagramId 流程图ID
     * @return PDF字节数组
     */
    byte[] convertToPdf(String diagramId);
    
    /**
     * 图元关联设备数据
     * @param elementId 图元ID
     * @param equipmentId 设备ID
     */
    void linkElementToEquipment(String elementId, String equipmentId);
    
    /**
     * 图元关联管线数据
     * @param elementId 图元ID
     * @param pipelineId 管线ID
     */
    void linkElementToPipeline(String elementId, String pipelineId);
    
    /**
     * 图元关联法兰副点位
     * @param elementId 图元ID
     * @param flangePointId 法兰副点位ID
     */
    void linkElementToFlangePoint(String elementId, String flangePointId);
    
    /**
     * 获取流程图库树形结构
     * @param organizationId 组织ID
     * @return 流程图库树形节点列表
     */
    List<DiagramTreeNode> getDiagramLibrary(String organizationId);
    
    /**
     * 根据组织ID获取流程图列表
     * @param organizationId 组织ID
     * @return 流程图DTO列表
     */
    List<DiagramDTO> getDiagramsByOrganization(String organizationId);
    
    /**
     * 根据类型获取流程图列表
     * @param type 流程图类型
     * @return 流程图DTO列表
     */
    List<DiagramDTO> getDiagramsByType(String type);
    
    /**
     * 获取模板流程图列表
     * @return 模板流程图DTO列表
     */
    List<DiagramDTO> getTemplateDiagrams();
    
    /**
     * 添加图元到流程图
     * @param diagramId 流程图ID
     * @param elementDTO 图元DTO
     * @return 添加的图元DTO
     */
    DiagramElementDTO addElement(String diagramId, DiagramElementDTO elementDTO);
    
    /**
     * 更新图元
     * @param elementId 图元ID
     * @param elementDTO 图元DTO
     * @return 更新后的图元DTO
     */
    DiagramElementDTO updateElement(String elementId, DiagramElementDTO elementDTO);
    
    /**
     * 删除图元
     * @param elementId 图元ID
     */
    void deleteElement(String elementId);
    
    /**
     * 获取流程图的所有图元
     * @param diagramId 流程图ID
     * @return 图元DTO列表
     */
    List<DiagramElementDTO> getDiagramElements(String diagramId);
    
    /**
     * 批量更新图元位置
     * @param elements 图元列表
     */
    void batchUpdateElementPositions(List<DiagramElementDTO> elements);
    
    /**
     * 复制流程图
     * @param sourceId 源流程图ID
     * @param targetName 目标流程图名称
     * @param organizationId 目标组织ID
     * @return 新流程图DTO
     */
    DiagramDTO copyDiagram(String sourceId, String targetName, String organizationId);
    
    /**
     * 上传并处理多格式文档
     * @param file 上传的文件
     * @param organizationId 组织ID
     * @param diagramId 流程图ID（可选）
     * @return 文件处理结果
     */
    FileProcessingResult uploadDiagramFile(MultipartFile file, String organizationId, String diagramId);
    
    /**
     * 从上传的文件创建流程图
     * @param fileProcessingResult 文件处理结果
     * @param diagramName 流程图名称
     * @param organizationId 组织ID
     * @param createdBy 创建者
     * @return 创建的流程图DTO
     */
    DiagramDTO createDiagramFromFile(FileProcessingResult fileProcessingResult, String diagramName, 
                                   String organizationId, String createdBy);
    
    /**
     * 获取文件预览信息
     * @param diagramId 流程图ID
     * @return 预览URL和相关信息
     */
    String getDiagramPreviewUrl(String diagramId);
    
    /**
     * 转换流程图为指定格式
     * @param diagramId 流程图ID
     * @param targetFormat 目标格式（pdf, png, jpg等）
     * @return 转换后的文件字节数组
     */
    byte[] convertDiagramToFormat(String diagramId, String targetFormat);
    
    /**
     * 搜索流程图
     * @param keyword 搜索关键词
     * @param organizationId 组织ID（可选）
     * @param type 流程图类型（可选）
     * @param libraryId 流程图库ID（可选）
     * @return 匹配的流程图列表
     */
    List<DiagramDTO> searchDiagrams(String keyword, String organizationId, String type, String libraryId);
    
    /**
     * 按流程图库过滤流程图
     * @param libraryId 流程图库ID
     * @return 过滤后的流程图列表
     */
    List<DiagramDTO> getDiagramsByLibrary(String libraryId);
}