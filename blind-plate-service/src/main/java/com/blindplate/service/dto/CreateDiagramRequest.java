package com.blindplate.service.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 创建流程图请求对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateDiagramRequest {
    
    /**
     * 流程图名称
     */
    @NotBlank(message = "流程图名称不能为空")
    private String name;
    
    /**
     * 所属组织ID
     */
    @NotBlank(message = "所属组织ID不能为空")
    private String organizationId;
    
    /**
     * 流程图类型
     */
    @NotBlank(message = "流程图类型不能为空")
    private String type;
    
    /**
     * 流程图版本
     */
    private String version;
    
    /**
     * 流程图描述
     */
    private String description;
    
    /**
     * 流程图库ID
     */
    private String libraryId;
    
    /**
     * 是否为模板
     */
    private Integer isTemplate;
    
    /**
     * 初始SVG数据
     */
    private String svgData;
    
    /**
     * 原始文件URL
     */
    private String originalFileUrl;
    
    /**
     * 原始文件类型
     */
    private String originalFileType;
    
    /**
     * 创建人
     */
    @NotBlank(message = "创建人不能为空")
    private String createdBy;
}