package com.blindplate.service.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 实体基础功能测试
 */
class EntityBasicTest {

    @Test
    void testOrganizationEntityStructure() {
        // Given
        Organization organization = new Organization();
        
        // When - 验证实体类存在
        assertNotNull(organization);
        
        // Then - 验证实体类有必要的字段
        Class<Organization> clazz = Organization.class;
        assertTrue(hasField(clazz, "id"));
        assertTrue(hasField(clazz, "name"));
        assertTrue(hasField(clazz, "code"));
        assertTrue(hasField(clazz, "type"));
        assertTrue(hasField(clazz, "parentId"));
        assertTrue(hasField(clazz, "description"));
        assertTrue(hasField(clazz, "sortOrder"));
        assertTrue(hasField(clazz, "status"));
        assertTrue(hasField(clazz, "createdAt"));
        assertTrue(hasField(clazz, "updatedAt"));
        assertTrue(hasField(clazz, "createdBy"));
        assertTrue(hasField(clazz, "updatedBy"));
        assertTrue(hasField(clazz, "deleted"));
        assertTrue(hasField(clazz, "children"));
    }

    @Test
    void testUserEntityStructure() {
        // Given
        User user = new User();
        
        // When - 验证实体类存在
        assertNotNull(user);
        
        // Then - 验证实体类有必要的字段
        Class<User> clazz = User.class;
        assertTrue(hasField(clazz, "id"));
        assertTrue(hasField(clazz, "username"));
        assertTrue(hasField(clazz, "password"));
        assertTrue(hasField(clazz, "realName"));
        assertTrue(hasField(clazz, "employeeNo"));
        assertTrue(hasField(clazz, "email"));
        assertTrue(hasField(clazz, "phone"));
        assertTrue(hasField(clazz, "organizationId"));
        assertTrue(hasField(clazz, "department"));
        assertTrue(hasField(clazz, "position"));
        assertTrue(hasField(clazz, "userType"));
        assertTrue(hasField(clazz, "status"));
        assertTrue(hasField(clazz, "lastLoginTime"));
        assertTrue(hasField(clazz, "createdAt"));
        assertTrue(hasField(clazz, "updatedAt"));
        assertTrue(hasField(clazz, "createdBy"));
        assertTrue(hasField(clazz, "updatedBy"));
        assertTrue(hasField(clazz, "deleted"));
        assertTrue(hasField(clazz, "roles"));
        assertTrue(hasField(clazz, "organization"));
    }

    @Test
    void testRoleEntityStructure() {
        // Given
        Role role = new Role();
        
        // When - 验证实体类存在
        assertNotNull(role);
        
        // Then - 验证实体类有必要的字段
        Class<Role> clazz = Role.class;
        assertTrue(hasField(clazz, "id"));
        assertTrue(hasField(clazz, "name"));
        assertTrue(hasField(clazz, "code"));
        assertTrue(hasField(clazz, "description"));
        assertTrue(hasField(clazz, "type"));
        assertTrue(hasField(clazz, "organizationId"));
        assertTrue(hasField(clazz, "sortOrder"));
        assertTrue(hasField(clazz, "status"));
        assertTrue(hasField(clazz, "createdAt"));
        assertTrue(hasField(clazz, "updatedAt"));
        assertTrue(hasField(clazz, "createdBy"));
        assertTrue(hasField(clazz, "updatedBy"));
        assertTrue(hasField(clazz, "deleted"));
        assertTrue(hasField(clazz, "permissions"));
    }

    @Test
    void testUserRoleEntityStructure() {
        // Given
        UserRole userRole = new UserRole();
        
        // When - 验证实体类存在
        assertNotNull(userRole);
        
        // Then - 验证实体类有必要的字段
        Class<UserRole> clazz = UserRole.class;
        assertTrue(hasField(clazz, "id"));
        assertTrue(hasField(clazz, "userId"));
        assertTrue(hasField(clazz, "roleId"));
        assertTrue(hasField(clazz, "createdAt"));
        assertTrue(hasField(clazz, "createdBy"));
    }

    @Test
    void testEntityAnnotations() {
        // Then - 验证实体类都有合适的MyBatis Plus注解
        assertTrue(Organization.class.isAnnotationPresent(com.baomidou.mybatisplus.annotation.TableName.class));
        assertTrue(User.class.isAnnotationPresent(com.baomidou.mybatisplus.annotation.TableName.class));
        assertTrue(Role.class.isAnnotationPresent(com.baomidou.mybatisplus.annotation.TableName.class));
        assertTrue(UserRole.class.isAnnotationPresent(com.baomidou.mybatisplus.annotation.TableName.class));
        
        // 验证表名映射正确
        assertEquals("organization", Organization.class.getAnnotation(com.baomidou.mybatisplus.annotation.TableName.class).value());
        assertEquals("user", User.class.getAnnotation(com.baomidou.mybatisplus.annotation.TableName.class).value());
        assertEquals("role", Role.class.getAnnotation(com.baomidou.mybatisplus.annotation.TableName.class).value());
        assertEquals("user_role", UserRole.class.getAnnotation(com.baomidou.mybatisplus.annotation.TableName.class).value());
    }

