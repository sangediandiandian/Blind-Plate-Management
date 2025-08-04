package com.blindplate.service.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blindplate.service.dto.*;

import java.util.List;

/**
 * 台账管理服务接口
 * 处理法兰副点位台账和盲板台账的管理功能
 */
public interface LedgerService {
    
    // ==================== 法兰副点位管理 ====================
    
    /**
     * 分页查询法兰副点位
     * @param request 查询请求
     * @return 分页结果
     */
    IPage<FlangePointDTO> getFlangePoints(LedgerQueryRequest request);
    
    /**
     * 根据ID获取法兰副点位详情
     * @param id 法兰副点位ID
     * @return 法兰副点位详情
     */
    FlangePointDTO getFlangePointById(String id);
    
    /**
     * 创建法兰副点位
     * @param flangePointDTO 法兰副点位信息
     * @return 创建的法兰副点位
     */
    FlangePointDTO createFlangePoint(FlangePointDTO flangePointDTO);
    
    /**
     * 更新法兰副点位
     * @param id 法兰副点位ID
     * @param flangePointDTO 更新的法兰副点位信息
     * @return 更新后的法兰副点位
     */
    FlangePointDTO updateFlangePoint(String id, FlangePointDTO flangePointDTO);
    
    /**
     * 删除法兰副点位
     * @param id 法兰副点位ID
     */
    void deleteFlangePoint(String id);
    
    /**
     * 批量删除法兰副点位
     * @param ids 法兰副点位ID列表
     */
    void batchDeleteFlangePoints(List<String> ids);
    
    /**
     * 根据流程图ID获取法兰副点位列表
     * @param diagramId 流程图ID
     * @return 法兰副点位列表
     */
    List<FlangePointDTO> getFlangePointsByDiagramId(String diagramId);
    
    /**
     * 根据管线编号获取法兰副点位列表
     * @param pipelineNo 管线编号
     * @return 法兰副点位列表
     */
    List<FlangePointDTO> getFlangePointsByPipelineNo(String pipelineNo);
    
    // ==================== 盲板台账管理 ====================
    
    /**
     * 分页查询盲板台账
     * @param request 查询请求
     * @return 分页结果
     */
    IPage<BlindPlateLedgerDTO> getBlindPlateLedgers(LedgerQueryRequest request);
    
    /**
     * 根据ID获取盲板台账详情
     * @param id 盲板台账ID
     * @return 盲板台账详情
     */
    BlindPlateLedgerDTO getBlindPlateLedgerById(String id);
    
    /**
     * 创建盲板台账
     * @param ledgerDTO 盲板台账信息
     * @return 创建的盲板台账
     */
    BlindPlateLedgerDTO createBlindPlateLedger(BlindPlateLedgerDTO ledgerDTO);
    
    /**
     * 更新盲板台账
     * @param id 盲板台账ID
     * @param ledgerDTO 更新的盲板台账信息
     * @return 更新后的盲板台账
     */
    BlindPlateLedgerDTO updateBlindPlateLedger(String id, BlindPlateLedgerDTO ledgerDTO);
    
    /**
     * 删除盲板台账
     * @param id 盲板台账ID
     */
    void deleteBlindPlateLedger(String id);
    
    /**
     * 更新盲板台账状态
     * @param id 盲板台账ID
     * @param operationStatus 操作状态
     * @param operatorId 操作人ID
     */
    void updateBlindPlateLedgerStatus(String id, String operationStatus, String operatorId);
    
    /**
     * 根据工作包ID获取盲板台账列表
     * @param workPackageId 工作包ID
     * @return 盲板台账列表
     */
    List<BlindPlateLedgerDTO> getBlindPlateLedgersByWorkPackageId(String workPackageId);
    
    /**
     * 根据法兰副点位ID获取盲板台账列表
     * @param flangePointId 法兰副点位ID
     * @return 盲板台账列表
     */
    List<BlindPlateLedgerDTO> getBlindPlateLedgersByFlangePointId(String flangePointId);
    
    /**
     * 根据二维码获取盲板台账
     * @param qrCode 二维码
     * @return 盲板台账
     */
    BlindPlateLedgerDTO getBlindPlateLedgerByQrCode(String qrCode);
    
    // ==================== Excel导入导出功能 ====================
    
    /**
     * 导入法兰副点位Excel数据
     * @param request 导入请求
     * @return 导入结果
     */
    LedgerImportResult importFlangePoints(LedgerImportRequest request);
    
    /**
     * 导入盲板台账Excel数据
     * @param request 导入请求
     * @return 导入结果
     */
    LedgerImportResult importBlindPlateLedgers(LedgerImportRequest request);
    
    /**
     * 导出法兰副点位Excel数据
     * @param request 查询条件
     * @return Excel文件字节数组
     */
    byte[] exportFlangePoints(LedgerQueryRequest request);
    
    /**
     * 导出盲板台账Excel数据
     * @param request 查询条件
     * @return Excel文件字节数组
     */
    byte[] exportBlindPlateLedgers(LedgerQueryRequest request);
    
    /**
     * 获取法兰副点位Excel模板
     * @return Excel模板文件字节数组
     */
    byte[] getFlangePointTemplate();
    
    /**
     * 获取盲板台账Excel模板
     * @return Excel模板文件字节数组
     */
    byte[] getBlindPlateLedgerTemplate();
    
