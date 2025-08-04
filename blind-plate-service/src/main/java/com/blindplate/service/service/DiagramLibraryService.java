package com.blindplate.service.service;

import com.blindplate.service.dto.DiagramTreeNode;
import com.blindplate.service.entity.DiagramLibrary;

import java.util.List;

/**
 * 流程图库管理服务接口
 * 处理流程图库的分类、索引、搜索和过滤功能
 */
public interface DiagramLibraryService {
    
    /**
     * 创建流程图库
     * @param library 流程图库实体
     * @return 创建的流程图库
     */
    DiagramLibrary createLibrary(DiagramLibrary library);
    
    /**
     * 更新流程图库
     * @param libraryId 流程图库ID
     * @param library 流程图库实体
     * @return 更新后的流程图库
     */
    DiagramLibrary updateLibrary(String libraryId, DiagramLibrary library);
    
    /**
     * 删除流程图库
     * @param libraryId 流程图库ID
     */
    void deleteLibrary(String libraryId);
    
    /**
     * 获取流程图库详情
     * @param libraryId 流程图库ID
     * @return 流程图库实体
     */
    DiagramLibrary getLibrary(String libraryId);
    
    /**
     * 获取组织的流程图库树形结构
     * @param organizationId 组织ID
     * @return 树形节点列表
     */
    List<DiagramTreeNode> getLibraryTree(String organizationId);
    
    /**
     * 获取根级流程图库列表
     * @param organizationId 组织ID
     * @return 根级流程图库列表
     */
    List<DiagramLibrary> getRootLibraries(String organizationId);
    
    /**
     * 获取子流程图库列表
     * @param parentId 父级流程图库ID
     * @return 子流程图库列表
     */
    List<DiagramLibrary> getChildLibraries(String parentId);
    
    /**
     * 移动流程图库到新的父级
     * @param libraryId 流程图库ID
     * @param newParentId 新父级ID
     */
    void moveLibrary(String libraryId, String newParentId);
    
    /**
     * 搜索流程图库
     * @param keyword 搜索关键词
     * @param organizationId 组织ID（可选）
     * @param type 图库类型（可选）
     * @return 匹配的流程图库列表
     */
    List<DiagramLibrary> searchLibraries(String keyword, String organizationId, String type);
    
    /**
     * 按类型过滤流程图库
     * @param type 图库类型
     * @param organizationId 组织ID（可选）
     * @return 过滤后的流程图库列表
     */
    List<DiagramLibrary> filterLibrariesByType(String type, String organizationId);
    
    /**
     * 获取叶子节点流程图库列表
     * @param organizationId 组织ID（可选）
     * @return 叶子节点流程图库列表
     */
    List<DiagramLibrary> getLeafLibraries(String organizationId);
    
    /**
     * 获取指定层级的流程图库列表
     * @param level 层级
     * @param organizationId 组织ID（可选）
     * @return 指定层级的流程图库列表
     */
    List<DiagramLibrary> getLibrariesByLevel(Integer level, String organizationId);
    
    /**
     * 批量创建流程图库
     * @param libraries 流程图库列表
     * @return 创建的流程图库列表
     */
    List<DiagramLibrary> batchCreateLibraries(List<DiagramLibrary> libraries);
    
    /**
     * 重建流程图库索引
     * @param organizationId 组织ID
     */
    void rebuildLibraryIndex(String organizationId);
    
    /**
     * 获取流程图库统计信息
     * @param libraryId 流程图库ID
     * @return 统计信息（包含子库数量、流程图数量等）
     */
    LibraryStatistics getLibraryStatistics(String libraryId);
    
    /**
     * 流程图库统计信息内部类
     */
    class LibraryStatistics {
        private int childLibraryCount;
        private int diagramCount;
        private int totalDiagramCount; // 包含子库的流程图总数
        
        // 构造函数、getter和setter
        public LibraryStatistics() {}
        
        public LibraryStatistics(int childLibraryCount, int diagramCount, int totalDiagramCount) {
            this.childLibraryCount = childLibraryCount;
            this.diagramCount = diagramCount;
            this.totalDiagramCount = totalDiagramCount;
        }
        
        public int getChildLibraryCount() { return childLibraryCount; }
        public void setChildLibraryCount(int childLibraryCount) { this.childLibraryCount = childLibraryCount; }
        
        public int getDiagramCount() { return diagramCount; }
        public void setDiagramCount(int diagramCount) { this.diagramCount = diagramCount; }
        
        public int getTotalDiagramCount() { return totalDiagramCount; }
        public void setTotalDiagramCount(int totalDiagramCount) { this.totalDiagramCount = totalDiagramCount; }
    }
}