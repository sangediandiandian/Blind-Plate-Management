package com.blindplate.web.controller;

import com.blindplate.common.response.Result;
import com.blindplate.service.dto.DiagramTreeNode;
import com.blindplate.service.entity.DiagramLibrary;
import com.blindplate.service.service.DiagramLibraryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 流程图库管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/diagram-libraries")
@RequiredArgsConstructor
@Tag(name = "流程图库管理", description = "流程图库的分类、索引、搜索和过滤功能")
public class DiagramLibraryController {
    
    private final DiagramLibraryService diagramLibraryService;
    
    @PostMapping
    @Operation(summary = "创建流程图库", description = "创建新的流程图库")
    public Result<DiagramLibrary> createLibrary(@Valid @RequestBody DiagramLibrary library) {
        log.info("Creating diagram library: {}", library.getName());
        DiagramLibrary created = diagramLibraryService.createLibrary(library);
        return Result.success(created);
    }
    
    @PutMapping("/{libraryId}")
    @Operation(summary = "更新流程图库", description = "更新指定的流程图库信息")
    public Result<DiagramLibrary> updateLibrary(
            @Parameter(description = "流程图库ID") @PathVariable String libraryId,
            @Valid @RequestBody DiagramLibrary library) {
        log.info("Updating diagram library: {}", libraryId);
        DiagramLibrary updated = diagramLibraryService.updateLibrary(libraryId, library);
        return Result.success(updated);
    }
    
    @DeleteMapping("/{libraryId}")
    @Operation(summary = "删除流程图库", description = "删除指定的流程图库")
    public Result<Void> deleteLibrary(
            @Parameter(description = "流程图库ID") @PathVariable String libraryId) {
        log.info("Deleting diagram library: {}", libraryId);
        diagramLibraryService.deleteLibrary(libraryId);
        return Result.success();
    }
    
    @GetMapping("/{libraryId}")
    @Operation(summary = "获取流程图库详情", description = "获取指定流程图库的详细信息")
    public Result<DiagramLibrary> getLibrary(
            @Parameter(description = "流程图库ID") @PathVariable String libraryId) {
        log.info("Getting diagram library: {}", libraryId);
        DiagramLibrary library = diagramLibraryService.getLibrary(libraryId);
        return Result.success(library);
    }
    
    @GetMapping("/tree")
    @Operation(summary = "获取流程图库树形结构", description = "获取指定组织的流程图库树形结构")
    public Result<List<DiagramTreeNode>> getLibraryTree(
            @Parameter(description = "组织ID") @RequestParam(required = false) String organizationId) {
        log.info("Getting library tree for organization: {}", organizationId);
        List<DiagramTreeNode> tree = diagramLibraryService.getLibraryTree(organizationId);
        return Result.success(tree);
    }
    
    @GetMapping("/roots")
    @Operation(summary = "获取根级流程图库", description = "获取指定组织的根级流程图库列表")
    public Result<List<DiagramLibrary>> getRootLibraries(
            @Parameter(description = "组织ID") @RequestParam(required = false) String organizationId) {
        log.info("Getting root libraries for organization: {}", organizationId);
        List<DiagramLibrary> libraries = diagramLibraryService.getRootLibraries(organizationId);
        return Result.success(libraries);
    }
    
    @GetMapping("/{parentId}/children")
    @Operation(summary = "获取子流程图库", description = "获取指定父级流程图库的子库列表")
    public Result<List<DiagramLibrary>> getChildLibraries(
            @Parameter(description = "父级流程图库ID") @PathVariable String parentId) {
        log.info("Getting child libraries for parent: {}", parentId);
        List<DiagramLibrary> children = diagramLibraryService.getChildLibraries(parentId);
        return Result.success(children);
    }
    
    @PutMapping("/{libraryId}/move")
    @Operation(summary = "移动流程图库", description = "将流程图库移动到新的父级下")
    public Result<Void> moveLibrary(
            @Parameter(description = "流程图库ID") @PathVariable String libraryId,
            @Parameter(description = "新父级ID") @RequestParam(required = false) String newParentId) {
        log.info("Moving library {} to parent {}", libraryId, newParentId);
        diagramLibraryService.moveLibrary(libraryId, newParentId);
        return Result.success();
    }
    