    // ==================== 批量操作功能 ====================
    
    /**
     * 批量操作法兰副点位
     * @param request 批量操作请求
     * @return 操作结果
     */
    Boolean batchOperateFlangePoints(LedgerBatchOperationRequest request);
    
    /**
     * 批量操作盲板台账
     * @param request 批量操作请求
     * @return 操作结果
     */
    Boolean batchOperateBlindPlateLedgers(LedgerBatchOperationRequest request);
    
    /**
     * 批量更新盲板台账状态
     * @param ledgerIds 台账ID列表
     * @param operationStatus 操作状态
     * @param operatorId 操作人ID
     * @return 更新数量
     */
    Integer batchUpdateBlindPlateLedgerStatus(List<String> ledgerIds, String operationStatus, String operatorId);
    
    // ==================== 统计和查询功能 ====================
    
    /**
     * 获取待验收的盲板台账列表
     * @param organizationId 组织ID
     * @param acceptancePerson 验收人员
     * @return 待验收台账列表
     */
    List<BlindPlateLedgerDTO> getPendingAcceptanceLedgers(String organizationId, String acceptancePerson);
    
    /**
     * 获取超期未完成的盲板台账列表
     * @param organizationId 组织ID
     * @return 超期台账列表
     */
    List<BlindPlateLedgerDTO> getOverdueLedgers(String organizationId);
    
    /**
     * 统计各操作状态的台账数量
     * @param organizationId 组织ID
     * @return 状态统计结果
     */
    List<java.util.Map<String, Object>> countLedgersByOperationStatus(String organizationId);
    
    /**
     * 统计各验收状态的台账数量
     * @param organizationId 组织ID
     * @return 验收状态统计结果
     */
    List<java.util.Map<String, Object>> countLedgersByAcceptanceStatus(String organizationId);
    
    // ==================== 动态更新和历史追踪功能 ====================
    
    /**
     * 实时更新盲板台账状态（带历史记录）
     * @param ledgerId 台账ID
     * @param operationStatus 操作状态
     * @param operatorId 操作人ID
     * @param operationRecordId 关联的作业记录ID
     * @param changeReason 变更原因
     */
    void updateLedgerStatusWithHistory(String ledgerId, String operationStatus, String operatorId, 
                                     String operationRecordId, String changeReason);
    
    /**
     * 批量实时更新盲板台账状态（带历史记录）
     * @param ledgerIds 台账ID列表
     * @param operationStatus 操作状态
     * @param operatorId 操作人ID
     * @param operationRecordId 关联的作业记录ID
     * @param changeReason 变更原因
     * @return 更新数量
     */
    Integer batchUpdateLedgerStatusWithHistory(List<String> ledgerIds, String operationStatus, 
                                             String operatorId, String operationRecordId, String changeReason);
    
    /**
     * 根据作业记录自动更新台账状态
     * @param operationRecordDTO 作业记录信息
     */
    void autoUpdateLedgerByOperationRecord(OperationRecordDTO operationRecordDTO);
    
    /**
     * 获取台账历史记录
     * @param ledgerId 台账ID
     * @return 历史记录列表
     */
    List<LedgerHistoryDTO> getLedgerHistory(String ledgerId);
    
    /**
     * 分页查询台账历史记录
     * @param request 查询请求
     * @return 分页结果
     */
    IPage<LedgerHistoryDTO> getLedgerHistoryPage(LedgerQueryRequest request);
    
    /**
     * 获取台账状态变更历史
     * @param ledgerId 台账ID
     * @return 状态变更历史列表
     */
    List<LedgerHistoryDTO> getLedgerStatusChangeHistory(String ledgerId);
    
    /**
     * 创建作业记录
     * @param operationRecordDTO 作业记录信息
     * @return 创建的作业记录
     */
    OperationRecordDTO createOperationRecord(OperationRecordDTO operationRecordDTO);
    
    /**
     * 更新作业记录
     * @param id 作业记录ID
     * @param operationRecordDTO 更新的作业记录信息
     * @return 更新后的作业记录
     */
    OperationRecordDTO updateOperationRecord(String id, OperationRecordDTO operationRecordDTO);
    
    /**
     * 根据台账ID获取作业记录列表
     * @param ledgerId 台账ID
     * @return 作业记录列表
     */
    List<OperationRecordDTO> getOperationRecordsByLedgerId(String ledgerId);
    
    /**
     * 分页查询作业记录
     * @param request 查询请求
     * @return 分页结果
     */
    IPage<OperationRecordDTO> getOperationRecordsPage(LedgerQueryRequest request);
    
    /**
     * 完成作业记录并自动更新台账状态
     * @param operationRecordId 作业记录ID
     * @param operationResult 作业结果
     * @param operatorId 操作人ID
     */
    void completeOperationAndUpdateLedger(String operationRecordId, String operationResult, String operatorId);
    
    /**
     * 获取实时台账状态统计
     * @param organizationId 组织ID
     * @return 实时统计结果
     */
    java.util.Map<String, Object> getRealTimeLedgerStatistics(String organizationId);
    
    /**
     * 获取台账变更趋势数据
     * @param organizationId 组织ID
     * @param days 统计天数
     * @return 趋势数据
     */
    List<java.util.Map<String, Object>> getLedgerChangeTrend(String organizationId, Integer days);
}