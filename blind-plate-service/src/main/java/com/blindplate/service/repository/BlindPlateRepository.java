package com.blindplate.service.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blindplate.service.entity.BlindPlate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 盲板Repository接口
 */
@Mapper
public interface BlindPlateRepository extends BaseMapper<BlindPlate> {
    
    /**
     * 根据组织ID查询盲板列表
     * @param organizationId 组织ID
     * @return 盲板列表
     */
    List<BlindPlate> selectByOrganizationId(@Param("organizationId") String organizationId);
    
    /**
     * 根据盲板类型查询盲板列表
     * @param plateType 盲板类型
     * @param organizationId 组织ID
     * @return 盲板列表
     */
    List<BlindPlate> selectByPlateType(@Param("plateType") String plateType, @Param("organizationId") String organizationId);
    
    /**
     * 根据当前状态查询盲板列表
     * @param currentStatus 当前状态
     * @param organizationId 组织ID
     * @return 盲板列表
     */
    List<BlindPlate> selectByCurrentStatus(@Param("currentStatus") String currentStatus, @Param("organizationId") String organizationId);
    
    /**
     * 分页查询盲板
     * @param page 分页参数
     * @param organizationId 组织ID
     * @param plateType 盲板类型
     * @param plateSpec 盲板规格
     * @param currentStatus 当前状态
     * @param plateNo 盲板编号
     * @return 分页结果
     */
    IPage<BlindPlate> selectPageWithConditions(
            Page<BlindPlate> page,
            @Param("organizationId") String organizationId,
            @Param("plateType") String plateType,
            @Param("plateSpec") String plateSpec,
            @Param("currentStatus") String currentStatus,
            @Param("plateNo") String plateNo
    );
    
    /**
     * 根据盲板编号查询（用于唯一性校验）
     * @param plateNo 盲板编号
     * @param organizationId 组织ID
     * @return 盲板
     */
    BlindPlate selectByPlateNo(@Param("plateNo") String plateNo, @Param("organizationId") String organizationId);
    
    /**
     * 根据规格和材质查询可用盲板
     * @param plateSpec 盲板规格
     * @param plateMaterial 盲板材质
     * @param organizationId 组织ID
     * @return 可用盲板列表
     */
    List<BlindPlate> selectAvailablePlates(
            @Param("plateSpec") String plateSpec,
            @Param("plateMaterial") String plateMaterial,
            @Param("organizationId") String organizationId
    );
    
    /**
     * 统计各状态盲板数量
     * @param organizationId 组织ID
     * @return 状态统计结果
     */
    List<java.util.Map<String, Object>> countByStatus(@Param("organizationId") String organizationId);
    
    /**
     * 查询即将到期检验的盲板
     * @param organizationId 组织ID
     * @param days 提前天数
     * @return 即将到期检验的盲板列表
     */
    List<BlindPlate> selectExpiringInspection(@Param("organizationId") String organizationId, @Param("days") Integer days);
}