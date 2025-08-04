package com.blindplate.service.integration;

import com.blindplate.service.dto.DiagramTreeNode;
import com.blindplate.service.entity.DiagramLibrary;
import com.blindplate.service.entity.Organization;
import com.blindplate.service.repository.DiagramLibraryRepository;
import com.blindplate.service.repository.OrganizationRepository;
import com.blindplate.service.service.DiagramLibraryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 流程图库管理集成测试
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class DiagramLibraryManagementIntegrationTest {
    
    @Autowired
    private DiagramLibraryService diagramLibraryService;
    
    @Autowired
    private DiagramLibraryRepository diagramLibraryRepository;
    
    @Autowired
    private OrganizationRepository organizationRepository;
    
    private String testOrganizationId;
    
    @BeforeEach
    void setUp() {
        // 创建测试组织
        Organization testOrg = new Organization();
        testOrg.setName("测试组织");
        testOrg.setCode("TEST-ORG");
        testOrg.setType("生产厂");
        testOrg.setStatus(1);
        testOrg.setCreatedAt(LocalDateTime.now());
        testOrg.setCreatedBy("test-user");
        organizationRepository.insert(testOrg);
        testOrganizationId = testOrg.getId();
    }
    
    @Test
    void testCompleteLibraryManagementWorkflow() {
        // 1. 创建根级图库
        DiagramLibrary rootLibrary = createTestLibrary("根级图库", null, "装置");
        DiagramLibrary createdRoot = diagramLibraryService.createLibrary(rootLibrary);
        
        assertNotNull(createdRoot.getId());
        assertEquals("根级图库", createdRoot.getName());
        assertEquals(1, createdRoot.getLevel());
        assertEquals(1, createdRoot.getIsLeaf());
        assertTrue(createdRoot.getPath().startsWith("/"));
        
        // 2. 创建子级图库
        DiagramLibrary childLibrary1 = createTestLibrary("工艺单元A", createdRoot.getId(), "工艺单元");
        DiagramLibrary createdChild1 = diagramLibraryService.createLibrary(childLibrary1);
        
        assertEquals(2, createdChild1.getLevel());
        assertEquals(createdRoot.getId(), createdChild1.getParentId());
        assertTrue(createdChild1.getPath().contains(createdRoot.getId()));
        
        DiagramLibrary childLibrary2 = createTestLibrary("工艺单元B", createdRoot.getId(), "工艺单元");
        DiagramLibrary createdChild2 = diagramLibraryService.createLibrary(childLibrary2);
        
        // 3. 验证父级叶子节点状态更新
        DiagramLibrary updatedRoot = diagramLibraryService.getLibrary(createdRoot.getId());
        assertEquals(0, updatedRoot.getIsLeaf()); // 不再是叶子节点
        
        // 4. 创建孙级图库
        DiagramLibrary grandChildLibrary = createTestLibrary("设备组", createdChild1.getId(), "设备组");
        DiagramLibrary createdGrandChild = diagramLibraryService.createLibrary(grandChildLibrary);
        
        assertEquals(3, createdGrandChild.getLevel());
        assertEquals(createdChild1.getId(), createdGrandChild.getParentId());
        
        // 5. 测试获取树形结构
        List<DiagramTreeNode> tree = diagramLibraryService.getLibraryTree(testOrganizationId);
        
        assertNotNull(tree);
        assertEquals(1, tree.size()); // 一个根节点
        
        DiagramTreeNode rootNode = tree.get(0);
        assertEquals(createdRoot.getId(), rootNode.getId());
        assertEquals("根级图库", rootNode.getName());
        assertEquals(2, rootNode.getChildren().size()); // 两个子节点
        
        // 验证子节点
        DiagramTreeNode child1Node = rootNode.getChildren().stream()
                .filter(node -> node.getName().equals("工艺单元A"))
                .findFirst().orElse(null);
        assertNotNull(child1Node);
        assertEquals(1, child1Node.getChildren().size()); // 有一个孙节点
        
        DiagramTreeNode grandChildNode = child1Node.getChildren().get(0);
        assertEquals("设备组", grandChildNode.getName());
        assertEquals(0, grandChildNode.getChildren().size()); // 叶子节点
        
        // 6. 测试搜索功能
        List<DiagramLibrary> searchResults = diagramLibraryService.searchLibraries("工艺单元", testOrganizationId, null);
        assertEquals(2, searchResults.size());
        assertTrue(searchResults.stream().allMatch(lib -> lib.getName().contains("工艺单元")));
        
        // 7. 测试按类型过滤
        List<DiagramLibrary> filteredResults = diagramLibraryService.filterLibrariesByType("工艺单元", testOrganizationId);
        assertEquals(2, filteredResults.size());
        assertTrue(filteredResults.stream().allMatch(lib -> "工艺单元".equals(lib.getType())));
        
        // 8. 测试获取叶子节点
        List<DiagramLibrary> leafLibraries = diagramLibraryService.getLeafLibraries(testOrganizationId);
        assertEquals(2, leafLibraries.size()); // 工艺单元B 和 设备组
        assertTrue(leafLibraries.stream().allMatch(lib -> lib.getIsLeaf() == 1));
        
        // 9. 测试按层级获取
        List<DiagramLibrary> level2Libraries = diagramLibraryService.getLibrariesByLevel(2, testOrganizationId);
        assertEquals(2, level2Libraries.size()); // 工艺单元A 和 工艺单元B
        assertTrue(level2Libraries.stream().allMatch(lib -> lib.getLevel() == 2));
        
        // 10. 测试移动图库
        diagramLibraryService.moveLibrary(createdChild2.getId(), createdChild1.getId());
        
        DiagramLibrary movedLibrary = diagramLibraryService.getLibrary(createdChild2.getId());
        assertEquals(createdChild1.getId(), movedLibrary.getParentId());
        assertEquals(3, movedLibrary.getLevel()); // 层级应该更新
        
        // 11. 测试更新图库
        DiagramLibrary updateData = new DiagramLibrary();
        updateData.setName("更新后的工艺单元B");
        updateData.setDescription("更新后的描述");
        updateData.setUpdatedBy("test-user");
        
        DiagramLibrary updatedLibrary = diagramLibraryService.updateLibrary(createdChild2.getId(), updateData);
        assertEquals("更新后的工艺单元B", updatedLibrary.getName());
        assertEquals("更新后的描述", updatedLibrary.getDescription());
        
        // 12. 测试获取统计信息
        DiagramLibraryService.LibraryStatistics stats = diagramLibraryService.getLibraryStatistics(createdChild1.getId());
        assertEquals(2, stats.getChildLibraryCount()); // 设备组 + 移动过来的工艺单元B
        assertEquals(0, stats.getDiagramCount()); // 没有直接的流程图
        assertEquals(0, stats.getTotalDiagramCount()); // 包含子库也没有流程图
        
        // 13. 测试批量创建
        DiagramLibrary batchLib1 = createTestLibrary("批量图库1", createdRoot.getId(), "批量类型");
        DiagramLibrary batchLib2 = createTestLibrary("批量图库2", createdRoot.getId(), "批量类型");
        
        List<DiagramLibrary> batchLibraries = Arrays.asList(batchLib1, batchLib2);
        List<DiagramLibrary> batchCreated = diagramLibraryService.batchCreateLibraries(batchLibraries);
        
        assertEquals(2, batchCreated.size());
        assertTrue(batchCreated.stream().allMatch(lib -> lib.getId() != null));
        
        // 14. 测试重建索引
        assertDoesNotThrow(() -> diagramLibraryService.rebuildLibraryIndex(testOrganizationId));
        
        // 15. 验证最终的树形结构
        List<DiagramTreeNode> finalTree = diagramLibraryService.getLibraryTree(testOrganizationId);
        assertNotNull(finalTree);
        assertEquals(1, finalTree.size());
        
        DiagramTreeNode finalRootNode = finalTree.get(0);
        assertEquals(4, finalRootNode.getChildren().size()); // 工艺单元A + 2个批量图库
        
        // 16. 测试删除叶子节点
        String leafLibraryId = batchCreated.get(0).getId();
        assertDoesNotThrow(() -> diagramLibraryService.deleteLibrary(leafLibraryId));
        
        // 验证删除后的状态
        DiagramLibrary deletedLibrary = diagramLibraryService.getLibrary(leafLibraryId);
        assertNull(deletedLibrary); // 应该被逻辑删除
    }
    
    @Test
    void testLibraryHierarchyConstraints() {
        // 创建根级图库
        DiagramLibrary rootLibrary = createTestLibrary("层级测试根库", null, "装置");
        DiagramLibrary createdRoot = diagramLibraryService.createLibrary(rootLibrary);
        
        // 创建子级图库
        DiagramLibrary childLibrary = createTestLibrary("层级测试子库", createdRoot.getId(), "工艺单元");
        DiagramLibrary createdChild = diagramLibraryService.createLibrary(childLibrary);
        
        // 测试循环引用检查 - 尝试将根库移动到子库下
        assertThrows(Exception.class, () -> {
            diagramLibraryService.moveLibrary(createdRoot.getId(), createdChild.getId());
        });
        
        // 测试名称重复检查 - 在同一父级下创建重名图库
        DiagramLibrary duplicateLibrary = createTestLibrary("层级测试子库", createdRoot.getId(), "工艺单元");
        assertThrows(Exception.class, () -> {
            diagramLibraryService.createLibrary(duplicateLibrary);
        });
        
        // 测试删除有子库的图库
        assertThrows(Exception.class, () -> {
            diagramLibraryService.deleteLibrary(createdRoot.getId());
        });
    }
    
    @Test
    void testLibrarySearchAndFilter() {
        // 创建多种类型的图库用于测试
        DiagramLibrary装置库 = createTestLibrary("装置A", null, "装置");
        DiagramLibrary created装置 = diagramLibraryService.createLibrary(装置库);
        
        DiagramLibrary工艺库1 = createTestLibrary("工艺单元A1", created装置.getId(), "工艺单元");
        diagramLibraryService.createLibrary(工艺库1);
        
        DiagramLibrary工艺库2 = createTestLibrary("工艺单元A2", created装置.getId(), "工艺单元");
        diagramLibraryService.createLibrary(工艺库2);
        
        DiagramLibrary设备库 = createTestLibrary("设备组A", created装置.getId(), "设备组");
        diagramLibraryService.createLibrary(设备库);
        
        // 测试关键词搜索
        List<DiagramLibrary> searchByKeyword = diagramLibraryService.searchLibraries("工艺单元", testOrganizationId, null);
        assertEquals(2, searchByKeyword.size());
        
        // 测试类型过滤
        List<DiagramLibrary> filterByType = diagramLibraryService.filterLibrariesByType("工艺单元", testOrganizationId);
        assertEquals(2, filterByType.size());
        
        // 测试组合搜索
        List<DiagramLibrary> combinedSearch = diagramLibraryService.searchLibraries("A1", testOrganizationId, "工艺单元");
        assertEquals(1, combinedSearch.size());
        assertEquals("工艺单元A1", combinedSearch.get(0).getName());
        
        // 测试获取根级图库
        List<DiagramLibrary> rootLibraries = diagramLibraryService.getRootLibraries(testOrganizationId);
        assertEquals(1, rootLibraries.size());
        assertEquals("装置A", rootLibraries.get(0).getName());
        
        // 测试获取子图库
        List<DiagramLibrary> childLibraries = diagramLibraryService.getChildLibraries(created装置.getId());
        assertEquals(3, childLibraries.size());
    }
    
    private DiagramLibrary createTestLibrary(String name, String parentId, String type) {
        DiagramLibrary library = new DiagramLibrary();
        library.setName(name);
        library.setOrganizationId(testOrganizationId);
        library.setType(type);
        library.setCode(name.replaceAll("[^a-zA-Z0-9]", "").toUpperCase());
        library.setDescription("测试用" + name);
        library.setParentId(parentId);
        library.setSortOrder(1);
        library.setStatus(1);
        library.setCreatedBy("test-user");
        library.setUpdatedBy("test-user");
        return library;
    }
}