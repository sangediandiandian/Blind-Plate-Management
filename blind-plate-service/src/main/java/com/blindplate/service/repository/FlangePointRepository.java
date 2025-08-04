package com.blindplate.service.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blindplate.service.entity.FlangePoint;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 法兰副点位Repository接口
 */
@Mapper
public interface FlangePointRepository extends BaseMapper<FlangePoint> {
    
    /**
     * 根据组织ID查询法兰副点位列表
     * @param organizationId 组织ID
     * @return 法兰副点位列表
     */
    List<FlangePoint> selectByOrganizationId(@Param("organizationId") String organizationId);
    
    /**
     * 根据流程图ID查询法兰副点位列表
     * @param diagramId 流程图ID
     * @return 法兰副点位列表
     */
    List<FlangePoint> selectByDiagramId(@Param("diagramId") String diagramId);
    
    /**
     * 根据管线编号查询法兰副点位列表
     * @param pipelineNo 管线编号
     * @return 法兰副点位列表
     */
    List<FlangePoint> selectByPipelineNo(@Param("pipelineNo") String pipelineNo);
    
    /**
     * 分页查询法兰副点位
     * @param page 分页参数
     * @param organizationId 组织ID
     * @param unitName 装置名称
     * @param systemName 系统名称
     * @param flangeNo 法兰副编号
     * @return 分页结果
     */
    IPage<FlangePoint> selectPageWithConditions(
            Page<FlangePoint> page,
            @Param("organizationId") String organizationId,
            @Param("unitName") String unitName,
            @Param("systemName") String systemName,
            @Param("flangeNo") String flangeNo
    );
    
    /**
     * 根据法兰副编号查询（用于唯一性校验）
     * @param flangeNo 法兰副编号
     * @param organizationId 组织ID
     * @return 法兰副点位
     */
    FlangePoint selectByFlangeNo(@Param("flangeNo") String flangeNo, @Param("organizationId") String organizationId);
    
    /**
     * 批量插入法兰副点位
     * @param flangePoints 法兰副点位列表
     * @return 插入数量
     */
    int batchInsert(@Param("list") List<FlangePoint> flangePoints);
    
    /**
     * 根据坐标范围查询法兰副点位（用于流程图区域查询）
     * @param diagramId 流程图ID
     * @param minX 最小X坐标
     * @param maxX 最大X坐标
     * @param minY 最小Y坐标
     * @param maxY 最大Y坐标
     * @return 法兰副点位列表
     */
    List<FlangePoint> selectByCoordinateRange(
            @Param("diagramId") String diagramId,
            @Param("minX") Double minX,
            @Param("maxX") Double maxX,
            @Param("minY") Double minY,
            @Param("maxY") Double maxY
    );
}