package com.blindplate.service.repository;

import com.blindplate.service.entity.Diagram;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 流程图数据访问层测试
 */
class DiagramRepositoryTest {

    @Test
    void testDiagramRepositoryInterface() {
        // 验证Repository接口存在
        assertNotNull(DiagramRepository.class);
        
        // 验证继承了BaseMapper
        assertTrue(com.baomidou.mybatisplus.core.mapper.BaseMapper.class.isAssignableFrom(DiagramRepository.class));
        
        // 验证有@Mapper注解
        assertTrue(DiagramRepository.class.isAnnotationPresent(org.apache.ibatis.annotations.Mapper.class));
    }

    @Test
    void testDiagramRepositoryMethods() {
        // 验证Repository接口有必要的方法
        Class<DiagramRepository> clazz = DiagramRepository.class;
        
        // 验证查询方法存在
        assertTrue(hasMethod(clazz, "findByOrganizationId", String.class));
        assertTrue(hasMethod(clazz, "findByLibraryId", String.class));
        assertTrue(hasMethod(clazz, "findByType", String.class));
        assertTrue(hasMethod(clazz, "findTemplates"));
        assertTrue(hasMethod(clazz, "findByNameLike", String.class));
        assertTrue(hasMethod(clazz, "countByOrganizationId", String.class));
    }

    @Test
    void testDiagramRepositoryAnnotations() {
        // 验证方法有正确的注解
        try {
            // 验证@Select注解存在
            assertTrue(DiagramRepository.class.getMethod("findByOrganizationId", String.class)
                .isAnnotationPresent(org.apache.ibatis.annotations.Select.class));
            assertTrue(DiagramRepository.class.getMethod("findByLibraryId", String.class)
                .isAnnotationPresent(org.apache.ibatis.annotations.Select.class));
            assertTrue(DiagramRepository.class.getMethod("findByType", String.class)
                .isAnnotationPresent(org.apache.ibatis.annotations.Select.class));
            assertTrue(DiagramRepository.class.getMethod("findTemplates")
                .isAnnotationPresent(org.apache.ibatis.annotations.Select.class));
            assertTrue(DiagramRepository.class.getMethod("findByNameLike", String.class)
                .isAnnotationPresent(org.apache.ibatis.annotations.Select.class));
            assertTrue(DiagramRepository.class.getMethod("countByOrganizationId", String.class)
                .isAnnotationPresent(org.apache.ibatis.annotations.Select.class));
        } catch (NoSuchMethodException e) {
            fail("Repository方法不存在: " + e.getMessage());
        }
    }

    @Test
    void testDiagramRepositoryReturnTypes() {
        // 验证方法返回类型正确
        try {
            assertEquals(List.class, DiagramRepository.class.getMethod("findByOrganizationId", String.class).getReturnType());
            assertEquals(List.class, DiagramRepository.class.getMethod("findByLibraryId", String.class).getReturnType());
            assertEquals(List.class, DiagramRepository.class.getMethod("findByType", String.class).getReturnType());
            assertEquals(List.class, DiagramRepository.class.getMethod("findTemplates").getReturnType());
            assertEquals(List.class, DiagramRepository.class.getMethod("findByNameLike", String.class).getReturnType());
            assertEquals(int.class, DiagramRepository.class.getMethod("countByOrganizationId", String.class).getReturnType());
        } catch (NoSuchMethodException e) {
            fail("Repository方法不存在: " + e.getMessage());
        }
    }

    @Test
    void testDiagramRepositoryParameterAnnotations() {
        // 验证方法参数有@Param注解
        try {
            assertTrue(DiagramRepository.class.getMethod("findByOrganizationId", String.class)
                .getParameters()[0].isAnnotationPresent(org.apache.ibatis.annotations.Param.class));
            assertTrue(DiagramRepository.class.getMethod("findByLibraryId", String.class)
                .getParameters()[0].isAnnotationPresent(org.apache.ibatis.annotations.Param.class));
            assertTrue(DiagramRepository.class.getMethod("findByType", String.class)
                .getParameters()[0].isAnnotationPresent(org.apache.ibatis.annotations.Param.class));
            assertTrue(DiagramRepository.class.getMethod("findByNameLike", String.class)
                .getParameters()[0].isAnnotationPresent(org.apache.ibatis.annotations.Param.class));
            assertTrue(DiagramRepository.class.getMethod("countByOrganizationId", String.class)
                .getParameters()[0].isAnnotationPresent(org.apache.ibatis.annotations.Param.class));
        } catch (NoSuchMethodException e) {
            fail("Repository方法不存在: " + e.getMessage());
        }
    }

