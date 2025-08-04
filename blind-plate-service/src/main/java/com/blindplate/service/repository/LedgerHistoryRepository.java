package com.blindplate.service.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blindplate.service.entity.LedgerHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 台账历史记录Repository接口
 */
@Mapper
public interface LedgerHistoryRepository extends BaseMapper<LedgerHistory> {
    
    /**
     * 根据台账ID查询历史记录列表
     * @param ledgerId 台账ID
     * @return 历史记录列表
     */
    List<LedgerHistory> selectByLedgerId(@Param("ledgerId") String ledgerId);
    
    /**
     * 根据作业记录ID查询历史记录列表
     * @param operationRecordId 作业记录ID
     * @return 历史记录列表
     */
    List<LedgerHistory> selectByOperationRecordId(@Param("operationRecordId") String operationRecordId);
    
    /**
     * 根据变更人员ID查询历史记录列表
     * @param changedBy 变更人员ID
     * @return 历史记录列表
     */
    List<LedgerHistory> selectByChangedBy(@Param("changedBy") String changedBy);
    
    /**
     * 分页查询历史记录
     * @param page 分页参数
     * @param organizationId 组织ID
     * @param ledgerId 台账ID
     * @param changeType 变更类型
     * @param changedBy 变更人员ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 分页结果
     */
    IPage<LedgerHistory> selectPageWithConditions(
            Page<LedgerHistory> page,
            @Param("organizationId") String organizationId,
            @Param("ledgerId") String ledgerId,
            @Param("changeType") String changeType,
            @Param("changedBy") String changedBy,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
    
    /**
     * 查询指定时间范围内的历史记录
     * @param organizationId 组织ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 历史记录列表
     */
    List<LedgerHistory> selectByTimeRange(
            @Param("organizationId") String organizationId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
    
    /**
     * 查询台账的最新历史记录
     * @param ledgerId 台账ID
     * @return 最新历史记录
     */
    LedgerHistory selectLatestByLedgerId(@Param("ledgerId") String ledgerId);
    
    /**
     * 查询台账的状态变更历史
     * @param ledgerId 台账ID
     * @return 状态变更历史列表
     */
    List<LedgerHistory> selectStatusChangesByLedgerId(@Param("ledgerId") String ledgerId);
    
    /**
     * 统计各变更类型的历史记录数量
     * @param organizationId 组织ID
     * @return 变更类型统计结果
     */
    List<java.util.Map<String, Object>> countByChangeType(@Param("organizationId") String organizationId);
    
    /**
     * 统计各变更人员的历史记录数量
     * @param organizationId 组织ID
     * @return 变更人员统计结果
     */
    List<java.util.Map<String, Object>> countByChangedBy(@Param("organizationId") String organizationId);
    
    /**
     * 批量插入历史记录
     * @param historyList 历史记录列表
     * @return 插入数量
     */
    int batchInsert(@Param("historyList") List<LedgerHistory> historyList);
}