package com.blindplate.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.blindplate.common.exception.BusinessException;
import com.blindplate.service.dto.DiagramTreeNode;
import com.blindplate.service.entity.Diagram;
import com.blindplate.service.entity.DiagramLibrary;
import com.blindplate.service.repository.DiagramLibraryRepository;
import com.blindplate.service.repository.DiagramRepository;
import com.blindplate.service.service.DiagramLibraryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 流程图库管理服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DiagramLibraryServiceImpl implements DiagramLibraryService {
    
    private final DiagramLibraryRepository diagramLibraryRepository;
    private final DiagramRepository diagramRepository;
    
    @Override
    @Transactional
    public DiagramLibrary createLibrary(DiagramLibrary library) {
        log.info("Creating diagram library: {}", library.getName());
        
        // 验证必填字段
        validateLibrary(library);
        
        // 设置层级和路径
        setLibraryHierarchy(library);
        
        // 更新父级的叶子节点状态
        updateParentLeafStatus(library.getParentId());
        
        diagramLibraryRepository.insert(library);
        log.info("Created diagram library with ID: {}", library.getId());
        
        return library;
    }
    
    @Override
    @Transactional
    public DiagramLibrary updateLibrary(String libraryId, DiagramLibrary library) {
        log.info("Updating diagram library: {}", libraryId);
        
        DiagramLibrary existingLibrary = getLibrary(libraryId);
        if (existingLibrary == null) {
            throw new BusinessException("LIBRARY_NOT_FOUND", "流程图库不存在");
        }
        
        // 更新基本信息
        existingLibrary.setName(library.getName());
        existingLibrary.setDescription(library.getDescription());
        existingLibrary.setType(library.getType());
        existingLibrary.setCode(library.getCode());
        existingLibrary.setSortOrder(library.getSortOrder());
        existingLibrary.setStatus(library.getStatus());
        existingLibrary.setUpdatedBy(library.getUpdatedBy());
        
        diagramLibraryRepository.updateById(existingLibrary);
        log.info("Updated diagram library: {}", libraryId);
        
        return existingLibrary;
    }
    
    @Override
    @Transactional
    public void deleteLibrary(String libraryId) {
        log.info("Deleting diagram library: {}", libraryId);
        
        DiagramLibrary library = getLibrary(libraryId);
        if (library == null) {
            throw new BusinessException("LIBRARY_NOT_FOUND", "流程图库不存在");
        }
        
        // 检查是否有子库
        List<DiagramLibrary> children = getChildLibraries(libraryId);
        if (!children.isEmpty()) {
            throw new BusinessException("LIBRARY_HAS_CHILDREN", "该流程图库包含子库，无法删除");
        }
        
        // 检查是否有流程图
        List<Diagram> diagrams = diagramRepository.findByLibraryId(libraryId);
        if (!diagrams.isEmpty()) {
            throw new BusinessException("LIBRARY_HAS_DIAGRAMS", "该流程图库包含流程图，无法删除");
        }
        
        // 逻辑删除
        diagramLibraryRepository.deleteById(libraryId);
        
        // 更新父级的叶子节点状态
        updateParentLeafStatus(library.getParentId());
        
        log.info("Deleted diagram library: {}", libraryId);
    }
    
    @Override
    public DiagramLibrary getLibrary(String libraryId) {
        return diagramLibraryRepository.selectById(libraryId);
    }
    
    @Override
    public List<DiagramTreeNode> getLibraryTree(String organizationId) {
        log.info("Getting library tree for organization: {}", organizationId);
        
        List<DiagramLibrary> allLibraries;
        if (StringUtils.hasText(organizationId)) {
            allLibraries = diagramLibraryRepository.findByOrganizationId(organizationId);
        } else {
            QueryWrapper<DiagramLibrary> wrapper = new QueryWrapper<>();
            wrapper.orderByAsc("sort_order", "created_at");
            allLibraries = diagramLibraryRepository.selectList(wrapper);
        }
        
        // 构建树形结构
        return buildLibraryTree(allLibraries);
    }
    
    @Override
    public List<DiagramLibrary> getRootLibraries(String organizationId) {
        if (StringUtils.hasText(organizationId)) {
            return diagramLibraryRepository.findRootLibrariesByOrganizationId(organizationId);
        } else {
            return diagramLibraryRepository.findRootLibraries();
        }
    }
    
    @Override
    public List<DiagramLibrary> getChildLibraries(String parentId) {
        return diagramLibraryRepository.findByParentId(parentId);
    }
    
    @Override
    @Transactional
    public void moveLibrary(String libraryId, String newParentId) {
        log.info("Moving library {} to parent {}", libraryId, newParentId);
        
        DiagramLibrary library = getLibrary(libraryId);
        if (library == null) {
            throw new BusinessException("LIBRARY_NOT_FOUND", "流程图库不存在");
        }
        
        // 验证新父级存在（如果不为空）
        if (StringUtils.hasText(newParentId)) {
            DiagramLibrary newParent = getLibrary(newParentId);
            if (newParent == null) {
                throw new BusinessException("PARENT_LIBRARY_NOT_FOUND", "目标父级流程图库不存在");
            }
            
            // 检查是否会形成循环引用
            if (isCircularReference(libraryId, newParentId)) {
                throw new BusinessException("CIRCULAR_REFERENCE", "移动操作会形成循环引用");
            }
        }
        
        String oldParentId = library.getParentId();
        
        // 更新父级ID
        library.setParentId(newParentId);
        
        // 重新设置层级和路径
        setLibraryHierarchy(library);
        
        diagramLibraryRepository.updateById(library);
        
        // 更新所有子孙节点的层级和路径
        updateDescendantHierarchy(libraryId);
        
        // 更新旧父级和新父级的叶子节点状态
        updateParentLeafStatus(oldParentId);
        updateParentLeafStatus(newParentId);
        
        log.info("Moved library {} from parent {} to parent {}", libraryId, oldParentId, newParentId);
    }
    
    @Override
    public List<DiagramLibrary> searchLibraries(String keyword, String organizationId, String type) {
        log.info("Searching libraries with keyword: {}, organization: {}, type: {}", keyword, organizationId, type);
        
        QueryWrapper<DiagramLibrary> wrapper = new QueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like("name", keyword)
                    .or().like("description", keyword)
                    .or().like("code", keyword));
        }
        
        if (StringUtils.hasText(organizationId)) {
            wrapper.eq("organization_id", organizationId);
        }
        
        if (StringUtils.hasText(type)) {
            wrapper.eq("type", type);
        }
        
        wrapper.orderByAsc("sort_order", "created_at");
        
        return diagramLibraryRepository.selectList(wrapper);
    }
    
    @Override
    public List<DiagramLibrary> filterLibrariesByType(String type, String organizationId) {
        QueryWrapper<DiagramLibrary> wrapper = new QueryWrapper<>();
        wrapper.eq("type", type);
        
        if (StringUtils.hasText(organizationId)) {
            wrapper.eq("organization_id", organizationId);
        }
        
        wrapper.orderByAsc("sort_order", "created_at");
        
        return diagramLibraryRepository.selectList(wrapper);
    }
    
    @Override
    public List<DiagramLibrary> getLeafLibraries(String organizationId) {
        QueryWrapper<DiagramLibrary> wrapper = new QueryWrapper<>();
        wrapper.eq("is_leaf", 1);
        
        if (StringUtils.hasText(organizationId)) {
            wrapper.eq("organization_id", organizationId);
        }
        
        wrapper.orderByAsc("sort_order", "created_at");
        
        return diagramLibraryRepository.selectList(wrapper);
    }
    
    @Override
    public List<DiagramLibrary> getLibrariesByLevel(Integer level, String organizationId) {
        QueryWrapper<DiagramLibrary> wrapper = new QueryWrapper<>();
        wrapper.eq("level", level);
        
        if (StringUtils.hasText(organizationId)) {
            wrapper.eq("organization_id", organizationId);
        }
        
        wrapper.orderByAsc("sort_order", "created_at");
        
        return diagramLibraryRepository.selectList(wrapper);
    }
    
    @Override
    @Transactional
    public List<DiagramLibrary> batchCreateLibraries(List<DiagramLibrary> libraries) {
        log.info("Batch creating {} libraries", libraries.size());
        
        List<DiagramLibrary> createdLibraries = new ArrayList<>();
        
        for (DiagramLibrary library : libraries) {
            try {
                DiagramLibrary created = createLibrary(library);
                createdLibraries.add(created);
            } catch (Exception e) {
                log.error("Failed to create library: {}", library.getName(), e);
                // 继续处理其他库，不中断整个批量操作
            }
        }
        
        log.info("Batch created {} out of {} libraries", createdLibraries.size(), libraries.size());
        return createdLibraries;
    }
    
    @Override
    @Transactional
    public void rebuildLibraryIndex(String organizationId) {
        log.info("Rebuilding library index for organization: {}", organizationId);
        
        List<DiagramLibrary> libraries;
        if (StringUtils.hasText(organizationId)) {
            libraries = diagramLibraryRepository.findByOrganizationId(organizationId);
        } else {
            QueryWrapper<DiagramLibrary> wrapper = new QueryWrapper<>();
            libraries = diagramLibraryRepository.selectList(wrapper);
        }
        
        // 重新计算所有库的层级和路径
        for (DiagramLibrary library : libraries) {
            setLibraryHierarchy(library);
            diagramLibraryRepository.updateById(library);
        }
        
        log.info("Rebuilt library index for {} libraries", libraries.size());
    }
    
    @Override
    public LibraryStatistics getLibraryStatistics(String libraryId) {
        DiagramLibrary library = getLibrary(libraryId);
        if (library == null) {
            throw new BusinessException("LIBRARY_NOT_FOUND", "流程图库不存在");
        }
        
        // 统计子库数量
        int childLibraryCount = diagramLibraryRepository.countByParentId(libraryId);
        
        // 统计直接包含的流程图数量
        List<Diagram> diagrams = diagramRepository.findByLibraryId(libraryId);
        int diagramCount = diagrams.size();
        
        // 统计包含子库的流程图总数
        int totalDiagramCount = calculateTotalDiagramCount(libraryId);
        
        return new LibraryStatistics(childLibraryCount, diagramCount, totalDiagramCount);
    }
    
    /**
     * 验证流程图库数据
     */
    private void validateLibrary(DiagramLibrary library) {
        if (!StringUtils.hasText(library.getName())) {
            throw new BusinessException("LIBRARY_NAME_REQUIRED", "流程图库名称不能为空");
        }
        
        if (!StringUtils.hasText(library.getOrganizationId())) {
            throw new BusinessException("ORGANIZATION_ID_REQUIRED", "组织ID不能为空");
        }
        
        // 检查同级下名称是否重复
        QueryWrapper<DiagramLibrary> wrapper = new QueryWrapper<>();
        wrapper.eq("name", library.getName())
                .eq("organization_id", library.getOrganizationId());
        
        if (StringUtils.hasText(library.getParentId())) {
            wrapper.eq("parent_id", library.getParentId());
        } else {
            wrapper.isNull("parent_id");
        }
        
        if (StringUtils.hasText(library.getId())) {
            wrapper.ne("id", library.getId());
        }
        
        long count = diagramLibraryRepository.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException("LIBRARY_NAME_DUPLICATE", "同级下已存在相同名称的流程图库");
        }
    }
    
    /**
     * 设置流程图库的层级和路径
     */
    private void setLibraryHierarchy(DiagramLibrary library) {
        if (!StringUtils.hasText(library.getParentId())) {
            // 根级库
            library.setLevel(1);
            library.setPath("/" + library.getId());
        } else {
            // 子级库
            DiagramLibrary parent = getLibrary(library.getParentId());
            if (parent == null) {
                throw new BusinessException("PARENT_LIBRARY_NOT_FOUND", "父级流程图库不存在");
            }
            
            library.setLevel(parent.getLevel() + 1);
            library.setPath(parent.getPath() + "/" + library.getId());
        }
        
        // 设置叶子节点状态（新创建的库默认为叶子节点）
        if (library.getIsLeaf() == null) {
            library.setIsLeaf(1);
        }
    }
    
    /**
     * 更新父级的叶子节点状态
     */
    private void updateParentLeafStatus(String parentId) {
        if (!StringUtils.hasText(parentId)) {
            return;
        }
        
        DiagramLibrary parent = getLibrary(parentId);
        if (parent == null) {
            return;
        }
        
        int childCount = diagramLibraryRepository.countByParentId(parentId);
        parent.setIsLeaf(childCount == 0 ? 1 : 0);
        diagramLibraryRepository.updateById(parent);
    }
    
    /**
     * 检查是否会形成循环引用
     */
    private boolean isCircularReference(String libraryId, String newParentId) {
        String currentParentId = newParentId;
        
        while (StringUtils.hasText(currentParentId)) {
            if (libraryId.equals(currentParentId)) {
                return true;
            }
            
            DiagramLibrary parent = getLibrary(currentParentId);
            if (parent == null) {
                break;
            }
            
            currentParentId = parent.getParentId();
        }
        
        return false;
    }
    
    /**
     * 更新子孙节点的层级和路径
     */
    private void updateDescendantHierarchy(String libraryId) {
        List<DiagramLibrary> children = getChildLibraries(libraryId);
        
        for (DiagramLibrary child : children) {
            setLibraryHierarchy(child);
            diagramLibraryRepository.updateById(child);
            
            // 递归更新子孙节点
            updateDescendantHierarchy(child.getId());
        }
    }
    
    /**
     * 构建流程图库树形结构
     */
    private List<DiagramTreeNode> buildLibraryTree(List<DiagramLibrary> libraries) {
        Map<String, DiagramTreeNode> nodeMap = new HashMap<>();
        List<DiagramTreeNode> rootNodes = new ArrayList<>();
        
        // 创建所有节点
        for (DiagramLibrary library : libraries) {
            DiagramTreeNode node = DiagramTreeNode.builder()
                    .id(library.getId())
                    .name(library.getName())
                    .type("library")
                    .parentId(library.getParentId())
                    .level(library.getLevel())
                    .sortOrder(library.getSortOrder())
                    .description(library.getDescription())
                    .isLeaf(library.getIsLeaf() == 1)
                    .status(library.getStatus())
                    .children(new ArrayList<>())
                    .build();
            
            nodeMap.put(library.getId(), node);
        }
        
        // 构建树形关系
        for (DiagramLibrary library : libraries) {
            DiagramTreeNode node = nodeMap.get(library.getId());
            
            if (!StringUtils.hasText(library.getParentId())) {
                // 根节点
                rootNodes.add(node);
            } else {
                // 子节点
                DiagramTreeNode parent = nodeMap.get(library.getParentId());
                if (parent != null) {
                    parent.getChildren().add(node);
                }
            }
        }
        
        // 排序
        sortTreeNodes(rootNodes);
        
        return rootNodes;
    }
    
    /**
     * 对树形节点进行排序
     */
    private void sortTreeNodes(List<DiagramTreeNode> nodes) {
        nodes.sort((a, b) -> {
            if (a.getSortOrder() != null && b.getSortOrder() != null) {
                return a.getSortOrder().compareTo(b.getSortOrder());
            }
            return a.getName().compareTo(b.getName());
        });
        
        for (DiagramTreeNode node : nodes) {
            if (node.getChildren() != null && !node.getChildren().isEmpty()) {
                sortTreeNodes(node.getChildren());
            }
        }
    }
    
    /**
     * 计算包含子库的流程图总数
     */
    private int calculateTotalDiagramCount(String libraryId) {
        // 获取当前库的流程图数量
        List<Diagram> diagrams = diagramRepository.findByLibraryId(libraryId);
        int totalCount = diagrams.size();
        
        // 递归计算子库的流程图数量
        List<DiagramLibrary> children = getChildLibraries(libraryId);
        for (DiagramLibrary child : children) {
            totalCount += calculateTotalDiagramCount(child.getId());
        }
        
        return totalCount;
    }
}