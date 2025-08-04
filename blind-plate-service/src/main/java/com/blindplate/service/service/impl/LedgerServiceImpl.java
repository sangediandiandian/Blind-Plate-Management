package com.blindplate.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blindplate.common.exception.BusinessException;
import com.blindplate.service.dto.*;
import com.blindplate.service.entity.BlindPlateLedger;
import com.blindplate.service.entity.FlangePoint;
import com.blindplate.service.entity.OperationRecord;
import com.blindplate.service.entity.LedgerHistory;
import com.blindplate.service.repository.BlindPlateLedgerRepository;
import com.blindplate.service.repository.FlangePointRepository;
import com.blindplate.service.repository.OperationRecordRepository;
import com.blindplate.service.repository.LedgerHistoryRepository;
import com.blindplate.service.service.LedgerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.Objects;

/**
 * 台账管理服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LedgerServiceImpl implements LedgerService {
    
    private final FlangePointRepository flangePointRepository;
    private final BlindPlateLedgerRepository blindPlateLedgerRepository;
    private final OperationRecordRepository operationRecordRepository;
    private final LedgerHistoryRepository ledgerHistoryRepository;
    
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    // ==================== 法兰副点位管理 ====================
    
    @Override
    public IPage<FlangePointDTO> getFlangePoints(LedgerQueryRequest request) {
        Page<FlangePoint> page = new Page<>(request.getPageNum(), request.getPageSize());
        
        IPage<FlangePoint> result = flangePointRepository.selectPageWithConditions(
                page, 
                request.getOrganizationId(),
                request.getUnitName(),
                request.getSystemName(),
                request.getFlangeNo()
        );
        
        return result.convert(this::convertToFlangePointDTO);
    }
    
    @Override
    public FlangePointDTO getFlangePointById(String id) {
        FlangePoint flangePoint = flangePointRepository.selectById(id);
        if (flangePoint == null) {
            throw new BusinessException("法兰副点位不存在");
        }
        return convertToFlangePointDTO(flangePoint);
    }
    
    @Override
    @Transactional
    public FlangePointDTO createFlangePoint(FlangePointDTO flangePointDTO) {
        // 检查法兰副编号唯一性
        if (StringUtils.hasText(flangePointDTO.getFlangeNo())) {
            FlangePoint existing = flangePointRepository.selectByFlangeNo(
                    flangePointDTO.getFlangeNo(), 
                    flangePointDTO.getOrganizationId()
            );
            if (existing != null) {
                throw new BusinessException("法兰副编号已存在: " + flangePointDTO.getFlangeNo());
            }
        }
        
        FlangePoint flangePoint = new FlangePoint();
        BeanUtils.copyProperties(flangePointDTO, flangePoint);
        flangePoint.setId(UUID.randomUUID().toString());
        flangePoint.setStatus(1);
        flangePoint.setCreatedAt(LocalDateTime.now());
        flangePoint.setUpdatedAt(LocalDateTime.now());
        
        flangePointRepository.insert(flangePoint);
        return convertToFlangePointDTO(flangePoint);
    }
    
    @Override
    @Transactional
    public FlangePointDTO updateFlangePoint(String id, FlangePointDTO flangePointDTO) {
        FlangePoint existing = flangePointRepository.selectById(id);
        if (existing == null) {
            throw new BusinessException("法兰副点位不存在");
        }
        
        // 检查法兰副编号唯一性（排除自己）
        if (StringUtils.hasText(flangePointDTO.getFlangeNo()) && 
            !flangePointDTO.getFlangeNo().equals(existing.getFlangeNo())) {
            FlangePoint duplicate = flangePointRepository.selectByFlangeNo(
                    flangePointDTO.getFlangeNo(), 
                    flangePointDTO.getOrganizationId()
            );
            if (duplicate != null) {
                throw new BusinessException("法兰副编号已存在: " + flangePointDTO.getFlangeNo());
            }
        }
        
        BeanUtils.copyProperties(flangePointDTO, existing, "id", "createdAt", "createdBy");
        existing.setUpdatedAt(LocalDateTime.now());
        
        flangePointRepository.updateById(existing);
        return convertToFlangePointDTO(existing);
    }
    
    @Override
    @Transactional
    public void deleteFlangePoint(String id) {
        FlangePoint flangePoint = flangePointRepository.selectById(id);
        if (flangePoint == null) {
            throw new BusinessException("法兰副点位不存在");
        }
        
        // 检查是否有关联的盲板台账
        List<BlindPlateLedger> relatedLedgers = blindPlateLedgerRepository.selectByFlangePointId(id);
        if (!relatedLedgers.isEmpty()) {
            throw new BusinessException("该法兰副点位存在关联的盲板台账，无法删除");
        }
        
        flangePointRepository.deleteById(id);
    }
    
    @Override
    @Transactional
    public void batchDeleteFlangePoints(List<String> ids) {
        for (String id : ids) {
            deleteFlangePoint(id);
        }
    }
    
    @Override
    public List<FlangePointDTO> getFlangePointsByDiagramId(String diagramId) {
        List<FlangePoint> flangePoints = flangePointRepository.selectByDiagramId(diagramId);
        return flangePoints.stream()
                .map(this::convertToFlangePointDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<FlangePointDTO> getFlangePointsByPipelineNo(String pipelineNo) {
        List<FlangePoint> flangePoints = flangePointRepository.selectByPipelineNo(pipelineNo);
        return flangePoints.stream()
                .map(this::convertToFlangePointDTO)
                .collect(Collectors.toList());
    }
    
    // ==================== 盲板台账管理 ====================
    
    @Override
    public IPage<BlindPlateLedgerDTO> getBlindPlateLedgers(LedgerQueryRequest request) {
        Page<BlindPlateLedger> page = new Page<>(request.getPageNum(), request.getPageSize());
        
        IPage<BlindPlateLedger> result = blindPlateLedgerRepository.selectPageWithConditions(
                page,
                request.getOrganizationId(),
                request.getLedgerType(),
                request.getOperationStatus(),
                request.getAcceptanceStatus(),
                request.getWorkPackageId()
        );
        
        return result.convert(this::convertToBlindPlateLedgerDTO);
    }
    
    @Override
    public BlindPlateLedgerDTO getBlindPlateLedgerById(String id) {
        BlindPlateLedger ledger = blindPlateLedgerRepository.selectById(id);
        if (ledger == null) {
            throw new BusinessException("盲板台账不存在");
        }
        return convertToBlindPlateLedgerDTO(ledger);
    }
    
    @Override
    @Transactional
    public BlindPlateLedgerDTO createBlindPlateLedger(BlindPlateLedgerDTO ledgerDTO) {
        // 检查台账编号唯一性
        if (StringUtils.hasText(ledgerDTO.getLedgerNo())) {
            BlindPlateLedger existing = blindPlateLedgerRepository.selectByLedgerNo(
                    ledgerDTO.getLedgerNo(),
                    ledgerDTO.getOrganizationId()
            );
            if (existing != null) {
                throw new BusinessException("台账编号已存在: " + ledgerDTO.getLedgerNo());
            }
        }
        
        BlindPlateLedger ledger = new BlindPlateLedger();
        BeanUtils.copyProperties(ledgerDTO, ledger);
        ledger.setId(UUID.randomUUID().toString());
        ledger.setStatus(1);
        ledger.setCreatedAt(LocalDateTime.now());
        ledger.setUpdatedAt(LocalDateTime.now());
        
        blindPlateLedgerRepository.insert(ledger);
        return convertToBlindPlateLedgerDTO(ledger);
    }
    
    @Override
    @Transactional
    public BlindPlateLedgerDTO updateBlindPlateLedger(String id, BlindPlateLedgerDTO ledgerDTO) {
        BlindPlateLedger existing = blindPlateLedgerRepository.selectById(id);
        if (existing == null) {
            throw new BusinessException("盲板台账不存在");
        }
        
        // 检查台账编号唯一性（排除自己）
        if (StringUtils.hasText(ledgerDTO.getLedgerNo()) && 
            !ledgerDTO.getLedgerNo().equals(existing.getLedgerNo())) {
            BlindPlateLedger duplicate = blindPlateLedgerRepository.selectByLedgerNo(
                    ledgerDTO.getLedgerNo(),
                    ledgerDTO.getOrganizationId()
            );
            if (duplicate != null) {
                throw new BusinessException("台账编号已存在: " + ledgerDTO.getLedgerNo());
            }
        }
        
        BeanUtils.copyProperties(ledgerDTO, existing, "id", "createdAt", "createdBy");
        existing.setUpdatedAt(LocalDateTime.now());
        
        blindPlateLedgerRepository.updateById(existing);
        return convertToBlindPlateLedgerDTO(existing);
    }
    
    @Override
    @Transactional
    public void deleteBlindPlateLedger(String id) {
        BlindPlateLedger ledger = blindPlateLedgerRepository.selectById(id);
        if (ledger == null) {
            throw new BusinessException("盲板台账不存在");
        }
        
        blindPlateLedgerRepository.deleteById(id);
    }
    
    @Override
    @Transactional
    public void updateBlindPlateLedgerStatus(String id, String operationStatus, String operatorId) {
        BlindPlateLedger ledger = blindPlateLedgerRepository.selectById(id);
        if (ledger == null) {
            throw new BusinessException("盲板台账不存在");
        }
        
        ledger.setOperationStatus(operationStatus);
        ledger.setUpdatedBy(operatorId);
        ledger.setUpdatedAt(LocalDateTime.now());
        
        // 根据状态更新相关时间字段
        if ("已安装".equals(operationStatus)) {
            ledger.setInstallTime(LocalDateTime.now());
            ledger.setInstallPerson(operatorId);
        } else if ("已拆除".equals(operationStatus)) {
            ledger.setRemoveTime(LocalDateTime.now());
            ledger.setRemovePerson(operatorId);
        }
        
        blindPlateLedgerRepository.updateById(ledger);
    }
    
    @Override
    public List<BlindPlateLedgerDTO> getBlindPlateLedgersByWorkPackageId(String workPackageId) {
        List<BlindPlateLedger> ledgers = blindPlateLedgerRepository.selectByWorkPackageId(workPackageId);
        return ledgers.stream()
                .map(this::convertToBlindPlateLedgerDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<BlindPlateLedgerDTO> getBlindPlateLedgersByFlangePointId(String flangePointId) {
        List<BlindPlateLedger> ledgers = blindPlateLedgerRepository.selectByFlangePointId(flangePointId);
        return ledgers.stream()
                .map(this::convertToBlindPlateLedgerDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public BlindPlateLedgerDTO getBlindPlateLedgerByQrCode(String qrCode) {
        BlindPlateLedger ledger = blindPlateLedgerRepository.selectByQrCode(qrCode);
        if (ledger == null) {
            throw new BusinessException("未找到对应的盲板台账");
        }
        return convertToBlindPlateLedgerDTO(ledger);
    }
    
    // ==================== Excel导入导出功能 ====================
    
    @Override
    @Transactional
    public LedgerImportResult importFlangePoints(LedgerImportRequest request) {
        LedgerImportResult result = new LedgerImportResult();
        result.setSuccess(true);
        result.setTotalCount(0);
        result.setSuccessCount(0);
        result.setFailureCount(0);
        result.setSkipCount(0);
        result.setErrorMessages(new ArrayList<>());
        result.setDetailErrors(new ArrayList<>());
        
        // TODO: 实现Excel导入功能
        log.info("Excel导入功能待实现");
        
        return result;
    }
    
    @Override
    @Transactional
    public LedgerImportResult importBlindPlateLedgers(LedgerImportRequest request) {
        LedgerImportResult result = new LedgerImportResult();
        result.setSuccess(true);
        result.setTotalCount(0);
        result.setSuccessCount(0);
        result.setFailureCount(0);
        result.setSkipCount(0);
        result.setErrorMessages(new ArrayList<>());
        result.setDetailErrors(new ArrayList<>());
        
        // TODO: 实现盲板台账导入逻辑
        log.info("盲板台账Excel导入功能待实现");
        
        return result;
    }
    
    @Override
    public byte[] exportFlangePoints(LedgerQueryRequest request) {
        try {
            // 简化实现，返回基本的Excel内容
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("法兰副点位台账");
            
            // 创建标题行
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                "法兰副编号", "法兰副名称", "装置名称", "系统名称", "管线编号", "管线名称"
            };
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }
            
            // 转换为字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();
            
            return outputStream.toByteArray();
        } catch (IOException e) {
            log.error("导出法兰副点位失败", e);
            throw new BusinessException("导出失败: " + e.getMessage());
        }
    }
    
    @Override
    public byte[] exportBlindPlateLedgers(LedgerQueryRequest request) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("盲板台账");
            
            // 创建标题行
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("台账编号");
            headerRow.createCell(1).setCellValue("台账类型");
            headerRow.createCell(2).setCellValue("操作状态");
            headerRow.createCell(3).setCellValue("验收状态");
            
            workbook.write(outputStream);
            workbook.close();
            
            return outputStream.toByteArray();
        } catch (IOException e) {
            log.error("导出盲板台账失败", e);
            throw new BusinessException("导出失败: " + e.getMessage());
        }
    }
    
    @Override
    public byte[] getFlangePointTemplate() {
        try {
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("法兰副点位模板");
            
            // 创建标题行
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                "法兰副编号*", "法兰副名称*", "装置名称", "系统名称", "管线编号", "管线名称"
            };
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();
            
            return outputStream.toByteArray();
        } catch (IOException e) {
            log.error("生成法兰副点位模板失败", e);
            throw new BusinessException("生成模板失败: " + e.getMessage());
        }
    }
    
    @Override
    public byte[] getBlindPlateLedgerTemplate() {
        try {
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("盲板台账模板");
            
            // 创建标题行
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                "台账编号*", "法兰副编号*", "台账类型*", "操作类型*", "计划开始时间", "计划结束时间", "备注"
            };
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();
            
            return outputStream.toByteArray();
        } catch (IOException e) {
            log.error("生成盲板台账模板失败", e);
            throw new BusinessException("生成模板失败: " + e.getMessage());
        }
    }
    
    // ==================== 批量操作功能 ====================
    
    @Override
    @Transactional
    public Boolean batchOperateFlangePoints(LedgerBatchOperationRequest request) {
        try {
            switch (request.getOperationType()) {
                case "delete":
                    batchDeleteFlangePoints(request.getTargetIds());
                    break;
                case "update_status":
                    // 批量更新状态
                    for (String id : request.getTargetIds()) {
                        FlangePoint flangePoint = flangePointRepository.selectById(id);
                        if (flangePoint != null) {
                            flangePoint.setStatus(Integer.valueOf(request.getNewStatus()));
                            flangePoint.setUpdatedBy(request.getOperatorId());
                            flangePoint.setUpdatedAt(LocalDateTime.now());
                            flangePointRepository.updateById(flangePoint);
                        }
                    }
                    break;
                default:
                    throw new BusinessException("不支持的操作类型: " + request.getOperationType());
            }
            return true;
        } catch (Exception e) {
            log.error("批量操作法兰副点位失败", e);
            throw new BusinessException("批量操作失败: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public Boolean batchOperateBlindPlateLedgers(LedgerBatchOperationRequest request) {
        try {
            switch (request.getOperationType()) {
                case "delete":
                    for (String id : request.getTargetIds()) {
                        deleteBlindPlateLedger(id);
                    }
                    break;
                case "update_status":
                    batchUpdateBlindPlateLedgerStatus(request.getTargetIds(), request.getNewStatus(), request.getOperatorId());
                    break;
                default:
                    throw new BusinessException("不支持的操作类型: " + request.getOperationType());
            }
            return true;
        } catch (Exception e) {
            log.error("批量操作盲板台账失败", e);
            throw new BusinessException("批量操作失败: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public Integer batchUpdateBlindPlateLedgerStatus(List<String> ledgerIds, String operationStatus, String operatorId) {
        return blindPlateLedgerRepository.batchUpdateOperationStatus(ledgerIds, operationStatus, operatorId);
    }
    
    // ==================== 统计和查询功能 ====================
    
    @Override
    public List<BlindPlateLedgerDTO> getPendingAcceptanceLedgers(String organizationId, String acceptancePerson) {
        List<BlindPlateLedger> ledgers = blindPlateLedgerRepository.selectPendingAcceptance(organizationId, acceptancePerson);
        return ledgers.stream()
                .map(this::convertToBlindPlateLedgerDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<BlindPlateLedgerDTO> getOverdueLedgers(String organizationId) {
        List<BlindPlateLedger> ledgers = blindPlateLedgerRepository.selectOverdueLedgers(organizationId, LocalDateTime.now());
        return ledgers.stream()
                .map(this::convertToBlindPlateLedgerDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Map<String, Object>> countLedgersByOperationStatus(String organizationId) {
        return blindPlateLedgerRepository.countByOperationStatus(organizationId);
    }
    
    @Override
    public List<Map<String, Object>> countLedgersByAcceptanceStatus(String organizationId) {
        return blindPlateLedgerRepository.countByAcceptanceStatus(organizationId);
    }
    
    // ==================== 私有辅助方法 ====================
    
    private FlangePointDTO convertToFlangePointDTO(FlangePoint flangePoint) {
        FlangePointDTO dto = new FlangePointDTO();
        BeanUtils.copyProperties(flangePoint, dto);
        return dto;
    }
    
    private BlindPlateLedgerDTO convertToBlindPlateLedgerDTO(BlindPlateLedger ledger) {
        BlindPlateLedgerDTO dto = new BlindPlateLedgerDTO();
        BeanUtils.copyProperties(ledger, dto);
        
        // 加载关联的法兰副点位信息
        if (StringUtils.hasText(ledger.getFlangePointId())) {
            FlangePoint flangePoint = flangePointRepository.selectById(ledger.getFlangePointId());
            if (flangePoint != null) {
                dto.setFlangePoint(convertToFlangePointDTO(flangePoint));
            }
        }
        
        return dto;
    }
    
    // ==================== 动态更新和历史追踪功能实现 ====================
    
    @Override
    @Transactional
    public void updateLedgerStatusWithHistory(String ledgerId, String operationStatus, String operatorId, 
                                            String operationRecordId, String changeReason) {
        BlindPlateLedger ledger = blindPlateLedgerRepository.selectById(ledgerId);
        if (ledger == null) {
            throw new BusinessException("盲板台账不存在");
        }
        
        String oldStatus = ledger.getOperationStatus();
        String oldAcceptanceStatus = ledger.getAcceptanceStatus();
        
        // 更新台账状态
        ledger.setOperationStatus(operationStatus);
        ledger.setUpdatedBy(operatorId);
        ledger.setUpdatedAt(LocalDateTime.now());
        
        // 根据状态更新相关时间字段
        if ("已安装".equals(operationStatus)) {
            ledger.setInstallTime(LocalDateTime.now());
            ledger.setInstallPerson(operatorId);
            ledger.setAcceptanceStatus("待验收");
        } else if ("已拆除".equals(operationStatus)) {
            ledger.setRemoveTime(LocalDateTime.now());
            ledger.setRemovePerson(operatorId);
            ledger.setAcceptanceStatus("待验收");
        }
        
        blindPlateLedgerRepository.updateById(ledger);
        
        // 创建历史记录
        createLedgerHistory(ledgerId, operationRecordId, "状态变更", "operation_status", 
                          oldStatus, operationStatus, changeReason, operatorId, "系统自动");
        
        // 如果验收状态也发生变化，记录验收状态变更
        if (!Objects.equals(oldAcceptanceStatus, ledger.getAcceptanceStatus())) {
            createLedgerHistory(ledgerId, operationRecordId, "状态变更", "acceptance_status", 
                              oldAcceptanceStatus, ledger.getAcceptanceStatus(), 
                              "操作状态变更自动更新", operatorId, "系统自动");
        }
        
        log.info("台账状态更新完成: ledgerId={}, oldStatus={}, newStatus={}, operator={}", 
                ledgerId, oldStatus, operationStatus, operatorId);
    }
    
    @Override
    @Transactional
    public Integer batchUpdateLedgerStatusWithHistory(List<String> ledgerIds, String operationStatus, 
                                                    String operatorId, String operationRecordId, String changeReason) {
        int updateCount = 0;
        for (String ledgerId : ledgerIds) {
            try {
                updateLedgerStatusWithHistory(ledgerId, operationStatus, operatorId, operationRecordId, changeReason);
                updateCount++;
            } catch (Exception e) {
                log.error("批量更新台账状态失败: ledgerId={}, error={}", ledgerId, e.getMessage());
            }
        }
        return updateCount;
    }
    
    @Override
    @Transactional
    public void autoUpdateLedgerByOperationRecord(OperationRecordDTO operationRecordDTO) {
        if (!StringUtils.hasText(operationRecordDTO.getLedgerId())) {
            return;
        }
        
        String newStatus = determineStatusByOperationRecord(operationRecordDTO);
        if (StringUtils.hasText(newStatus)) {
            updateLedgerStatusWithHistory(
                operationRecordDTO.getLedgerId(),
                newStatus,
                operationRecordDTO.getOperatorId(),
                operationRecordDTO.getId(),
                "作业记录自动更新"
            );
        }
    }
    
    @Override
    public List<LedgerHistoryDTO> getLedgerHistory(String ledgerId) {
        List<LedgerHistory> historyList = ledgerHistoryRepository.selectByLedgerId(ledgerId);
        return historyList.stream()
                .map(this::convertToLedgerHistoryDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public IPage<LedgerHistoryDTO> getLedgerHistoryPage(LedgerQueryRequest request) {
        Page<LedgerHistory> page = new Page<>(request.getPageNum(), request.getPageSize());
        
        IPage<LedgerHistory> result = ledgerHistoryRepository.selectPageWithConditions(
                page,
                request.getOrganizationId(),
                request.getLedgerId(),
                request.getChangeType(),
                request.getChangedBy(),
                request.getStartTime(),
                request.getEndTime()
        );
        
        return result.convert(this::convertToLedgerHistoryDTO);
    }
    
    @Override
    public List<LedgerHistoryDTO> getLedgerStatusChangeHistory(String ledgerId) {
        List<LedgerHistory> historyList = ledgerHistoryRepository.selectStatusChangesByLedgerId(ledgerId);
        return historyList.stream()
                .map(this::convertToLedgerHistoryDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public OperationRecordDTO createOperationRecord(OperationRecordDTO operationRecordDTO) {
        OperationRecord record = new OperationRecord();
        BeanUtils.copyProperties(operationRecordDTO, record);
        record.setId(UUID.randomUUID().toString());
        record.setStatus(1);
        record.setCreatedAt(LocalDateTime.now());
        record.setUpdatedAt(LocalDateTime.now());
        
        // 处理照片URL列表
        if (operationRecordDTO.getPhotoUrls() != null && !operationRecordDTO.getPhotoUrls().isEmpty()) {
            try {
                ObjectMapper objectMapper = new ObjectMapper();
                record.setPhotoUrls(objectMapper.writeValueAsString(operationRecordDTO.getPhotoUrls()));
            } catch (Exception e) {
                log.error("序列化照片URL列表失败", e);
            }
        }
        
        operationRecordRepository.insert(record);
        
        // 自动更新关联的台账状态
        autoUpdateLedgerByOperationRecord(operationRecordDTO);
        
        return convertToOperationRecordDTO(record);
    }
    
    @Override
    @Transactional
    public OperationRecordDTO updateOperationRecord(String id, OperationRecordDTO operationRecordDTO) {
        OperationRecord existing = operationRecordRepository.selectById(id);
        if (existing == null) {
            throw new BusinessException("作业记录不存在");
        }
        
        BeanUtils.copyProperties(operationRecordDTO, existing, "id", "createdAt", "createdBy");
        existing.setUpdatedAt(LocalDateTime.now());
        
        // 处理照片URL列表
        if (operationRecordDTO.getPhotoUrls() != null && !operationRecordDTO.getPhotoUrls().isEmpty()) {
            try {
                ObjectMapper objectMapper = new ObjectMapper();
                existing.setPhotoUrls(objectMapper.writeValueAsString(operationRecordDTO.getPhotoUrls()));
            } catch (Exception e) {
                log.error("序列化照片URL列表失败", e);
            }
        }
        
        operationRecordRepository.updateById(existing);
        
        // 自动更新关联的台账状态
        autoUpdateLedgerByOperationRecord(operationRecordDTO);
        
        return convertToOperationRecordDTO(existing);
    }
    
    @Override
    public List<OperationRecordDTO> getOperationRecordsByLedgerId(String ledgerId) {
        List<OperationRecord> records = operationRecordRepository.selectByLedgerId(ledgerId);
        return records.stream()
                .map(this::convertToOperationRecordDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public IPage<OperationRecordDTO> getOperationRecordsPage(LedgerQueryRequest request) {
        Page<OperationRecord> page = new Page<>(request.getPageNum(), request.getPageSize());
        
        IPage<OperationRecord> result = operationRecordRepository.selectPageWithConditions(
                page,
                request.getOrganizationId(),
                request.getOperationType(),
                request.getOperationStatus(),
                request.getOperatorId(),
                request.getStartTime(),
                request.getEndTime()
        );
        
        return result.convert(this::convertToOperationRecordDTO);
    }
    
    @Override
    @Transactional
    public void completeOperationAndUpdateLedger(String operationRecordId, String operationResult, String operatorId) {
        OperationRecord record = operationRecordRepository.selectById(operationRecordId);
        if (record == null) {
            throw new BusinessException("作业记录不存在");
        }
        
        // 更新作业记录
        record.setOperationStatus("已完成");
        record.setOperationResult(operationResult);
        record.setEndTime(LocalDateTime.now());
        record.setUpdatedBy(operatorId);
        record.setUpdatedAt(LocalDateTime.now());
        
        operationRecordRepository.updateById(record);
        
        // 自动更新台账状态
        OperationRecordDTO recordDTO = convertToOperationRecordDTO(record);
        autoUpdateLedgerByOperationRecord(recordDTO);
    }
    
    @Override
    public Map<String, Object> getRealTimeLedgerStatistics(String organizationId) {
        Map<String, Object> statistics = new HashMap<>();
        
        // 获取各操作状态统计
        List<Map<String, Object>> operationStatusStats = blindPlateLedgerRepository.countByOperationStatus(organizationId);
        statistics.put("operationStatusStats", operationStatusStats);
        
        // 获取各验收状态统计
        List<Map<String, Object>> acceptanceStatusStats = blindPlateLedgerRepository.countByAcceptanceStatus(organizationId);
        statistics.put("acceptanceStatusStats", acceptanceStatusStats);
        
        // 获取今日变更统计
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime todayEnd = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
        List<LedgerHistory> todayChanges = ledgerHistoryRepository.selectByTimeRange(organizationId, todayStart, todayEnd);
        statistics.put("todayChangesCount", todayChanges.size());
        
        // 获取进行中的作业统计
        List<OperationRecord> inProgressRecords = operationRecordRepository.selectInProgressRecords(organizationId);
        statistics.put("inProgressOperationsCount", inProgressRecords.size());
        
        statistics.put("lastUpdateTime", LocalDateTime.now());
        
        return statistics;
    }
    
    @Override
    public List<Map<String, Object>> getLedgerChangeTrend(String organizationId, Integer days) {
        List<Map<String, Object>> trendData = new ArrayList<>();
        
        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = endTime.minusDays(days);
        
        // 按天统计变更数据
        for (int i = 0; i < days; i++) {
            LocalDateTime dayStart = startTime.plusDays(i).withHour(0).withMinute(0).withSecond(0);
            LocalDateTime dayEnd = dayStart.withHour(23).withMinute(59).withSecond(59);
            
            List<LedgerHistory> dayChanges = ledgerHistoryRepository.selectByTimeRange(organizationId, dayStart, dayEnd);
            
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", dayStart.toLocalDate().toString());
            dayData.put("changeCount", dayChanges.size());
            
            // 统计各类型变更数量
            Map<String, Long> changeTypeCount = dayChanges.stream()
                    .collect(Collectors.groupingBy(LedgerHistory::getChangeType, Collectors.counting()));
            dayData.put("changeTypeStats", changeTypeCount);
            
            trendData.add(dayData);
        }
        
        return trendData;
    }
    
    // ==================== 私有辅助方法 ====================
    
    private void createLedgerHistory(String ledgerId, String operationRecordId, String changeType, 
                                   String fieldName, String oldValue, String newValue, 
                                   String changeReason, String changedBy, String changeSource) {
        LedgerHistory history = new LedgerHistory();
        history.setId(UUID.randomUUID().toString());
        history.setLedgerId(ledgerId);
        history.setOperationRecordId(operationRecordId);
        history.setChangeType(changeType);
        history.setFieldName(fieldName);
        history.setOldValue(oldValue);
        history.setNewValue(newValue);
        history.setChangeReason(changeReason);
        history.setChangedBy(changedBy);
        history.setChangeSource(changeSource);
        history.setChangedAt(LocalDateTime.now());
        history.setStatus(1);
        history.setCreatedAt(LocalDateTime.now());
        history.setUpdatedAt(LocalDateTime.now());
        history.setCreatedBy(changedBy);
        
        // 获取台账信息设置组织ID
        BlindPlateLedger ledger = blindPlateLedgerRepository.selectById(ledgerId);
        if (ledger != null) {
            history.setOrganizationId(ledger.getOrganizationId());
        }
        
        ledgerHistoryRepository.insert(history);
    }
    
    private String determineStatusByOperationRecord(OperationRecordDTO operationRecord) {
        if ("已完成".equals(operationRecord.getOperationStatus())) {
            if ("安装".equals(operationRecord.getOperationType())) {
                return "已安装";
            } else if ("拆除".equals(operationRecord.getOperationType())) {
                return "已拆除";
            }
        } else if ("进行中".equals(operationRecord.getOperationStatus())) {
            if ("安装".equals(operationRecord.getOperationType())) {
                return "安装中";
            } else if ("拆除".equals(operationRecord.getOperationType())) {
                return "拆除中";
            }
        }
        return null;
    }
    
    private OperationRecordDTO convertToOperationRecordDTO(OperationRecord record) {
        OperationRecordDTO dto = new OperationRecordDTO();
        BeanUtils.copyProperties(record, dto);
        
        // 处理照片URL列表
        if (StringUtils.hasText(record.getPhotoUrls())) {
            try {
                ObjectMapper objectMapper = new ObjectMapper();
                List<String> photoUrls = objectMapper.readValue(record.getPhotoUrls(), 
                        objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
                dto.setPhotoUrls(photoUrls);
            } catch (Exception e) {
                log.error("反序列化照片URL列表失败", e);
                dto.setPhotoUrls(new ArrayList<>());
            }
        }
        
        // 加载关联的台账信息
        if (StringUtils.hasText(record.getLedgerId())) {
            BlindPlateLedger ledger = blindPlateLedgerRepository.selectById(record.getLedgerId());
            if (ledger != null) {
                dto.setBlindPlateLedger(convertToBlindPlateLedgerDTO(ledger));
            }
        }
        
        return dto;
    }
    
    private LedgerHistoryDTO convertToLedgerHistoryDTO(LedgerHistory history) {
        LedgerHistoryDTO dto = new LedgerHistoryDTO();
        BeanUtils.copyProperties(history, dto);
        
        // 加载关联的台账信息
        if (StringUtils.hasText(history.getLedgerId())) {
            BlindPlateLedger ledger = blindPlateLedgerRepository.selectById(history.getLedgerId());
            if (ledger != null) {
                dto.setBlindPlateLedger(convertToBlindPlateLedgerDTO(ledger));
            }
        }
        
        // 加载关联的作业记录信息
        if (StringUtils.hasText(history.getOperationRecordId())) {
            OperationRecord record = operationRecordRepository.selectById(history.getOperationRecordId());
            if (record != null) {
                dto.setOperationRecord(convertToOperationRecordDTO(record));
            }
        }
        
        return dto;
    }

}