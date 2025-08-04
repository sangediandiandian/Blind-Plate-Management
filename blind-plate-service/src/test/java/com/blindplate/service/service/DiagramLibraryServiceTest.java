package com.blindplate.service.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.blindplate.common.exception.BusinessException;
import com.blindplate.service.dto.DiagramTreeNode;
import com.blindplate.service.entity.Diagram;
import com.blindplate.service.entity.DiagramLibrary;
import com.blindplate.service.repository.DiagramLibraryRepository;
import com.blindplate.service.repository.DiagramRepository;
import com.blindplate.service.service.impl.DiagramLibraryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 流程图库管理服务测试
 */
@ExtendWith(MockitoExtension.class)
class DiagramLibraryServiceTest {
    
    @Mock
    private DiagramLibraryRepository diagramLibraryRepository;
    
    @Mock
    private DiagramRepository diagramRepository;
    
    @InjectMocks
    private DiagramLibraryServiceImpl diagramLibraryService;
    
    private DiagramLibrary testLibrary;
    private DiagramLibrary parentLibrary;
    private DiagramLibrary childLibrary;
    
    @BeforeEach
    void setUp() {
        // 创建测试数据
        testLibrary = new DiagramLibrary();
        testLibrary.setId("lib-001");
        testLibrary.setName("测试图库");
        testLibrary.setOrganizationId("org-001");
        testLibrary.setType("工艺单元");
        testLibrary.setCode("TEST-LIB");
        testLibrary.setDescription("测试用流程图库");
        testLibrary.setParentId(null);
        testLibrary.setLevel(1);
        testLibrary.setPath("/lib-001");
        testLibrary.setIsLeaf(1);
        testLibrary.setSortOrder(1);
        testLibrary.setStatus(1);
        testLibrary.setCreatedAt(LocalDateTime.now());
        testLibrary.setCreatedBy("test-user");
        
        parentLibrary = new DiagramLibrary();
        parentLibrary.setId("parent-001");
        parentLibrary.setName("父级图库");
        parentLibrary.setOrganizationId("org-001");
        parentLibrary.setType("装置");
        parentLibrary.setLevel(1);
        parentLibrary.setPath("/parent-001");
        parentLibrary.setIsLeaf(0);
        
        childLibrary = new DiagramLibrary();
        childLibrary.setId("child-001");
        childLibrary.setName("子级图库");
        childLibrary.setOrganizationId("org-001");
        childLibrary.setType("工艺单元");
        childLibrary.setParentId("parent-001");
        childLibrary.setLevel(2);
        childLibrary.setPath("/parent-001/child-001");
        childLibrary.setIsLeaf(1);
    }
    
    @Test
    void testCreateLibrary_Success() {
        // 准备数据
        DiagramLibrary newLibrary = new DiagramLibrary();
        newLibrary.setName("新图库");
        newLibrary.setOrganizationId("org-001");
        newLibrary.setType("工艺单元");
        
        // Mock 行为
        when(diagramLibraryRepository.selectCount(any(QueryWrapper.class))).thenReturn(0L);
        when(diagramLibraryRepository.insert(any(DiagramLibrary.class))).thenReturn(1);
        
        // 执行测试
        DiagramLibrary result = diagramLibraryService.createLibrary(newLibrary);
        
        // 验证结果
        assertNotNull(result);
        assertEquals("新图库", result.getName());
        assertEquals(1, result.getLevel());
        assertEquals(1, result.getIsLeaf());
        
        // 验证方法调用
        verify(diagramLibraryRepository).insert(any(DiagramLibrary.class));
    }
    
    @Test
    void testCreateLibrary_WithParent_Success() {
        // 准备数据
        DiagramLibrary newLibrary = new DiagramLibrary();
        newLibrary.setName("子图库");
        newLibrary.setOrganizationId("org-001");
        newLibrary.setType("工艺单元");
        newLibrary.setParentId("parent-001");
        
        // Mock 行为
        when(diagramLibraryRepository.selectCount(any(QueryWrapper.class))).thenReturn(0L);
        when(diagramLibraryRepository.selectById("parent-001")).thenReturn(parentLibrary);
        when(diagramLibraryRepository.insert(any(DiagramLibrary.class))).thenReturn(1);
        when(diagramLibraryRepository.updateById(any(DiagramLibrary.class))).thenReturn(1);
        
        // 执行测试
        DiagramLibrary result = diagramLibraryService.createLibrary(newLibrary);
        
        // 验证结果
        assertNotNull(result);
        assertEquals("子图库", result.getName());
        assertEquals(2, result.getLevel());
        assertEquals("/parent-001/" + result.getId(), result.getPath());
        
        // 验证父级叶子节点状态更新
        verify(diagramLibraryRepository).updateById(parentLibrary);
    }
    
