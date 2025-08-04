package com.blindplate.service.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

/**
 * 流程图库树形节点数据传输对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiagramTreeNode {
    
    /**
     * 节点ID
     */
    private String id;
    
    /**
     * 节点名称
     */
    private String name;
    
    /**
     * 节点类型：organization-组织, library-图库, diagram-流程图
     */
    private String type;
    
    /**
     * 父节点ID
     */
    private String parentId;
    
    /**
     * 节点层级
     */
    private Integer level;
    
    /**
     * 排序序号
     */
    private Integer sortOrder;
    
    /**
     * 节点描述
     */
    private String description;
    
    /**
     * 是否为叶子节点
     */
    private Boolean isLeaf;
    
    /**
     * 子节点列表
     */
    private List<DiagramTreeNode> children;
    
    /**
     * 扩展属性（JSON格式）
     */
    private String properties;
    
    /**
     * 图标
     */
    private String icon;
    
    /**
     * 节点状态
     */
    private Integer status;
}