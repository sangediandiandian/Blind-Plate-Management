package com.blindplate.service.repository;

import com.blindplate.service.entity.InspectionRecord;
import java.util.List;

/**
 * 现场验收记录Repository接口
 */
public interface InspectionRecordRepository {
    
    /**
     * 插入验收记录
     */
    void insert(InspectionRecord inspectionRecord);
    
    /**
     * 批量插入验收记录
     */
    void batchInsert(List<InspectionRecord> inspectionRecords);
    
    /**
     * 根据ID查询验收记录
     */
    InspectionRecord selectById(String id);
    
    /**
     * 更新验收记录
     */
    void updateById(InspectionRecord inspectionRecord);
    
    /**
     * 根据ID删除验收记录
     */
    void deleteById(String id);
    
    /**
     * 根据盲板计划ID查询验收记录
     */
    List<InspectionRecord> findByBlindPlatePlanId(String blindPlatePlanId);
    
    /**
     * 根据工作包ID查询验收记录
     */
    List<InspectionRecord> findByWorkPackageId(String workPackageId);
    
    /**
     * 根据验收人员ID查询验收记录
     */
    List<InspectionRecord> findByInspectorUserId(String inspectorUserId);
    
    /**
     * 根据验收节点ID查询验收记录
     */
    List<InspectionRecord> findByInspectionNodeId(String inspectionNodeId);
    
    /**
     * 根据验收类型查询验收记录
     */
    List<InspectionRecord> findByInspectionType(String inspectionType);
    
    /**
     * 根据验收结果查询验收记录
     */
    List<InspectionRecord> findByInspectionResult(String inspectionResult);
    
    /**
     * 根据状态查询验收记录
     */
    List<InspectionRecord> findByStatus(String status);
    
    /**
     * 根据二维码查询验收记录
     */
    InspectionRecord findByQrCode(String qrCode);
    
    /**
     * 检查是否存在指定条件的验收记录
     */
    boolean existsByBlindPlatePlanIdAndInspectionType(String blindPlatePlanId, String inspectionType);
    
    /**
     * 查询所有验收记录
     */
    List<InspectionRecord> selectList();
}