    @Test
    void testCreateLibrary_DuplicateName_ThrowsException() {
        // 准备数据
        DiagramLibrary newLibrary = new DiagramLibrary();
        newLibrary.setName("重复名称");
        newLibrary.setOrganizationId("org-001");
        
        // Mock 行为 - 模拟名称重复
        when(diagramLibraryRepository.selectCount(any(QueryWrapper.class))).thenReturn(1L);
        
        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, 
                () -> diagramLibraryService.createLibrary(newLibrary));
        
        assertEquals("LIBRARY_NAME_DUPLICATE", exception.getErrorCode());
    }
    
    @Test
    void testCreateLibrary_MissingName_ThrowsException() {
        // 准备数据
        DiagramLibrary newLibrary = new DiagramLibrary();
        newLibrary.setOrganizationId("org-001");
        
        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, 
                () -> diagramLibraryService.createLibrary(newLibrary));
        
        assertEquals("LIBRARY_NAME_REQUIRED", exception.getErrorCode());
    }
    
    @Test
    void testUpdateLibrary_Success() {
        // 准备数据
        DiagramLibrary updateData = new DiagramLibrary();
        updateData.setName("更新后的名称");
        updateData.setDescription("更新后的描述");
        updateData.setType("更新后的类型");
        updateData.setUpdatedBy("update-user");
        
        // Mock 行为
        when(diagramLibraryRepository.selectById("lib-001")).thenReturn(testLibrary);
        when(diagramLibraryRepository.updateById(any(DiagramLibrary.class))).thenReturn(1);
        
        // 执行测试
        DiagramLibrary result = diagramLibraryService.updateLibrary("lib-001", updateData);
        
        // 验证结果
        assertNotNull(result);
        assertEquals("更新后的名称", result.getName());
        assertEquals("更新后的描述", result.getDescription());
        assertEquals("更新后的类型", result.getType());
        assertEquals("update-user", result.getUpdatedBy());
        
        // 验证方法调用
        verify(diagramLibraryRepository).updateById(testLibrary);
    }
    
    @Test
    void testUpdateLibrary_NotFound_ThrowsException() {
        // Mock 行为
        when(diagramLibraryRepository.selectById("non-existent")).thenReturn(null);
        
        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, 
                () -> diagramLibraryService.updateLibrary("non-existent", new DiagramLibrary()));
        
        assertEquals("LIBRARY_NOT_FOUND", exception.getErrorCode());
    }
    
    @Test
    void testDeleteLibrary_Success() {
        // Mock 行为
        when(diagramLibraryRepository.selectById("lib-001")).thenReturn(testLibrary);
        when(diagramLibraryRepository.findByParentId("lib-001")).thenReturn(new ArrayList<>());
        when(diagramRepository.findByLibraryId("lib-001")).thenReturn(new ArrayList<>());
        when(diagramLibraryRepository.deleteById("lib-001")).thenReturn(1);
        
        // 执行测试
        assertDoesNotThrow(() -> diagramLibraryService.deleteLibrary("lib-001"));
        
        // 验证方法调用
        verify(diagramLibraryRepository).deleteById("lib-001");
    }
    
    @Test
    void testDeleteLibrary_HasChildren_ThrowsException() {
        // Mock 行为
        when(diagramLibraryRepository.selectById("lib-001")).thenReturn(testLibrary);
        when(diagramLibraryRepository.findByParentId("lib-001")).thenReturn(Arrays.asList(childLibrary));
        
        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, 
                () -> diagramLibraryService.deleteLibrary("lib-001"));
        
        assertEquals("LIBRARY_HAS_CHILDREN", exception.getErrorCode());
    }
    
    @Test
    void testDeleteLibrary_HasDiagrams_ThrowsException() {
        // 准备数据
        Diagram testDiagram = new Diagram();
        testDiagram.setId("diagram-001");
        testDiagram.setLibraryId("lib-001");
        
        // Mock 行为
        when(diagramLibraryRepository.selectById("lib-001")).thenReturn(testLibrary);
        when(diagramLibraryRepository.findByParentId("lib-001")).thenReturn(new ArrayList<>());
        when(diagramRepository.findByLibraryId("lib-001")).thenReturn(Arrays.asList(testDiagram));
        
        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, 
                () -> diagramLibraryService.deleteLibrary("lib-001"));
        
        assertEquals("LIBRARY_HAS_DIAGRAMS", exception.getErrorCode());
    }
    
    @Test
    void testGetLibraryTree_Success() {
        // 准备数据
        List<DiagramLibrary> libraries = Arrays.asList(parentLibrary, childLibrary);
        
        // Mock 行为
        when(diagramLibraryRepository.findByOrganizationId("org-001")).thenReturn(libraries);
        
        // 执行测试
        List<DiagramTreeNode> result = diagramLibraryService.getLibraryTree("org-001");
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size()); // 只有一个根节点
        
        DiagramTreeNode rootNode = result.get(0);
        assertEquals("parent-001", rootNode.getId());
        assertEquals("父级图库", rootNode.getName());
        assertEquals("library", rootNode.getType());
        assertEquals(1, rootNode.getChildren().size());
        
        DiagramTreeNode childNode = rootNode.getChildren().get(0);
        assertEquals("child-001", childNode.getId());
        assertEquals("子级图库", childNode.getName());
        assertEquals("parent-001", childNode.getParentId());
    }
    
    @Test
    void testGetRootLibraries_Success() {
        // 准备数据
        List<DiagramLibrary> rootLibraries = Arrays.asList(parentLibrary);
        
        // Mock 行为
        when(diagramLibraryRepository.findRootLibrariesByOrganizationId("org-001")).thenReturn(rootLibraries);
        
        // 执行测试
        List<DiagramLibrary> result = diagramLibraryService.getRootLibraries("org-001");
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("parent-001", result.get(0).getId());
    }
    
    @Test
    void testGetChildLibraries_Success() {
        // 准备数据
        List<DiagramLibrary> children = Arrays.asList(childLibrary);
        
        // Mock 行为
        when(diagramLibraryRepository.findByParentId("parent-001")).thenReturn(children);
        
        // 执行测试
        List<DiagramLibrary> result = diagramLibraryService.getChildLibraries("parent-001");
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("child-001", result.get(0).getId());
    }
    
    @Test
    void testMoveLibrary_Success() {
        // 准备数据
        DiagramLibrary libraryToMove = new DiagramLibrary();
        libraryToMove.setId("move-001");
        libraryToMove.setName("待移动图库");
        libraryToMove.setParentId(null);
        libraryToMove.setLevel(1);
        libraryToMove.setPath("/move-001");
        
        // Mock 行为
        when(diagramLibraryRepository.selectById("move-001")).thenReturn(libraryToMove);
        when(diagramLibraryRepository.selectById("parent-001")).thenReturn(parentLibrary);
        when(diagramLibraryRepository.updateById(any(DiagramLibrary.class))).thenReturn(1);
        when(diagramLibraryRepository.findByParentId("move-001")).thenReturn(new ArrayList<>());
        
        // 执行测试
        assertDoesNotThrow(() -> diagramLibraryService.moveLibrary("move-001", "parent-001"));
        
        // 验证方法调用
        verify(diagramLibraryRepository, atLeastOnce()).updateById(any(DiagramLibrary.class));
    }
    
    @Test
    void testMoveLibrary_CircularReference_ThrowsException() {
        // Mock 行为 - 模拟循环引用
        when(diagramLibraryRepository.selectById("parent-001")).thenReturn(parentLibrary);
        when(diagramLibraryRepository.selectById("child-001")).thenReturn(childLibrary);
        
        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, 
                () -> diagramLibraryService.moveLibrary("parent-001", "child-001"));
        
        assertEquals("CIRCULAR_REFERENCE", exception.getErrorCode());
    }
    
    @Test
    void testSearchLibraries_Success() {
        // 准备数据
        List<DiagramLibrary> searchResults = Arrays.asList(testLibrary);
        
        // Mock 行为
        when(diagramLibraryRepository.selectList(any(QueryWrapper.class))).thenReturn(searchResults);
        
        // 执行测试
        List<DiagramLibrary> result = diagramLibraryService.searchLibraries("测试", "org-001", "工艺单元");
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("测试图库", result.get(0).getName());
    }
    
    @Test
    void testFilterLibrariesByType_Success() {
        // 准备数据
        List<DiagramLibrary> filterResults = Arrays.asList(testLibrary);
        
        // Mock 行为
        when(diagramLibraryRepository.selectList(any(QueryWrapper.class))).thenReturn(filterResults);
        
        // 执行测试
        List<DiagramLibrary> result = diagramLibraryService.filterLibrariesByType("工艺单元", "org-001");
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("工艺单元", result.get(0).getType());
    }
    
    @Test
    void testGetLeafLibraries_Success() {
        // 准备数据
        List<DiagramLibrary> leafLibraries = Arrays.asList(testLibrary, childLibrary);
        
        // Mock 行为
        when(diagramLibraryRepository.selectList(any(QueryWrapper.class))).thenReturn(leafLibraries);
        
        // 执行测试
        List<DiagramLibrary> result = diagramLibraryService.getLeafLibraries("org-001");
        
        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(lib -> lib.getIsLeaf() == 1));
    }
    
    @Test
    void testGetLibrariesByLevel_Success() {
        // 准备数据
        List<DiagramLibrary> levelLibraries = Arrays.asList(parentLibrary);
        
        // Mock 行为
        when(diagramLibraryRepository.selectList(any(QueryWrapper.class))).thenReturn(levelLibraries);
        
        // 执行测试
        List<DiagramLibrary> result = diagramLibraryService.getLibrariesByLevel(1, "org-001");
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(Integer.valueOf(1), result.get(0).getLevel());
    }
    
    @Test
    void testBatchCreateLibraries_Success() {
        // 准备数据
        DiagramLibrary lib1 = new DiagramLibrary();
        lib1.setName("批量图库1");
        lib1.setOrganizationId("org-001");
        
        DiagramLibrary lib2 = new DiagramLibrary();
        lib2.setName("批量图库2");
        lib2.setOrganizationId("org-001");
        
        List<DiagramLibrary> libraries = Arrays.asList(lib1, lib2);
        
        // Mock 行为
        when(diagramLibraryRepository.selectCount(any(QueryWrapper.class))).thenReturn(0L);
        when(diagramLibraryRepository.insert(any(DiagramLibrary.class))).thenReturn(1);
        
        // 执行测试
        List<DiagramLibrary> result = diagramLibraryService.batchCreateLibraries(libraries);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        
        // 验证方法调用次数
        verify(diagramLibraryRepository, times(2)).insert(any(DiagramLibrary.class));
    }
    
    @Test
    void testGetLibraryStatistics_Success() {
        // 准备数据
        List<Diagram> diagrams = Arrays.asList(new Diagram(), new Diagram());
        
        // Mock 行为
        when(diagramLibraryRepository.selectById("lib-001")).thenReturn(testLibrary);
        when(diagramLibraryRepository.countByParentId("lib-001")).thenReturn(2);
        when(diagramRepository.findByLibraryId("lib-001")).thenReturn(diagrams);
        when(diagramLibraryRepository.findByParentId("lib-001")).thenReturn(new ArrayList<>());
        
        // 执行测试
        DiagramLibraryService.LibraryStatistics result = diagramLibraryService.getLibraryStatistics("lib-001");
        
        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.getChildLibraryCount());
        assertEquals(2, result.getDiagramCount());
        assertEquals(2, result.getTotalDiagramCount());
    }
    
    @Test
    void testGetLibraryStatistics_NotFound_ThrowsException() {
        // Mock 行为
        when(diagramLibraryRepository.selectById("non-existent")).thenReturn(null);
        
        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, 
                () -> diagramLibraryService.getLibraryStatistics("non-existent"));
        
        assertEquals("LIBRARY_NOT_FOUND", exception.getErrorCode());
    }
    
    @Test
    void testRebuildLibraryIndex_Success() {
        // 准备数据
        List<DiagramLibrary> libraries = Arrays.asList(parentLibrary, childLibrary);
        
        // Mock 行为
        when(diagramLibraryRepository.findByOrganizationId("org-001")).thenReturn(libraries);
        when(diagramLibraryRepository.updateById(any(DiagramLibrary.class))).thenReturn(1);
        
        // 执行测试
        assertDoesNotThrow(() -> diagramLibraryService.rebuildLibraryIndex("org-001"));
        
        // 验证方法调用
        verify(diagramLibraryRepository, times(2)).updateById(any(DiagramLibrary.class));
    }
}