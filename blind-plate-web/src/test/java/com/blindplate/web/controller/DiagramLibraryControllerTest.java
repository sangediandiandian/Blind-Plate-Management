package com.blindplate.web.controller;

import com.blindplate.service.dto.DiagramTreeNode;
import com.blindplate.service.entity.DiagramLibrary;
import com.blindplate.service.service.DiagramLibraryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 流程图库管理控制器测试
 */
@WebMvcTest(DiagramLibraryController.class)
class DiagramLibraryControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private DiagramLibraryService diagramLibraryService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private DiagramLibrary testLibrary;
    private DiagramTreeNode testTreeNode;
    
    @BeforeEach
    void setUp() {
        testLibrary = new DiagramLibrary();
        testLibrary.setId("lib-001");
        testLibrary.setName("测试图库");
        testLibrary.setOrganizationId("org-001");
        testLibrary.setType("工艺单元");
        testLibrary.setCode("TEST-LIB");
        testLibrary.setDescription("测试用流程图库");
        testLibrary.setLevel(1);
        testLibrary.setPath("/lib-001");
        testLibrary.setIsLeaf(1);
        testLibrary.setSortOrder(1);
        testLibrary.setStatus(1);
        testLibrary.setCreatedAt(LocalDateTime.now());
        testLibrary.setCreatedBy("test-user");
        
        testTreeNode = DiagramTreeNode.builder()
                .id("lib-001")
                .name("测试图库")
                .type("library")
                .level(1)
                .isLeaf(true)
                .status(1)
                .build();
    }
    
    @Test
    void testCreateLibrary_Success() throws Exception {
        // 准备数据
        DiagramLibrary newLibrary = new DiagramLibrary();
        newLibrary.setName("新图库");
        newLibrary.setOrganizationId("org-001");
        newLibrary.setType("工艺单元");
        
        // Mock 服务行为
        when(diagramLibraryService.createLibrary(any(DiagramLibrary.class))).thenReturn(testLibrary);
        
        // 执行请求
        mockMvc.perform(post("/api/diagram-libraries")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newLibrary)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value("lib-001"))
                .andExpect(jsonPath("$.data.name").value("测试图库"));
        
        // 验证服务调用
        verify(diagramLibraryService).createLibrary(any(DiagramLibrary.class));
    }
    
    @Test
    void testUpdateLibrary_Success() throws Exception {
        // 准备数据
        DiagramLibrary updateData = new DiagramLibrary();
        updateData.setName("更新后的图库");
        updateData.setDescription("更新后的描述");
        
        DiagramLibrary updatedLibrary = new DiagramLibrary();
        updatedLibrary.setId("lib-001");
        updatedLibrary.setName("更新后的图库");
        updatedLibrary.setDescription("更新后的描述");
        
        // Mock 服务行为
        when(diagramLibraryService.updateLibrary(eq("lib-001"), any(DiagramLibrary.class)))
                .thenReturn(updatedLibrary);
        
        // 执行请求
        mockMvc.perform(put("/api/diagram-libraries/lib-001")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateData)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("更新后的图库"))
                .andExpect(jsonPath("$.data.description").value("更新后的描述"));
        
        // 验证服务调用
        verify(diagramLibraryService).updateLibrary(eq("lib-001"), any(DiagramLibrary.class));
    }
    
    @Test
    void testDeleteLibrary_Success() throws Exception {
        // Mock 服务行为
        doNothing().when(diagramLibraryService).deleteLibrary("lib-001");
        
        // 执行请求
        mockMvc.perform(delete("/api/diagram-libraries/lib-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        
        // 验证服务调用
        verify(diagramLibraryService).deleteLibrary("lib-001");
    }
    
    @Test
    void testGetLibrary_Success() throws Exception {
        // Mock 服务行为
        when(diagramLibraryService.getLibrary("lib-001")).thenReturn(testLibrary);
        
        // 执行请求
        mockMvc.perform(get("/api/diagram-libraries/lib-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value("lib-001"))
                .andExpect(jsonPath("$.data.name").value("测试图库"));
        
        // 验证服务调用
        verify(diagramLibraryService).getLibrary("lib-001");
    }
    
    @Test
    void testGetLibraryTree_Success() throws Exception {
        // 准备数据
        List<DiagramTreeNode> treeNodes = Arrays.asList(testTreeNode);
        
        // Mock 服务行为
        when(diagramLibraryService.getLibraryTree("org-001")).thenReturn(treeNodes);
        
        // 执行请求
        mockMvc.perform(get("/api/diagram-libraries/tree")
                .param("organizationId", "org-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].id").value("lib-001"))
                .andExpect(jsonPath("$.data[0].name").value("测试图库"));
        
        // 验证服务调用
        verify(diagramLibraryService).getLibraryTree("org-001");
    }
    
    @Test
    void testGetLibraryTree_WithoutOrganizationId() throws Exception {
        // 准备数据
        List<DiagramTreeNode> treeNodes = Arrays.asList(testTreeNode);
        
        // Mock 服务行为
        when(diagramLibraryService.getLibraryTree(null)).thenReturn(treeNodes);
        
        // 执行请求
        mockMvc.perform(get("/api/diagram-libraries/tree"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
        
        // 验证服务调用
        verify(diagramLibraryService).getLibraryTree(null);
    }
    
    @Test
    void testGetRootLibraries_Success() throws Exception {
        // 准备数据
        List<DiagramLibrary> rootLibraries = Arrays.asList(testLibrary);
        
        // Mock 服务行为
        when(diagramLibraryService.getRootLibraries("org-001")).thenReturn(rootLibraries);
        
        // 执行请求
        mockMvc.perform(get("/api/diagram-libraries/roots")
                .param("organizationId", "org-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].id").value("lib-001"));
        
        // 验证服务调用
        verify(diagramLibraryService).getRootLibraries("org-001");
    }
    
    @Test
    void testGetChildLibraries_Success() throws Exception {
        // 准备数据
        List<DiagramLibrary> childLibraries = Arrays.asList(testLibrary);
        
        // Mock 服务行为
        when(diagramLibraryService.getChildLibraries("parent-001")).thenReturn(childLibraries);
        
        // 执行请求
        mockMvc.perform(get("/api/diagram-libraries/parent-001/children"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].id").value("lib-001"));
        
        // 验证服务调用
        verify(diagramLibraryService).getChildLibraries("parent-001");
    }
    
    @Test
    void testMoveLibrary_Success() throws Exception {
        // Mock 服务行为
        doNothing().when(diagramLibraryService).moveLibrary("lib-001", "new-parent-001");
        
        // 执行请求
        mockMvc.perform(put("/api/diagram-libraries/lib-001/move")
                .param("newParentId", "new-parent-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        
        // 验证服务调用
        verify(diagramLibraryService).moveLibrary("lib-001", "new-parent-001");
    }
    
    @Test
    void testMoveLibrary_ToRoot() throws Exception {
        // Mock 服务行为
        doNothing().when(diagramLibraryService).moveLibrary("lib-001", null);
        
        // 执行请求
        mockMvc.perform(put("/api/diagram-libraries/lib-001/move"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        
        // 验证服务调用
        verify(diagramLibraryService).moveLibrary("lib-001", null);
    }
    
    @Test
    void testSearchLibraries_Success() throws Exception {
        // 准备数据
        List<DiagramLibrary> searchResults = Arrays.asList(testLibrary);
        
        // Mock 服务行为
        when(diagramLibraryService.searchLibraries("测试", "org-001", "工艺单元"))
                .thenReturn(searchResults);
        
        // 执行请求
        mockMvc.perform(get("/api/diagram-libraries/search")
                .param("keyword", "测试")
                .param("organizationId", "org-001")
                .param("type", "工艺单元"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].name").value("测试图库"));
        
        // 验证服务调用
        verify(diagramLibraryService).searchLibraries("测试", "org-001", "工艺单元");
    }
    
    @Test
    void testFilterLibrariesByType_Success() throws Exception {
        // 准备数据
        List<DiagramLibrary> filterResults = Arrays.asList(testLibrary);
        
        // Mock 服务行为
        when(diagramLibraryService.filterLibrariesByType("工艺单元", "org-001"))
                .thenReturn(filterResults);
        
        // 执行请求
        mockMvc.perform(get("/api/diagram-libraries/filter")
                .param("type", "工艺单元")
                .param("organizationId", "org-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].type").value("工艺单元"));
        
        // 验证服务调用
        verify(diagramLibraryService).filterLibrariesByType("工艺单元", "org-001");
    }
    
    @Test
    void testGetLeafLibraries_Success() throws Exception {
        // 准备数据
        List<DiagramLibrary> leafLibraries = Arrays.asList(testLibrary);
        
        // Mock 服务行为
        when(diagramLibraryService.getLeafLibraries("org-001")).thenReturn(leafLibraries);
        
        // 执行请求
        mockMvc.perform(get("/api/diagram-libraries/leaves")
                .param("organizationId", "org-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].isLeaf").value(1));
        
        // 验证服务调用
        verify(diagramLibraryService).getLeafLibraries("org-001");
    }
    
    @Test
    void testGetLibrariesByLevel_Success() throws Exception {
        // 准备数据
        List<DiagramLibrary> levelLibraries = Arrays.asList(testLibrary);
        
        // Mock 服务行为
        when(diagramLibraryService.getLibrariesByLevel(1, "org-001")).thenReturn(levelLibraries);
        
        // 执行请求
        mockMvc.perform(get("/api/diagram-libraries/level/1")
                .param("organizationId", "org-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].level").value(1));
        
        // 验证服务调用
        verify(diagramLibraryService).getLibrariesByLevel(1, "org-001");
    }
    
    @Test
    void testBatchCreateLibraries_Success() throws Exception {
        // 准备数据
        DiagramLibrary lib1 = new DiagramLibrary();
        lib1.setName("批量图库1");
        lib1.setOrganizationId("org-001");
        
        DiagramLibrary lib2 = new DiagramLibrary();
        lib2.setName("批量图库2");
        lib2.setOrganizationId("org-001");
        
        List<DiagramLibrary> inputLibraries = Arrays.asList(lib1, lib2);
        List<DiagramLibrary> createdLibraries = Arrays.asList(testLibrary);
        
        // Mock 服务行为
        when(diagramLibraryService.batchCreateLibraries(anyList())).thenReturn(createdLibraries);
        
        // 执行请求
        mockMvc.perform(post("/api/diagram-libraries/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inputLibraries)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
        
        // 验证服务调用
        verify(diagramLibraryService).batchCreateLibraries(anyList());
    }
    
    @Test
    void testRebuildLibraryIndex_Success() throws Exception {
        // Mock 服务行为
        doNothing().when(diagramLibraryService).rebuildLibraryIndex("org-001");
        
        // 执行请求
        mockMvc.perform(post("/api/diagram-libraries/rebuild-index")
                .param("organizationId", "org-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        
        // 验证服务调用
        verify(diagramLibraryService).rebuildLibraryIndex("org-001");
    }
    
    @Test
    void testGetLibraryStatistics_Success() throws Exception {
        // 准备数据
        DiagramLibraryService.LibraryStatistics statistics = 
                new DiagramLibraryService.LibraryStatistics(2, 5, 10);
        
        // Mock 服务行为
        when(diagramLibraryService.getLibraryStatistics("lib-001")).thenReturn(statistics);
        
        // 执行请求
        mockMvc.perform(get("/api/diagram-libraries/lib-001/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.childLibraryCount").value(2))
                .andExpect(jsonPath("$.data.diagramCount").value(5))
                .andExpect(jsonPath("$.data.totalDiagramCount").value(10));
        
        // 验证服务调用
        verify(diagramLibraryService).getLibraryStatistics("lib-001");
    }
}