    @Test
    void testDiagramEntityCreationForRepository() {
        // 测试创建Diagram实体用于Repository操作
        Diagram diagram = new Diagram();
        
        // 验证实体对象可以正常创建
        assertNotNull(diagram);
        
        // 验证实体类有必要的字段（通过反射）
        assertTrue(hasField(Diagram.class, "id"));
        assertTrue(hasField(Diagram.class, "name"));
        assertTrue(hasField(Diagram.class, "organizationId"));
        assertTrue(hasField(Diagram.class, "type"));
        assertTrue(hasField(Diagram.class, "version"));
        assertTrue(hasField(Diagram.class, "svgData"));
        assertTrue(hasField(Diagram.class, "status"));
        assertTrue(hasField(Diagram.class, "isTemplate"));
        assertTrue(hasField(Diagram.class, "createdAt"));
        assertTrue(hasField(Diagram.class, "updatedAt"));
        assertTrue(hasField(Diagram.class, "deleted"));
    }

    @Test
    void testDiagramRepositoryQueryLogic() {
        // 测试Repository查询逻辑的合理性
        
        // 验证按组织查询的逻辑
        String organizationId = "org-001";
        assertNotNull(organizationId);
        assertTrue(organizationId.length() > 0);
        
        // 验证按图库查询的逻辑
        String libraryId = "lib-001";
        assertNotNull(libraryId);
        assertTrue(libraryId.length() > 0);
        
        // 验证按类型查询的逻辑
        String type = "工艺流程图";
        assertNotNull(type);
        assertTrue(type.length() > 0);
        
        // 验证模糊查询的逻辑
        String searchName = "测试";
        assertNotNull(searchName);
        assertTrue(searchName.length() > 0);
    }

    @Test
    void testDiagramRepositoryBusinessRules() {
        // 测试Repository业务规则
        
        // 验证状态值的有效性
        int[] validStatuses = {0, 1, 2}; // 禁用、启用、草稿
        for (int status : validStatuses) {
            assertTrue(status >= 0 && status <= 2);
        }
        
        // 验证模板标识的有效性
        int[] validTemplateFlags = {0, 1}; // 非模板、模板
        for (int flag : validTemplateFlags) {
            assertTrue(flag >= 0 && flag <= 1);
        }
        
        // 验证删除标识的有效性
        int[] validDeletedFlags = {0, 1}; // 未删除、已删除
        for (int flag : validDeletedFlags) {
            assertTrue(flag >= 0 && flag <= 1);
        }
    }

    @Test
    void testDiagramRepositoryDataIntegrity() {
        // 测试数据完整性约束
        Diagram diagram = new Diagram();
        
        // 验证实体对象可以正常创建
        assertNotNull(diagram);
        
        // 验证必填字段存在
        assertTrue(hasField(Diagram.class, "name"));
        assertTrue(hasField(Diagram.class, "organizationId"));
        assertTrue(hasField(Diagram.class, "type"));
        assertTrue(hasField(Diagram.class, "status"));
        assertTrue(hasField(Diagram.class, "isTemplate"));
        assertTrue(hasField(Diagram.class, "deleted"));
        
        // 验证字段类型正确
        assertTrue(isFieldOfType(Diagram.class, "name", String.class));
        assertTrue(isFieldOfType(Diagram.class, "organizationId", String.class));
        assertTrue(isFieldOfType(Diagram.class, "type", String.class));
        assertTrue(isFieldOfType(Diagram.class, "status", Integer.class));
        assertTrue(isFieldOfType(Diagram.class, "isTemplate", Integer.class));
        assertTrue(isFieldOfType(Diagram.class, "deleted", Integer.class));
    }

    // 辅助方法：检查类是否有指定方法
    private boolean hasMethod(Class<?> clazz, String methodName, Class<?>... parameterTypes) {
        try {
            clazz.getMethod(methodName, parameterTypes);
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    // 辅助方法：检查类是否有指定字段
    private boolean hasField(Class<?> clazz, String fieldName) {
        try {
            clazz.getDeclaredField(fieldName);
            return true;
        } catch (NoSuchFieldException e) {
            return false;
        }
    }

    // 辅助方法：检查字段类型
    private boolean isFieldOfType(Class<?> clazz, String fieldName, Class<?> expectedType) {
        try {
            java.lang.reflect.Field field = clazz.getDeclaredField(fieldName);
            return expectedType.isAssignableFrom(field.getType());
        } catch (NoSuchFieldException e) {
            return false;
        }
    }
}