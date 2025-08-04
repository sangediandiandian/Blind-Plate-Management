package com.blindplate.service.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blindplate.service.entity.DiagramLibrary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 流程图库数据访问接口
 */
@Mapper
public interface DiagramLibraryRepository extends BaseMapper<DiagramLibrary> {
    
    /**
     * 根据组织ID查询图库列表
     */
    @Select("SELECT * FROM diagram_library WHERE organization_id = #{organizationId} AND deleted = 0 ORDER BY sort_order ASC, created_at ASC")
    List<DiagramLibrary> findByOrganizationId(@Param("organizationId") String organizationId);
    
    /**
     * 根据父级ID查询子图库列表
     */
    @Select("SELECT * FROM diagram_library WHERE parent_id = #{parentId} AND deleted = 0 ORDER BY sort_order ASC, created_at ASC")
    List<DiagramLibrary> findByParentId(@Param("parentId") String parentId);
    
    /**
     * 查询根级图库列表（无父级）
     */
    @Select("SELECT * FROM diagram_library WHERE parent_id IS NULL AND deleted = 0 ORDER BY sort_order ASC, created_at ASC")
    List<DiagramLibrary> findRootLibraries();
    
    /**
     * 根据组织ID查询根级图库列表
     */
    @Select("SELECT * FROM diagram_library WHERE organization_id = #{organizationId} AND parent_id IS NULL AND deleted = 0 ORDER BY sort_order ASC, created_at ASC")
    List<DiagramLibrary> findRootLibrariesByOrganizationId(@Param("organizationId") String organizationId);
    
    /**
     * 根据类型查询图库列表
     */
    @Select("SELECT * FROM diagram_library WHERE type = #{type} AND deleted = 0 ORDER BY sort_order ASC, created_at ASC")
    List<DiagramLibrary> findByType(@Param("type") String type);
    
    /**
     * 查询叶子节点图库列表
     */
    @Select("SELECT * FROM diagram_library WHERE is_leaf = 1 AND deleted = 0 ORDER BY sort_order ASC, created_at ASC")
    List<DiagramLibrary> findLeafLibraries();
    
    /**
     * 根据路径前缀查询图库列表（用于查询某个节点的所有子孙节点）
     */
    @Select("SELECT * FROM diagram_library WHERE path LIKE CONCAT(#{pathPrefix}, '%') AND deleted = 0 ORDER BY path ASC")
    List<DiagramLibrary> findByPathPrefix(@Param("pathPrefix") String pathPrefix);
    
    /**
     * 根据名称模糊查询图库
     */
    @Select("SELECT * FROM diagram_library WHERE name LIKE CONCAT('%', #{name}, '%') AND deleted = 0 ORDER BY sort_order ASC, created_at ASC")
    List<DiagramLibrary> findByNameLike(@Param("name") String name);
    
    /**
     * 统计子图库数量
     */
    @Select("SELECT COUNT(*) FROM diagram_library WHERE parent_id = #{parentId} AND deleted = 0")
    int countByParentId(@Param("parentId") String parentId);
    
    /**
     * 获取指定层级的图库列表
     */
    @Select("SELECT * FROM diagram_library WHERE level = #{level} AND deleted = 0 ORDER BY sort_order ASC, created_at ASC")
    List<DiagramLibrary> findByLevel(@Param("level") Integer level);
}