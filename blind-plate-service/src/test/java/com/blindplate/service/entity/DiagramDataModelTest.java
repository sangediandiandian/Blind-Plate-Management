package com.blindplate.service.entity;

import com.blindplate.service.repository.DiagramRepository;
import com.blindplate.service.repository.DiagramElementRepository;
import com.blindplate.service.repository.DiagramLibraryRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 流程图数据模型基础测试
 */
class DiagramDataModelTest {

    @Test
    void testDiagramEntityExists() {
        // 验证Diagram实体类存在且可以实例化
        assertDoesNotThrow(() -> new Diagram());
        assertNotNull(new Diagram());
    }

    @Test
    void testDiagramElementEntityExists() {
        // 验证DiagramElement实体类存在且可以实例化
        assertDoesNotThrow(() -> new DiagramElement());
        assertNotNull(new DiagramElement());
    }

    @Test
    void testDiagramLibraryEntityExists() {
        // 验证DiagramLibrary实体类存在且可以实例化
        assertDoesNotThrow(() -> new DiagramLibrary());
        assertNotNull(new DiagramLibrary());
    }

    @Test
    void testDiagramEntityFields() {
        // 验证Diagram实体有必要的字段
        Class<Diagram> clazz = Diagram.class;
        assertTrue(hasField(clazz, "id"));
        assertTrue(hasField(clazz, "name"));
        assertTrue(hasField(clazz, "organizationId"));
        assertTrue(hasField(clazz, "type"));
        assertTrue(hasField(clazz, "version"));
        assertTrue(hasField(clazz, "svgData"));
        assertTrue(hasField(clazz, "pdfUrl"));
        assertTrue(hasField(clazz, "originalFileUrl"));
        assertTrue(hasField(clazz, "originalFileType"));
        assertTrue(hasField(clazz, "description"));
        assertTrue(hasField(clazz, "libraryId"));
        assertTrue(hasField(clazz, "status"));
        assertTrue(hasField(clazz, "isTemplate"));
        assertTrue(hasField(clazz, "createdAt"));
        assertTrue(hasField(clazz, "updatedAt"));
        assertTrue(hasField(clazz, "createdBy"));
        assertTrue(hasField(clazz, "updatedBy"));
        assertTrue(hasField(clazz, "deleted"));
        assertTrue(hasField(clazz, "organization"));
        assertTrue(hasField(clazz, "elements"));
        assertTrue(hasField(clazz, "library"));
    }

    @Test
    void testDiagramElementEntityFields() {
        // 验证DiagramElement实体有必要的字段
        Class<DiagramElement> clazz = DiagramElement.class;
        assertTrue(hasField(clazz, "id"));
        assertTrue(hasField(clazz, "diagramId"));
        assertTrue(hasField(clazz, "name"));
        assertTrue(hasField(clazz, "type"));
        assertTrue(hasField(clazz, "subType"));
        assertTrue(hasField(clazz, "svgElementId"));
        assertTrue(hasField(clazz, "xCoordinate"));
        assertTrue(hasField(clazz, "yCoordinate"));
        assertTrue(hasField(clazz, "width"));
        assertTrue(hasField(clazz, "height"));
        assertTrue(hasField(clazz, "rotation"));
        assertTrue(hasField(clazz, "styleProperties"));
        assertTrue(hasField(clazz, "equipmentId"));
        assertTrue(hasField(clazz, "pipelineId"));
        assertTrue(hasField(clazz, "flangePointId"));
        assertTrue(hasField(clazz, "properties"));
        assertTrue(hasField(clazz, "description"));
        assertTrue(hasField(clazz, "isInteractive"));
        assertTrue(hasField(clazz, "status"));
        assertTrue(hasField(clazz, "createdAt"));
        assertTrue(hasField(clazz, "updatedAt"));
        assertTrue(hasField(clazz, "createdBy"));
        assertTrue(hasField(clazz, "updatedBy"));
        assertTrue(hasField(clazz, "deleted"));
        assertTrue(hasField(clazz, "diagram"));
    }

    @Test
    void testDiagramLibraryEntityFields() {
        // 验证DiagramLibrary实体有必要的字段
        Class<DiagramLibrary> clazz = DiagramLibrary.class;
        assertTrue(hasField(clazz, "id"));
        assertTrue(hasField(clazz, "name"));
        assertTrue(hasField(clazz, "parentId"));
        assertTrue(hasField(clazz, "organizationId"));
        assertTrue(hasField(clazz, "type"));
        assertTrue(hasField(clazz, "code"));
        assertTrue(hasField(clazz, "description"));
        assertTrue(hasField(clazz, "sortOrder"));
        assertTrue(hasField(clazz, "path"));
        assertTrue(hasField(clazz, "level"));
        assertTrue(hasField(clazz, "isLeaf"));
        assertTrue(hasField(clazz, "status"));
        assertTrue(hasField(clazz, "createdAt"));
        assertTrue(hasField(clazz, "updatedAt"));
        assertTrue(hasField(clazz, "createdBy"));
        assertTrue(hasField(clazz, "updatedBy"));
        assertTrue(hasField(clazz, "deleted"));
        assertTrue(hasField(clazz, "organization"));
        assertTrue(hasField(clazz, "children"));
        assertTrue(hasField(clazz, "diagrams"));
        assertTrue(hasField(clazz, "parent"));
    }

