package com.blindplate.service.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blindplate.service.entity.BlindPlateLedger;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 盲板台账Repository接口
 */
@Mapper
public interface BlindPlateLedgerRepository extends BaseMapper<BlindPlateLedger> {
    
    /**
     * 根据组织ID查询盲板台账列表
     * @param organizationId 组织ID
     * @return 盲板台账列表
     */
    List<BlindPlateLedger> selectByOrganizationId(@Param("organizationId") String organizationId);
    
    /**
     * 根据工作包ID查询盲板台账列表
     * @param workPackageId 工作包ID
     * @return 盲板台账列表
     */
    List<BlindPlateLedger> selectByWorkPackageId(@Param("workPackageId") String workPackageId);
    
    /**
     * 根据法兰副点位ID查询盲板台账列表
     * @param flangePointId 法兰副点位ID
     * @return 盲板台账列表
     */
    List<BlindPlateLedger> selectByFlangePointId(@Param("flangePointId") String flangePointId);
    
    /**
     * 根据盲板ID查询台账记录
     * @param blindPlateId 盲板ID
     * @return 盲板台账列表
     */
    List<BlindPlateLedger> selectByBlindPlateId(@Param("blindPlateId") String blindPlateId);
    
    /**
     * 分页查询盲板台账
     * @param page 分页参数
     * @param organizationId 组织ID
     * @param ledgerType 台账类型
     * @param operationStatus 操作状态
     * @param acceptanceStatus 验收状态
     * @param workPackageId 工作包ID
     * @return 分页结果
     */
    IPage<BlindPlateLedger> selectPageWithConditions(
            Page<BlindPlateLedger> page,
            @Param("organizationId") String organizationId,
            @Param("ledgerType") String ledgerType,
            @Param("operationStatus") String operationStatus,
            @Param("acceptanceStatus") String acceptanceStatus,
            @Param("workPackageId") String workPackageId
    );
    
    /**
     * 根据台账编号查询（用于唯一性校验）
     * @param ledgerNo 台账编号
     * @param organizationId 组织ID
     * @return 盲板台账
     */
    BlindPlateLedger selectByLedgerNo(@Param("ledgerNo") String ledgerNo, @Param("organizationId") String organizationId);
    
    /**
     * 根据二维码查询台账记录
     * @param qrCode 二维码
     * @return 盲板台账
     */
    BlindPlateLedger selectByQrCode(@Param("qrCode") String qrCode);
    
    /**
     * 查询指定时间范围内的台账记录
     * @param organizationId 组织ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 盲板台账列表
     */
    List<BlindPlateLedger> selectByTimeRange(
            @Param("organizationId") String organizationId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
    
    /**
     * 统计各操作状态的台账数量
     * @param organizationId 组织ID
     * @return 状态统计结果
     */
    List<java.util.Map<String, Object>> countByOperationStatus(@Param("organizationId") String organizationId);
    
    /**
     * 统计各验收状态的台账数量
     * @param organizationId 组织ID
     * @return 验收状态统计结果
     */
    List<java.util.Map<String, Object>> countByAcceptanceStatus(@Param("organizationId") String organizationId);
    
    /**
     * 查询待验收的台账记录
     * @param organizationId 组织ID
     * @param acceptancePerson 验收人员
     * @return 待验收台账列表
     */
    List<BlindPlateLedger> selectPendingAcceptance(
            @Param("organizationId") String organizationId,
            @Param("acceptancePerson") String acceptancePerson
    );
    
    /**
     * 查询超期未完成的台账记录
     * @param organizationId 组织ID
     * @param currentTime 当前时间
     * @return 超期台账列表
     */
    List<BlindPlateLedger> selectOverdueLedgers(
            @Param("organizationId") String organizationId,
            @Param("currentTime") LocalDateTime currentTime
    );
    
    /**
     * 批量更新操作状态
     * @param ledgerIds 台账ID列表
     * @param operationStatus 操作状态
     * @param updatedBy 更新人
     * @return 更新数量
     */
    int batchUpdateOperationStatus(
            @Param("ledgerIds") List<String> ledgerIds,
            @Param("operationStatus") String operationStatus,
            @Param("updatedBy") String updatedBy
    );
}