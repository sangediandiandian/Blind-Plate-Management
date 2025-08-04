package com.blindplate.service.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blindplate.service.entity.OperationRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 作业记录Repository接口
 */
@Mapper
public interface OperationRecordRepository extends BaseMapper<OperationRecord> {
    
    /**
     * 根据台账ID查询作业记录列表
     * @param ledgerId 台账ID
     * @return 作业记录列表
     */
    List<OperationRecord> selectByLedgerId(@Param("ledgerId") String ledgerId);
    
    /**
     * 根据工作包ID查询作业记录列表
     * @param workPackageId 工作包ID
     * @return 作业记录列表
     */
    List<OperationRecord> selectByWorkPackageId(@Param("workPackageId") String workPackageId);
    
    /**
     * 根据操作人员ID查询作业记录列表
     * @param operatorId 操作人员ID
     * @return 作业记录列表
     */
    List<OperationRecord> selectByOperatorId(@Param("operatorId") String operatorId);
    
    /**
     * 分页查询作业记录
     * @param page 分页参数
     * @param organizationId 组织ID
     * @param operationType 操作类型
     * @param operationStatus 操作状态
     * @param operatorId 操作人员ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 分页结果
     */
    IPage<OperationRecord> selectPageWithConditions(
            Page<OperationRecord> page,
            @Param("organizationId") String organizationId,
            @Param("operationType") String operationType,
            @Param("operationStatus") String operationStatus,
            @Param("operatorId") String operatorId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
    
    /**
     * 查询指定时间范围内的作业记录
     * @param organizationId 组织ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 作业记录列表
     */
    List<OperationRecord> selectByTimeRange(
            @Param("organizationId") String organizationId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
    
    /**
     * 查询进行中的作业记录
     * @param organizationId 组织ID
     * @return 进行中的作业记录列表
     */
    List<OperationRecord> selectInProgressRecords(@Param("organizationId") String organizationId);
    
    /**
     * 查询待验收的作业记录
     * @param organizationId 组织ID
     * @param inspectorId 验收人员ID
     * @return 待验收作业记录列表
     */
    List<OperationRecord> selectPendingInspection(
            @Param("organizationId") String organizationId,
            @Param("inspectorId") String inspectorId
    );
    
    /**
     * 统计各操作类型的作业记录数量
     * @param organizationId 组织ID
     * @return 操作类型统计结果
     */
    List<java.util.Map<String, Object>> countByOperationType(@Param("organizationId") String organizationId);
    
    /**
     * 统计各操作状态的作业记录数量
     * @param organizationId 组织ID
     * @return 操作状态统计结果
     */
    List<java.util.Map<String, Object>> countByOperationStatus(@Param("organizationId") String organizationId);
    
    /**
     * 批量更新作业记录状态
     * @param recordIds 记录ID列表
     * @param operationStatus 操作状态
     * @param updatedBy 更新人
     * @return 更新数量
     */
    int batchUpdateOperationStatus(
            @Param("recordIds") List<String> recordIds,
            @Param("operationStatus") String operationStatus,
            @Param("updatedBy") String updatedBy
    );
}