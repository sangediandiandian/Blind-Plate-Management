package com.blindplate.service.service;

import com.blindplate.service.dto.LedgerHistoryDTO;
import com.blindplate.service.dto.OperationRecordDTO;
import com.blindplate.service.entity.BlindPlateLedger;
import com.blindplate.service.entity.LedgerHistory;
import com.blindplate.service.entity.OperationRecord;
import com.blindplate.service.repository.BlindPlateLedgerRepository;
import com.blindplate.service.repository.LedgerHistoryRepository;
import com.blindplate.service.repository.OperationRecordRepository;
import com.blindplate.service.service.impl.LedgerServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 台账动态更新服务单元测试
 */
@ExtendWith(MockitoExtension.class)
public class LedgerDynamicUpdateServiceTest {

    @Mock
    private BlindPlateLedgerRepository blindPlateLedgerRepository;

    @Mock
    private OperationRecordRepository operationRecordRepository;

    @Mock
    private LedgerHistoryRepository ledgerHistoryRepository;

    @InjectMocks
    private LedgerServiceImpl ledgerService;

    private String testLedgerId;
    private String testOperatorId;
    private BlindPlateLedger testLedger;

    @BeforeEach
    void setUp() {
        testLedgerId = UUID.randomUUID().toString();
        testOperatorId = UUID.randomUUID().toString();

        testLedger = new BlindPlateLedger();
        testLedger.setId(testLedgerId);
        testLedger.setLedgerNo("BL-001");
        testLedger.setOrganizationId("test-org");
        testLedger.setOperationStatus("待安装");
        testLedger.setAcceptanceStatus("未验收");
        testLedger.setOperationType("安装");
        testLedger.setStatus(1);
        testLedger.setCreatedAt(LocalDateTime.now());
        testLedger.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void testUpdateLedgerStatusWithHistory_Success() {
        // 准备测试数据
        when(blindPlateLedgerRepository.selectById(testLedgerId)).thenReturn(testLedger);
        when(blindPlateLedgerRepository.updateById(any(BlindPlateLedger.class))).thenReturn(1);
        when(ledgerHistoryRepository.insert(any(LedgerHistory.class))).thenReturn(1);

        // 执行测试
        ledgerService.updateLedgerStatusWithHistory(testLedgerId, "已安装", testOperatorId, null, "安装完成");

        // 验证结果
        verify(blindPlateLedgerRepository).selectById(testLedgerId);
        verify(blindPlateLedgerRepository).updateById(argThat(ledger -> 
            "已安装".equals(ledger.getOperationStatus()) && 
            "待验收".equals(ledger.getAcceptanceStatus()) &&
            testOperatorId.equals(ledger.getUpdatedBy())
        ));
        verify(ledgerHistoryRepository, atLeast(1)).insert(any(LedgerHistory.class));
    }

    @Test
    void testUpdateLedgerStatusWithHistory_LedgerNotFound() {
        // 准备测试数据
        when(blindPlateLedgerRepository.selectById(testLedgerId)).thenReturn(null);

        // 执行测试并验证异常
        assertThrows(Exception.class, () -> {
            ledgerService.updateLedgerStatusWithHistory(testLedgerId, "已安装", testOperatorId, null, "安装完成");
        });

        verify(blindPlateLedgerRepository).selectById(testLedgerId);
        verify(blindPlateLedgerRepository, never()).updateById(any());
        verify(ledgerHistoryRepository, never()).insert(any());
    }

    @Test
    void testBatchUpdateLedgerStatusWithHistory_Success() {
        // 准备测试数据
        List<String> ledgerIds = Arrays.asList(testLedgerId, "ledger2", "ledger3");
        
        BlindPlateLedger ledger2 = new BlindPlateLedger();
        ledger2.setId("ledger2");
        ledger2.setOperationStatus("待安装");
        ledger2.setAcceptanceStatus("未验收");
        ledger2.setOrganizationId("test-org");
        
        BlindPlateLedger ledger3 = new BlindPlateLedger();
        ledger3.setId("ledger3");
        ledger3.setOperationStatus("待安装");
        ledger3.setAcceptanceStatus("未验收");
        ledger3.setOrganizationId("test-org");

        when(blindPlateLedgerRepository.selectById("ledger1")).thenReturn(testLedger);
        when(blindPlateLedgerRepository.selectById("ledger2")).thenReturn(ledger2);
        when(blindPlateLedgerRepository.selectById("ledger3")).thenReturn(ledger3);
        when(blindPlateLedgerRepository.updateById(any(BlindPlateLedger.class))).thenReturn(1);
        when(ledgerHistoryRepository.insert(any(LedgerHistory.class))).thenReturn(1);

        // 执行测试
        Integer updateCount = ledgerService.batchUpdateLedgerStatusWithHistory(
                ledgerIds, "已安装", testOperatorId, null, "批量安装完成");

        // 验证结果
        assertEquals(3, updateCount);
        verify(blindPlateLedgerRepository, times(3)).updateById(any(BlindPlateLedger.class));
        verify(ledgerHistoryRepository, atLeast(3)).insert(any(LedgerHistory.class));
    }

    @Test
    void testAutoUpdateLedgerByOperationRecord_InstallComplete() {
        // 准备测试数据
        OperationRecordDTO recordDTO = new OperationRecordDTO();
        recordDTO.setId(UUID.randomUUID().toString());
        recordDTO.setLedgerId(testLedgerId);
        recordDTO.setOperationType("安装");
        recordDTO.setOperationStatus("已完成");
        recordDTO.setOperatorId(testOperatorId);

        when(blindPlateLedgerRepository.selectById(testLedgerId)).thenReturn(testLedger);
        when(blindPlateLedgerRepository.updateById(any(BlindPlateLedger.class))).thenReturn(1);
        when(ledgerHistoryRepository.insert(any(LedgerHistory.class))).thenReturn(1);

        // 执行测试
        ledgerService.autoUpdateLedgerByOperationRecord(recordDTO);

        // 验证台账状态更新为"已安装"
        verify(blindPlateLedgerRepository).updateById(argThat(ledger -> 
            "已安装".equals(ledger.getOperationStatus())
        ));
    }

    @Test
    void testAutoUpdateLedgerByOperationRecord_RemoveComplete() {
        // 准备测试数据
        testLedger.setOperationStatus("已安装");
        
        OperationRecordDTO recordDTO = new OperationRecordDTO();
        recordDTO.setId(UUID.randomUUID().toString());
        recordDTO.setLedgerId(testLedgerId);
        recordDTO.setOperationType("拆除");
        recordDTO.setOperationStatus("已完成");
        recordDTO.setOperatorId(testOperatorId);

        when(blindPlateLedgerRepository.selectById(testLedgerId)).thenReturn(testLedger);
        when(blindPlateLedgerRepository.updateById(any(BlindPlateLedger.class))).thenReturn(1);
        when(ledgerHistoryRepository.insert(any(LedgerHistory.class))).thenReturn(1);

        // 执行测试
        ledgerService.autoUpdateLedgerByOperationRecord(recordDTO);

        // 验证台账状态更新为"已拆除"
        verify(blindPlateLedgerRepository).updateById(argThat(ledger -> 
            "已拆除".equals(ledger.getOperationStatus())
        ));
    }

    @Test
    void testCreateOperationRecord_Success() {
        // 准备测试数据
        OperationRecordDTO recordDTO = new OperationRecordDTO();
        recordDTO.setLedgerId(testLedgerId);
        recordDTO.setOperationType("安装");
        recordDTO.setOperationStatus("已完成");
        recordDTO.setOperatorId(testOperatorId);
        recordDTO.setOperatorName("测试操作员");
        recordDTO.setOperationDescription("安装作业");
        recordDTO.setOrganizationId("test-org");
        recordDTO.setPhotoUrls(Arrays.asList("photo1.jpg", "photo2.jpg"));

        when(operationRecordRepository.insert(any(OperationRecord.class))).thenReturn(1);
        when(blindPlateLedgerRepository.selectById(testLedgerId)).thenReturn(testLedger);
        when(blindPlateLedgerRepository.updateById(any(BlindPlateLedger.class))).thenReturn(1);
        when(ledgerHistoryRepository.insert(any(LedgerHistory.class))).thenReturn(1);

        // 执行测试
        OperationRecordDTO result = ledgerService.createOperationRecord(recordDTO);

        // 验证结果
        assertNotNull(result);
        assertNotNull(result.getId());
        verify(operationRecordRepository).insert(any(OperationRecord.class));
        // 验证自动更新台账状态
        verify(blindPlateLedgerRepository).updateById(any(BlindPlateLedger.class));
    }

    @Test
    void testCompleteOperationAndUpdateLedger_Success() {
        // 准备测试数据
        String recordId = UUID.randomUUID().toString();
        OperationRecord record = new OperationRecord();
        record.setId(recordId);
        record.setLedgerId(testLedgerId);
        record.setOperationType("拆除");
        record.setOperationStatus("进行中");
        record.setOperatorId(testOperatorId);

        when(operationRecordRepository.selectById(recordId)).thenReturn(record);
        when(operationRecordRepository.updateById(any(OperationRecord.class))).thenReturn(1);
        when(blindPlateLedgerRepository.selectById(testLedgerId)).thenReturn(testLedger);
        when(blindPlateLedgerRepository.updateById(any(BlindPlateLedger.class))).thenReturn(1);
        when(ledgerHistoryRepository.insert(any(LedgerHistory.class))).thenReturn(1);

        // 执行测试
        ledgerService.completeOperationAndUpdateLedger(recordId, "成功", testOperatorId);

        // 验证作业记录已完成
        verify(operationRecordRepository).updateById(argThat(r -> 
            "已完成".equals(r.getOperationStatus()) && 
            "成功".equals(r.getOperationResult()) &&
            r.getEndTime() != null
        ));
        
        // 验证台账状态已更新
        verify(blindPlateLedgerRepository).updateById(any(BlindPlateLedger.class));
    }

    @Test
    void testGetLedgerHistory_Success() {
        // 准备测试数据
        List<LedgerHistory> historyList = Arrays.asList(
            createTestHistory("状态变更", "待安装", "安装中"),
            createTestHistory("状态变更", "安装中", "已安装")
        );

        when(ledgerHistoryRepository.selectByLedgerId(testLedgerId)).thenReturn(historyList);
        when(blindPlateLedgerRepository.selectById(testLedgerId)).thenReturn(testLedger);

        // 执行测试
        List<LedgerHistoryDTO> result = ledgerService.getLedgerHistory(testLedgerId);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("状态变更", result.get(0).getChangeType());
        verify(ledgerHistoryRepository).selectByLedgerId(testLedgerId);
    }

    @Test
    void testGetRealTimeLedgerStatistics_Success() {
        // 准备测试数据
        List<Map<String, Object>> operationStats = Arrays.asList(
            Map.of("operationStatus", "已安装", "count", 5),
            Map.of("operationStatus", "待安装", "count", 3)
        );
        
        List<Map<String, Object>> acceptanceStats = Arrays.asList(
            Map.of("acceptanceStatus", "已验收", "count", 4),
            Map.of("acceptanceStatus", "待验收", "count", 4)
        );

        when(blindPlateLedgerRepository.countByOperationStatus("test-org")).thenReturn(operationStats);
        when(blindPlateLedgerRepository.countByAcceptanceStatus("test-org")).thenReturn(acceptanceStats);
        when(ledgerHistoryRepository.selectByTimeRange(eq("test-org"), any(), any())).thenReturn(Arrays.asList());
        when(operationRecordRepository.selectInProgressRecords("test-org")).thenReturn(Arrays.asList());

        // 执行测试
        Map<String, Object> statistics = ledgerService.getRealTimeLedgerStatistics("test-org");

        // 验证结果
        assertNotNull(statistics);
        assertTrue(statistics.containsKey("operationStatusStats"));
        assertTrue(statistics.containsKey("acceptanceStatusStats"));
        assertTrue(statistics.containsKey("todayChangesCount"));
        assertTrue(statistics.containsKey("inProgressOperationsCount"));
        assertTrue(statistics.containsKey("lastUpdateTime"));
    }

    @Test
    void testGetLedgerChangeTrend_Success() {
        // 准备测试数据
        when(ledgerHistoryRepository.selectByTimeRange(eq("test-org"), any(), any()))
            .thenReturn(Arrays.asList(createTestHistory("状态变更", "待安装", "已安装")));

        // 执行测试
        List<Map<String, Object>> trendData = ledgerService.getLedgerChangeTrend("test-org", 7);

        // 验证结果
        assertNotNull(trendData);
        assertEquals(7, trendData.size());
        
        for (Map<String, Object> dayData : trendData) {
            assertTrue(dayData.containsKey("date"));
            assertTrue(dayData.containsKey("changeCount"));
            assertTrue(dayData.containsKey("changeTypeStats"));
        }
    }

    private LedgerHistory createTestHistory(String changeType, String oldValue, String newValue) {
        LedgerHistory history = new LedgerHistory();
        history.setId(UUID.randomUUID().toString());
        history.setLedgerId(testLedgerId);
        history.setChangeType(changeType);
        history.setFieldName("operation_status");
        history.setOldValue(oldValue);
        history.setNewValue(newValue);
        history.setChangedBy(testOperatorId);
        history.setChangedAt(LocalDateTime.now());
        history.setChangeSource("系统自动");
        history.setOrganizationId("test-org");
        history.setStatus(1);
        return history;
    }
}