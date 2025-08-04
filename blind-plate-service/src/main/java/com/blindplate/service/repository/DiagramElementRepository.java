package com.blindplate.service.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blindplate.service.entity.DiagramElement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 流程图元素数据访问接口
 */
@Mapper
public interface DiagramElementRepository extends BaseMapper<DiagramElement> {
    
    /**
     * 根据流程图ID查询元素列表
     */
    @Select("SELECT * FROM diagram_element WHERE diagram_id = #{diagramId} AND deleted = 0 ORDER BY created_at ASC")
    List<DiagramElement> findByDiagramId(@Param("diagramId") String diagramId);
    
    /**
     * 根据元素类型查询元素列表
     */
    @Select("SELECT * FROM diagram_element WHERE type = #{type} AND deleted = 0 ORDER BY created_at DESC")
    List<DiagramElement> findByType(@Param("type") String type);
    
    /**
     * 根据设备ID查询关联的元素
     */
    @Select("SELECT * FROM diagram_element WHERE equipment_id = #{equipmentId} AND deleted = 0")
    List<DiagramElement> findByEquipmentId(@Param("equipmentId") String equipmentId);
    
    /**
     * 根据管线ID查询关联的元素
     */
    @Select("SELECT * FROM diagram_element WHERE pipeline_id = #{pipelineId} AND deleted = 0")
    List<DiagramElement> findByPipelineId(@Param("pipelineId") String pipelineId);
    
    /**
     * 根据法兰副点位ID查询关联的元素
     */
    @Select("SELECT * FROM diagram_element WHERE flange_point_id = #{flangePointId} AND deleted = 0")
    List<DiagramElement> findByFlangePointId(@Param("flangePointId") String flangePointId);
    
    /**
     * 查询可交互的元素列表
     */
    @Select("SELECT * FROM diagram_element WHERE diagram_id = #{diagramId} AND is_interactive = 1 AND deleted = 0")
    List<DiagramElement> findInteractiveElementsByDiagramId(@Param("diagramId") String diagramId);
    
    /**
     * 根据SVG元素ID查询元素
     */
    @Select("SELECT * FROM diagram_element WHERE diagram_id = #{diagramId} AND svg_element_id = #{svgElementId} AND deleted = 0")
    DiagramElement findBySvgElementId(@Param("diagramId") String diagramId, @Param("svgElementId") String svgElementId);
    
    /**
     * 统计流程图中的元素数量
     */
    @Select("SELECT COUNT(*) FROM diagram_element WHERE diagram_id = #{diagramId} AND deleted = 0")
    int countByDiagramId(@Param("diagramId") String diagramId);
}