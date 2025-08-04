package com.blindplate.service.repository;

import com.blindplate.service.entity.InspectionStandardResult;
import java.util.List;

/**
 * 验收标准检查结果Repository接口
 */
public interface InspectionStandardResultRepository {
    
    /**
     * 插入验收标准检查结果
     */
    void insert(InspectionStandardResult inspectionStandardResult);
    
    /**
     * 批量插入验收标准检查结果
     */
    void batchInsert(List<InspectionStandardResult> inspectionStandardResults);
    
    /**
     * 根据ID查询验收标准检查结果
     */
    InspectionStandardResult selectById(String id);
    
    /**
     * 更新验收标准检查结果
     */
    void updateById(InspectionStandardResult inspectionStandardResult);
    
    /**
     * 根据ID删除验收标准检查结果
     */
    void deleteById(String id);
    
    /**
     * 根据验收记录ID查询检查结果列表
     */
    List<InspectionStandardResult> findByInspectionRecordId(String inspectionRecordId);
    
    /**
     * 根据验收记录ID删除检查结果
     */
    void deleteByInspectionRecordId(String inspectionRecordId);
    
    /**
     * 根据验收标准ID查询检查结果列表
     */
    List<InspectionStandardResult> findByInspectionStandardId(String inspectionStandardId);
    
    /**
     * 根据检查结果查询检查结果列表
     */
    List<InspectionStandardResult> findByCheckResult(String checkResult);
    
    /**
     * 根据检查人查询检查结果列表
     */
    List<InspectionStandardResult> findByCheckedBy(String checkedBy);
    
    /**
     * 查询所有验收标准检查结果
     */
    List<InspectionStandardResult> selectList();
}