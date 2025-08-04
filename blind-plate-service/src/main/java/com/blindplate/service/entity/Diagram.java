package com.blindplate.service.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 流程图实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("diagram")
public class Diagram {
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;
    
    /**
     * 流程图名称
     */
    @TableField("name")
    private String name;
    
    /**
     * 所属组织ID
     */
    @TableField("organization_id")
    private String organizationId;
    
    /**
     * 流程图类型：工艺流程图、管道仪表图等
     */
    @TableField("type")
    private String type;
    
    /**
     * 流程图版本
     */
    @TableField("version")
    private String version;
    
    /**
     * SVG矢量图数据
     */
    @TableField("svg_data")
    private String svgData;
    
    /**
     * PDF文件URL
     */
    @TableField("pdf_url")
    private String pdfUrl;
    
    /**
     * 原始文件URL（CAD/Visio/JPG等）
     */
    @TableField("original_file_url")
    private String originalFileUrl;
    
    /**
     * 原始文件类型
     */
    @TableField("original_file_type")
    private String originalFileType;
    
    /**
     * 流程图描述
     */
    @TableField("description")
    private String description;
    
    /**
     * 流程图库ID
     */
    @TableField("library_id")
    private String libraryId;
    
    /**
     * 状态：1-启用，0-禁用，2-草稿
     */
    @TableField("status")
    private Integer status;
    
    /**
     * 是否为模板：1-是，0-否
     */
    @TableField("is_template")
    private Integer isTemplate;
    
    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    /**
     * 创建人
     */
    @TableField("created_by")
    private String createdBy;
    
    /**
     * 更新人
     */
    @TableField("updated_by")
    private String updatedBy;
    
    /**
     * 逻辑删除标识：0-未删除，1-已删除
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;
    
    /**
     * 所属组织信息（非数据库字段）
     */
    @TableField(exist = false)
    private Organization organization;
    
    /**
     * 流程图元素列表（非数据库字段）
     */
    @TableField(exist = false)
    private List<DiagramElement> elements;
    
    /**
     * 所属流程图库信息（非数据库字段）
     */
    @TableField(exist = false)
    private DiagramLibrary library;
}