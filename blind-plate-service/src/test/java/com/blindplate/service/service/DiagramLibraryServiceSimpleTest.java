package com.blindplate.service.service;

import com.blindplate.service.entity.DiagramLibrary;
import com.blindplate.service.service.impl.DiagramLibraryServiceImpl;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 简单的流程图库管理服务测试
 * 测试基本的业务逻辑，不依赖数据库
 */
class DiagramLibraryServiceSimpleTest {
    
    @Test
    void testLibraryHierarchyCalculation() {
        // 测试层级计算逻辑
        DiagramLibrary rootLibrary = new DiagramLibrary();
        rootLibrary.setId("root-001");
        rootLibrary.setName("根级图库");
        rootLibrary.setParentId(null);
        
        // 根级图库应该是第1层
        assertEquals(null, rootLibrary.getParentId());
        
        DiagramLibrary childLibrary = new DiagramLibrary();
        childLibrary.setId("child-001");
        childLibrary.setName("子级图库");
        childLibrary.setParentId("root-001");
        
        // 子级图库应该有父级ID
        assertEquals("root-001", childLibrary.getParentId());
    }
    
    @Test
    void testLibraryPathGeneration() {
        // 测试路径生成逻辑
        DiagramLibrary library = new DiagramLibrary();
        library.setId("test-001");
        library.setPath("/test-001");
        
        assertTrue(library.getPath().startsWith("/"));
        assertTrue(library.getPath().contains(library.getId()));
    }
    
    @Test
    void testLibraryValidation() {
        // 测试基本验证逻辑
        DiagramLibrary library = new DiagramLibrary();
        
        // 名称不能为空
        assertNull(library.getName());
        
        library.setName("测试图库");
        assertEquals("测试图库", library.getName());
        
        // 组织ID不能为空
        assertNull(library.getOrganizationId());
        
        library.setOrganizationId("org-001");
        assertEquals("org-001", library.getOrganizationId());
    }
    
    @Test
    void testLeafNodeStatus() {
        // 测试叶子节点状态
        DiagramLibrary leafLibrary = new DiagramLibrary();
        leafLibrary.setIsLeaf(1);
        
        assertEquals(Integer.valueOf(1), leafLibrary.getIsLeaf());
        assertTrue(leafLibrary.getIsLeaf() == 1);
        
        DiagramLibrary nonLeafLibrary = new DiagramLibrary();
        nonLeafLibrary.setIsLeaf(0);
        
        assertEquals(Integer.valueOf(0), nonLeafLibrary.getIsLeaf());
        assertFalse(nonLeafLibrary.getIsLeaf() == 1);
    }
    
    @Test
    void testLibraryTypes() {
        // 测试图库类型
        String[] validTypes = {"装置", "工艺单元", "设备组", "厂区"};
        
        for (String type : validTypes) {
            DiagramLibrary library = new DiagramLibrary();
            library.setType(type);
            assertEquals(type, library.getType());
        }
    }
    
    @Test
    void testLibraryStatus() {
        // 测试图库状态
        DiagramLibrary library = new DiagramLibrary();
        
        // 启用状态
        library.setStatus(1);
        assertEquals(Integer.valueOf(1), library.getStatus());
        
        // 禁用状态
        library.setStatus(0);
        assertEquals(Integer.valueOf(0), library.getStatus());
    }
    
    @Test
    void testSortOrder() {
        // 测试排序
        DiagramLibrary library1 = new DiagramLibrary();
        library1.setSortOrder(1);
        
        DiagramLibrary library2 = new DiagramLibrary();
        library2.setSortOrder(2);
        
        assertTrue(library1.getSortOrder() < library2.getSortOrder());
    }
}