    @GetMapping("/search")
    @Operation(summary = "搜索流程图库", description = "根据关键词搜索流程图库")
    public Result<List<DiagramLibrary>> searchLibraries(
            @Parameter(description = "搜索关键词") @RequestParam String keyword,
            @Parameter(description = "组织ID") @RequestParam(required = false) String organizationId,
            @Parameter(description = "图库类型") @RequestParam(required = false) String type) {
        log.info("Searching libraries with keyword: {}, organization: {}, type: {}", keyword, organizationId, type);
        List<DiagramLibrary> libraries = diagramLibraryService.searchLibraries(keyword, organizationId, type);
        return Result.success(libraries);
    }
    
    @GetMapping("/filter")
    @Operation(summary = "按类型过滤流程图库", description = "根据类型过滤流程图库")
    public Result<List<DiagramLibrary>> filterLibrariesByType(
            @Parameter(description = "图库类型") @RequestParam String type,
            @Parameter(description = "组织ID") @RequestParam(required = false) String organizationId) {
        log.info("Filtering libraries by type: {}, organization: {}", type, organizationId);
        List<DiagramLibrary> libraries = diagramLibraryService.filterLibrariesByType(type, organizationId);
        return Result.success(libraries);
    }
    
    @GetMapping("/leaves")
    @Operation(summary = "获取叶子节点流程图库", description = "获取所有叶子节点的流程图库")
    public Result<List<DiagramLibrary>> getLeafLibraries(
            @Parameter(description = "组织ID") @RequestParam(required = false) String organizationId) {
        log.info("Getting leaf libraries for organization: {}", organizationId);
        List<DiagramLibrary> libraries = diagramLibraryService.getLeafLibraries(organizationId);
        return Result.success(libraries);
    }
    
    @GetMapping("/level/{level}")
    @Operation(summary = "按层级获取流程图库", description = "获取指定层级的流程图库")
    public Result<List<DiagramLibrary>> getLibrariesByLevel(
            @Parameter(description = "层级") @PathVariable Integer level,
            @Parameter(description = "组织ID") @RequestParam(required = false) String organizationId) {
        log.info("Getting libraries by level: {}, organization: {}", level, organizationId);
        List<DiagramLibrary> libraries = diagramLibraryService.getLibrariesByLevel(level, organizationId);
        return Result.success(libraries);
    }
    
    @PostMapping("/batch")
    @Operation(summary = "批量创建流程图库", description = "批量创建多个流程图库")
    public Result<List<DiagramLibrary>> batchCreateLibraries(
            @Valid @RequestBody List<DiagramLibrary> libraries) {
        log.info("Batch creating {} libraries", libraries.size());
        List<DiagramLibrary> created = diagramLibraryService.batchCreateLibraries(libraries);
        return Result.success(created);
    }
    
    @PostMapping("/rebuild-index")
    @Operation(summary = "重建流程图库索引", description = "重建指定组织的流程图库索引")
    public Result<Void> rebuildLibraryIndex(
            @Parameter(description = "组织ID") @RequestParam(required = false) String organizationId) {
        log.info("Rebuilding library index for organization: {}", organizationId);
        diagramLibraryService.rebuildLibraryIndex(organizationId);
        return Result.success();
    }
    
    @GetMapping("/{libraryId}/statistics")
    @Operation(summary = "获取流程图库统计信息", description = "获取流程图库的统计信息")
    public Result<DiagramLibraryService.LibraryStatistics> getLibraryStatistics(
            @Parameter(description = "流程图库ID") @PathVariable String libraryId) {
        log.info("Getting statistics for library: {}", libraryId);
        DiagramLibraryService.LibraryStatistics statistics = diagramLibraryService.getLibraryStatistics(libraryId);
        return Result.success(statistics);
    }
}