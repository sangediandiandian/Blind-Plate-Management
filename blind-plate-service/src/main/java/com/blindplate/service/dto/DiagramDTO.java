package com.blindplate.service.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 流程图数据传输对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiagramDTO {
    
    /**
     * 主键ID
     */
    private String id;
    
    /**
     * 流程图名称
     */
    private String name;
    
    /**
     * 所属组织ID
     */
    private String organizationId;
    
    /**
     * 所属组织名称
     */
    private String organizationName;
    
    /**
     * 流程图类型
     */
    private String type;
    
    /**
     * 流程图版本
     */
    private String version;
    
    /**
     * SVG矢量图数据
     */
    private String svgData;
    
    /**
     * PDF文件URL
     */
    private String pdfUrl;
    
    /**
     * 原始文件URL
     */
    private String originalFileUrl;
    
    /**
     * 原始文件类型
     */
    private String originalFileType;
    
    /**
     * 流程图描述
     */
    private String description;
    
    /**
     * 流程图库ID
     */
    private String libraryId;
    
    /**
     * 流程图库名称
     */
    private String libraryName;
    
    /**
     * 状态
     */
    private Integer status;
    
    /**
     * 是否为模板
     */
    private Integer isTemplate;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    /**
     * 创建人
     */
    private String createdBy;
    
    /**
     * 更新人
     */
    private String updatedBy;
    
    /**
     * 流程图元素列表
     */
    private List<DiagramElementDTO> elements;
    
    /**
     * 图元数量
     */
    private Integer elementCount;
}