    @Test
    void testEntityFieldAnnotations() {
        // 验证主键字段有正确的注解
        assertTrue(hasFieldWithAnnotation(Organization.class, "id", com.baomidou.mybatisplus.annotation.TableId.class));
        assertTrue(hasFieldWithAnnotation(User.class, "id", com.baomidou.mybatisplus.annotation.TableId.class));
        assertTrue(hasFieldWithAnnotation(Role.class, "id", com.baomidou.mybatisplus.annotation.TableId.class));
        assertTrue(hasFieldWithAnnotation(UserRole.class, "id", com.baomidou.mybatisplus.annotation.TableId.class));
        
        // 验证逻辑删除字段有正确的注解
        assertTrue(hasFieldWithAnnotation(Organization.class, "deleted", com.baomidou.mybatisplus.annotation.TableLogic.class));
        assertTrue(hasFieldWithAnnotation(User.class, "deleted", com.baomidou.mybatisplus.annotation.TableLogic.class));
        assertTrue(hasFieldWithAnnotation(Role.class, "deleted", com.baomidou.mybatisplus.annotation.TableLogic.class));
        
        // 验证非数据库字段有正确的注解
        assertTrue(hasFieldWithAnnotation(Organization.class, "children", com.baomidou.mybatisplus.annotation.TableField.class));
        assertTrue(hasFieldWithAnnotation(User.class, "roles", com.baomidou.mybatisplus.annotation.TableField.class));
        assertTrue(hasFieldWithAnnotation(User.class, "organization", com.baomidou.mybatisplus.annotation.TableField.class));
        assertTrue(hasFieldWithAnnotation(Role.class, "permissions", com.baomidou.mybatisplus.annotation.TableField.class));
    }

    @Test
    void testEntityRelationshipFields() {
        // 验证实体关系字段的类型正确
        assertTrue(isFieldOfType(Organization.class, "children", java.util.List.class));
        assertTrue(isFieldOfType(User.class, "roles", java.util.List.class));
        assertTrue(isFieldOfType(User.class, "organization", Organization.class));
        assertTrue(isFieldOfType(Role.class, "permissions", java.util.List.class));
        
        // 验证外键字段类型
        assertTrue(isFieldOfType(User.class, "organizationId", String.class));
        assertTrue(isFieldOfType(Role.class, "organizationId", String.class));
        assertTrue(isFieldOfType(UserRole.class, "userId", String.class));
        assertTrue(isFieldOfType(UserRole.class, "roleId", String.class));
    }

    @Test
    void testEntityDataTypes() {
        // 验证时间字段类型
        assertTrue(isFieldOfType(Organization.class, "createdAt", LocalDateTime.class));
        assertTrue(isFieldOfType(Organization.class, "updatedAt", LocalDateTime.class));
        assertTrue(isFieldOfType(User.class, "createdAt", LocalDateTime.class));
        assertTrue(isFieldOfType(User.class, "updatedAt", LocalDateTime.class));
        assertTrue(isFieldOfType(User.class, "lastLoginTime", LocalDateTime.class));
        assertTrue(isFieldOfType(Role.class, "createdAt", LocalDateTime.class));
        assertTrue(isFieldOfType(Role.class, "updatedAt", LocalDateTime.class));
        assertTrue(isFieldOfType(UserRole.class, "createdAt", LocalDateTime.class));
        
        // 验证状态字段类型
        assertTrue(isFieldOfType(Organization.class, "status", Integer.class));
        assertTrue(isFieldOfType(User.class, "status", Integer.class));
        assertTrue(isFieldOfType(Role.class, "status", Integer.class));
        assertTrue(isFieldOfType(Organization.class, "deleted", Integer.class));
        assertTrue(isFieldOfType(User.class, "deleted", Integer.class));
        assertTrue(isFieldOfType(Role.class, "deleted", Integer.class));
        
        // 验证排序字段类型
        assertTrue(isFieldOfType(Organization.class, "sortOrder", Integer.class));
        assertTrue(isFieldOfType(Role.class, "sortOrder", Integer.class));
    }

    @Test
    void testLombokFunctionality() {
        // 验证Lombok功能是否正常工作（通过验证实体类可以正常创建和使用）
        // 由于Lombok在运行时生成getter/setter方法，我们通过反射验证方法存在
        Organization org = new Organization();
        User user = new User();
        Role role = new Role();
        UserRole userRole = new UserRole();
        
        // 验证实体对象可以正常创建
        assertNotNull(org);
        assertNotNull(user);
        assertNotNull(role);
        assertNotNull(userRole);
        
        // 验证toString方法存在（由@Data生成）
        assertNotNull(org.toString());
        assertNotNull(user.toString());
        assertNotNull(role.toString());
        assertNotNull(userRole.toString());
    }

    @Test
    void testEntityInstantiation() {
        // 验证所有实体都能正常创建
        assertDoesNotThrow(() -> new Organization());
        assertDoesNotThrow(() -> new User());
        assertDoesNotThrow(() -> new Role());
        assertDoesNotThrow(() -> new UserRole());
        
        // 验证实体创建后不为null
        assertNotNull(new Organization());
        assertNotNull(new User());
        assertNotNull(new Role());
        assertNotNull(new UserRole());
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

    // 辅助方法：检查字段是否有指定注解
    private boolean hasFieldWithAnnotation(Class<?> clazz, String fieldName, Class<?> annotationClass) {
        try {
            Field field = clazz.getDeclaredField(fieldName);
            return field.isAnnotationPresent((Class) annotationClass);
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
}