    @Test
    void testEntityAnnotations() {
        // 验证实体类都有合适的MyBatis Plus注解
        assertTrue(Diagram.class.isAnnotationPresent(com.baomidou.mybatisplus.annotation.TableName.class));
        assertTrue(DiagramElement.class.isAnnotationPresent(com.baomidou.mybatisplus.annotation.TableName.class));
        assertTrue(DiagramLibrary.class.isAnnotationPresent(com.baomidou.mybatisplus.annotation.TableName.class));
        
        // 验证表名映射正确
        assertEquals("diagram", Diagram.class.getAnnotation(com.baomidou.mybatisplus.annotation.TableName.class).value());
        assertEquals("diagram_element", DiagramElement.class.getAnnotation(com.baomidou.mybatisplus.annotation.TableName.class).value());
        assertEquals("diagram_library", DiagramLibrary.class.getAnnotation(com.baomidou.mybatisplus.annotation.TableName.class).value());
    }

    @Test
    void testFieldTypes() {
        // 验证关键字段的类型正确
        assertTrue(isFieldOfType(Diagram.class, "createdAt", LocalDateTime.class));
        assertTrue(isFieldOfType(Diagram.class, "updatedAt", LocalDateTime.class));
        assertTrue(isFieldOfType(Diagram.class, "status", Integer.class));
        assertTrue(isFieldOfType(Diagram.class, "isTemplate", Integer.class));
        assertTrue(isFieldOfType(Diagram.class, "deleted", Integer.class));
        assertTrue(isFieldOfType(Diagram.class, "elements", List.class));
        
        assertTrue(isFieldOfType(DiagramElement.class, "xCoordinate", Double.class));
        assertTrue(isFieldOfType(DiagramElement.class, "yCoordinate", Double.class));
        assertTrue(isFieldOfType(DiagramElement.class, "width", Double.class));
        assertTrue(isFieldOfType(DiagramElement.class, "height", Double.class));
        assertTrue(isFieldOfType(DiagramElement.class, "rotation", Double.class));
        assertTrue(isFieldOfType(DiagramElement.class, "isInteractive", Integer.class));
        
        assertTrue(isFieldOfType(DiagramLibrary.class, "level", Integer.class));
        assertTrue(isFieldOfType(DiagramLibrary.class, "isLeaf", Integer.class));
        assertTrue(isFieldOfType(DiagramLibrary.class, "sortOrder", Integer.class));
        assertTrue(isFieldOfType(DiagramLibrary.class, "children", List.class));
        assertTrue(isFieldOfType(DiagramLibrary.class, "diagrams", List.class));
    }

    @Test
    void testRepositoryInterfacesExist() {
        // 验证Repository接口存在
        assertNotNull(DiagramRepository.class);
        assertNotNull(DiagramElementRepository.class);
        assertNotNull(DiagramLibraryRepository.class);
        
        // 验证继承了BaseMapper
        assertTrue(com.baomidou.mybatisplus.core.mapper.BaseMapper.class.isAssignableFrom(DiagramRepository.class));
        assertTrue(com.baomidou.mybatisplus.core.mapper.BaseMapper.class.isAssignableFrom(DiagramElementRepository.class));
        assertTrue(com.baomidou.mybatisplus.core.mapper.BaseMapper.class.isAssignableFrom(DiagramLibraryRepository.class));
        
        // 验证有@Mapper注解
        assertTrue(DiagramRepository.class.isAnnotationPresent(org.apache.ibatis.annotations.Mapper.class));
        assertTrue(DiagramElementRepository.class.isAnnotationPresent(org.apache.ibatis.annotations.Mapper.class));
        assertTrue(DiagramLibraryRepository.class.isAnnotationPresent(org.apache.ibatis.annotations.Mapper.class));
    }

    @Test
    void testRepositoryMethods() {
        // 验证Repository接口有必要的方法
        assertTrue(hasMethod(DiagramRepository.class, "findByOrganizationId", String.class));
        assertTrue(hasMethod(DiagramRepository.class, "findByLibraryId", String.class));
        assertTrue(hasMethod(DiagramRepository.class, "findByType", String.class));
        assertTrue(hasMethod(DiagramRepository.class, "findTemplates"));
        assertTrue(hasMethod(DiagramRepository.class, "countByOrganizationId", String.class));
        
        assertTrue(hasMethod(DiagramElementRepository.class, "findByDiagramId", String.class));
        assertTrue(hasMethod(DiagramElementRepository.class, "findByType", String.class));
        assertTrue(hasMethod(DiagramElementRepository.class, "findByEquipmentId", String.class));
        assertTrue(hasMethod(DiagramElementRepository.class, "countByDiagramId", String.class));
        
        assertTrue(hasMethod(DiagramLibraryRepository.class, "findByOrganizationId", String.class));
        assertTrue(hasMethod(DiagramLibraryRepository.class, "findByParentId", String.class));
        assertTrue(hasMethod(DiagramLibraryRepository.class, "findRootLibraries"));
        assertTrue(hasMethod(DiagramLibraryRepository.class, "countByParentId", String.class));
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
            Field field = clazz.getDeclaredField(fieldName);
            return expectedType.isAssignableFrom(field.getType());
        } catch (NoSuchFieldException e) {
            return false;
        }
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
}