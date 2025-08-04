package com.blindplate.service.integration;

import com.blindplate.service.dto.*;
import com.blindplate.service.entity.BlindPlateLedger;
import com.blindplate.service.entity.FlangePoint;
import com.blindplate.service.entity.LedgerHistory;
import com.blindplate.service.entity.OperationRecord;
import com.blindplate.service.repository.BlindPlateLedgerRepository;
import com.blindplate.service.repository.FlangePointRepository;
import com.blindplate.service.repository.LedgerHistoryRepository;
import com.blindplate.service.repository.OperationRecordRepository;
import com.blindplate.service.service.LedgerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 台账动态更新集成测试
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class LedgerDynamicUpdateIntegrationTest {

    @Autowired
    private LedgerService ledgerService;

    @Autowired
    private BlindPlateLedgerRepository blindPlateLedgerRepository;

    @Autowired
    private FlangePointRepository flangePointRepository;

    @Autowired
    private OperationRecordRepository operationRecordRepository;

    @Autowired
    private LedgerHistoryRepository ledgerHistoryRepository;

    private String testOrganizationId;
    private String testFlangePointId;
    private String testLedgerId;
    private String testOperatorId;

    @BeforeEach
    void setUp() {
        testOrganizationId = "test-org-" + UUID.randomUUID().toString();
        testOperatorId = "test-operator-" + UUID.randomUUID().toString();

        // 创建测试法兰副点位
        FlangePoint flangePoint = new FlangePoint();
        flangePoint.setId(UUID.randomUUID().toString());
        flangePoint.setFlangeNo("FL-001");
        flangePoint.setFlangeName("测试法兰副");
        flangePoint.setOrganizationId(testOrganizationId);
        flangePoint.setUnitName("测试装置");
        flangePoint.setSystemName("测试系统");
        flangePoint.setPipelineNo("P-001");
        flangePoint.setPipelineName("测试管线");
        flangePoint.setStatus(1);
        flangePoint.setCreatedAt(LocalDateTime.now());
        flangePoint.setUpdatedAt(LocalDateTime.now());
        flangePointRepository.insert(flangePoint);
        testFlangePointId = flangePoint.getId();

        // 创建测试盲板台账
        BlindPlateLedger ledger = new BlindPlateLedger();
        ledger.setId(UUID.randomUUID().toString());
        ledger.setLedgerNo("BL-001");
        ledger.setFlangePointId(testFlangePointId);
        ledger.setOrganizationId(testOrganizationId);
        ledger.setLedgerType("在线盲板总台账");
        ledger.setOperationStatus("待安装");
        ledger.setAcceptanceStatus("未验收");
        ledger.setOperationType("安装");
        ledger.setStatus(1);
        ledger.setCreatedAt(LocalDateTime.now());
        ledger.setUpdatedAt(LocalDateTime.now());
        blindPlateLedgerRepository.insert(ledger);
        testLedgerId = ledger.getId();
    }

    @Test
    void testUpdateLedgerStatusWithHistory() {
        // 测试更新台账状态并记录历史
        String newStatus = "已安装";
        String changeReason = "现场安装完成";

        ledgerService.updateLedgerStatusWithHistory(testLedgerId, newStatus, testOperatorId, null, changeReason);

        // 验证台账状态已更新
        BlindPlateLedger updatedLedger = blindPlateLedgerRepository.selectById(testLedgerId);
        assertNotNull(updatedLedger);
        assertEquals(newStatus, updatedLedger.getOperationStatus());
        assertEquals("待验收", updatedLedger.getAcceptanceStatus());
        assertNotNull(updatedLedger.getInstallTime());
        assertEquals(testOperatorId, updatedLedger.getInstallPerson());

        // 验证历史记录已创建
        List<LedgerHistory> historyList = ledgerHistoryRepository.selectByLedgerId(testLedgerId);
        assertFalse(historyList.isEmpty());

        LedgerHistory history = historyList.get(0);
        assertEquals(testLedgerId, history.getLedgerId());
        assertEquals("状态变更", history.getChangeType());
        assertEquals("operation_status", history.getFieldName());
        assertEquals("待安装", history.getOldValue());
        assertEquals(newStatus, history.getNewValue());
        assertEquals(changeReason, history.getChangeReason());
        assertEquals(testOperatorId, history.getChangedBy());
        assertEquals("系统自动", history.getChangeSource());
    }

    @Test
    void testBatchUpdateLedgerStatusWithHistory() {
        // 创建另一个测试台账
        BlindPlateLedger ledger2 = new BlindPlateLedger();
        ledger2.setId(UUID.randomUUID().toString());
        ledger2.setLedgerNo("BL-002");
        ledger2.setFlangePointId(testFlangePointId);
        ledger2.setOrganizationId(testOrganizationId);
        ledger2.setLedgerType("8字盲板台账");
        ledger2.setOperationStatus("待安装");
        ledger2.setAcceptanceStatus("未验收");
        ledger2.setOperationType("安装");
        ledger2.setStatus(1);
        ledger2.setCreatedAt(LocalDateTime.now());
        ledger2.setUpdatedAt(LocalDateTime.now());
        blindPlateLedgerRepository.insert(ledger2);

        // 批量更新状态
        List<String> ledgerIds = Arrays.asList(testLedgerId, ledger2.getId());
        String newStatus = "已安装";
        String changeReason = "批量安装完成";

        Integer updateCount = ledgerService.batchUpdateLedgerStatusWithHistory(
                ledgerIds, newStatus, testOperatorId, null, changeReason);

        assertEquals(2, updateCount);

        // 验证两个台账状态都已更新
        BlindPlateLedger updatedLedger1 = blindPlateLedgerRepository.selectById(testLedgerId);
        BlindPlateLedger updatedLedger2 = blindPlateLedgerRepository.selectById(ledger2.getId());

        assertEquals(newStatus, updatedLedger1.getOperationStatus());
        assertEquals(newStatus, updatedLedger2.getOperationStatus());

        // 验证历史记录都已创建
        List<LedgerHistory> history1 = ledgerHistoryRepository.selectByLedgerId(testLedgerId);
        List<LedgerHistory> history2 = ledgerHistoryRepository.selectByLedgerId(ledger2.getId());

        assertFalse(history1.isEmpty());
        assertFalse(history2.isEmpty());
    }

    @Test
    void testCreateOperationRecordAndAutoUpdateLedger() {
        // 创建作业记录
        OperationRecordDTO recordDTO = new OperationRecordDTO();
        recordDTO.setLedgerId(testLedgerId);
        recordDTO.setOperationType("安装");
        recordDTO.setOperationStatus("已完成");
        recordDTO.setOperationNode("现场安装");
        recordDTO.setOperatorId(testOperatorId);
        recordDTO.setOperatorName("测试操作员");
        recordDTO.setStartTime(LocalDateTime.now().minusHours(2));
        recordDTO.setEndTime(LocalDateTime.now());
        recordDTO.setOperationDescription("盲板安装作业");
        recordDTO.setOperationResult("成功");
        recordDTO.setOrganizationId(testOrganizationId);
        recordDTO.setPhotoUrls(Arrays.asList("http://example.com/photo1.jpg", "http://example.com/photo2.jpg"));

        OperationRecordDTO createdRecord = ledgerService.createOperationRecord(recordDTO);

        assertNotNull(createdRecord);
        assertNotNull(createdRecord.getId());

        // 验证作业记录已创建
        OperationRecord record = operationRecordRepository.selectById(createdRecord.getId());
        assertNotNull(record);
        assertEquals(testLedgerId, record.getLedgerId());
        assertEquals("安装", record.getOperationType());
        assertEquals("已完成", record.getOperationStatus());

        // 验证台账状态已自动更新
        BlindPlateLedger updatedLedger = blindPlateLedgerRepository.selectById(testLedgerId);
        assertEquals("已安装", updatedLedger.getOperationStatus());

        // 验证历史记录已创建
        List<LedgerHistory> historyList = ledgerHistoryRepository.selectByLedgerId(testLedgerId);
        assertFalse(historyList.isEmpty());
    }

    @Test
    void testCompleteOperationAndUpdateLedger() {
        // 先创建一个进行中的作业记录
        OperationRecord record = new OperationRecord();
        record.setId(UUID.randomUUID().toString());
        record.setLedgerId(testLedgerId);
        record.setOperationType("拆除");
        record.setOperationStatus("进行中");
        record.setOperatorId(testOperatorId);
        record.setOperatorName("测试操作员");
        record.setStartTime(LocalDateTime.now().minusHours(1));
        record.setOrganizationId(testOrganizationId);
        record.setStatus(1);
        record.setCreatedAt(LocalDateTime.now());
        record.setUpdatedAt(LocalDateTime.now());
        operationRecordRepository.insert(record);

        // 完成作业并更新台账
        ledgerService.completeOperationAndUpdateLedger(record.getId(), "成功", testOperatorId);

        // 验证作业记录已完成
        OperationRecord updatedRecord = operationRecordRepository.selectById(record.getId());
        assertEquals("已完成", updatedRecord.getOperationStatus());
        assertEquals("成功", updatedRecord.getOperationResult());
        assertNotNull(updatedRecord.getEndTime());

        // 验证台账状态已更新
        BlindPlateLedger updatedLedger = blindPlateLedgerRepository.selectById(testLedgerId);
        assertEquals("已拆除", updatedLedger.getOperationStatus());
    }

    @Test
    void testGetLedgerHistory() {
        // 先创建一些历史记录
        ledgerService.updateLedgerStatusWithHistory(testLedgerId, "安装中", testOperatorId, null, "开始安装");
        ledgerService.updateLedgerStatusWithHistory(testLedgerId, "已安装", testOperatorId, null, "安装完成");

        // 获取历史记录
        List<LedgerHistoryDTO> historyList = ledgerService.getLedgerHistory(testLedgerId);

        assertNotNull(historyList);
        assertEquals(4, historyList.size()); // 两次操作状态变更 + 两次验收状态变更

        // 验证历史记录按时间倒序排列
        LedgerHistoryDTO latestHistory = historyList.get(0);
        assertEquals("已安装", latestHistory.getNewValue());
        assertEquals("安装完成", latestHistory.getChangeReason());
    }

    @Test
    void testGetLedgerStatusChangeHistory() {
        // 创建状态变更历史
        ledgerService.updateLedgerStatusWithHistory(testLedgerId, "安装中", testOperatorId, null, "开始安装");
        ledgerService.updateLedgerStatusWithHistory(testLedgerId, "已安装", testOperatorId, null, "安装完成");

        // 获取状态变更历史
        List<LedgerHistoryDTO> statusHistory = ledgerService.getLedgerStatusChangeHistory(testLedgerId);

        assertNotNull(statusHistory);
        assertTrue(statusHistory.size() >= 2);

        // 验证都是状态变更记录
        for (LedgerHistoryDTO history : statusHistory) {
            assertEquals("状态变更", history.getChangeType());
        }
    }

    @Test
    void testGetOperationRecordsByLedgerId() {
        // 创建多个作业记录
        for (int i = 0; i < 3; i++) {
            OperationRecordDTO recordDTO = new OperationRecordDTO();
            recordDTO.setLedgerId(testLedgerId);
            recordDTO.setOperationType("安装");
            recordDTO.setOperationStatus("已完成");
            recordDTO.setOperatorId(testOperatorId);
            recordDTO.setOperatorName("测试操作员" + i);
            recordDTO.setOperationDescription("作业记录" + i);
            recordDTO.setOrganizationId(testOrganizationId);

            ledgerService.createOperationRecord(recordDTO);
        }

        // 获取作业记录
        List<OperationRecordDTO> records = ledgerService.getOperationRecordsByLedgerId(testLedgerId);

        assertNotNull(records);
        assertEquals(3, records.size());

        // 验证记录内容
        for (OperationRecordDTO record : records) {
            assertEquals(testLedgerId, record.getLedgerId());
            assertEquals("安装", record.getOperationType());
            assertNotNull(record.getBlindPlateLedger());
        }
    }

    @Test
    void testGetRealTimeLedgerStatistics() {
        // 创建不同状态的台账
        createTestLedgerWithStatus("已安装", "已验收");
        createTestLedgerWithStatus("已拆除", "已验收");
        createTestLedgerWithStatus("待安装", "未验收");

        // 创建作业记录
        OperationRecordDTO recordDTO = new OperationRecordDTO();
        recordDTO.setLedgerId(testLedgerId);
        recordDTO.setOperationType("安装");
        recordDTO.setOperationStatus("进行中");
        recordDTO.setOperatorId(testOperatorId);
        recordDTO.setOrganizationId(testOrganizationId);
        ledgerService.createOperationRecord(recordDTO);

        // 获取实时统计
        Map<String, Object> statistics = ledgerService.getRealTimeLedgerStatistics(testOrganizationId);

        assertNotNull(statistics);
        assertTrue(statistics.containsKey("operationStatusStats"));
        assertTrue(statistics.containsKey("acceptanceStatusStats"));
        assertTrue(statistics.containsKey("todayChangesCount"));
        assertTrue(statistics.containsKey("inProgressOperationsCount"));
        assertTrue(statistics.containsKey("lastUpdateTime"));

        // 验证进行中的作业数量
        Integer inProgressCount = (Integer) statistics.get("inProgressOperationsCount");
        assertEquals(1, inProgressCount);
    }

    @Test
    void testGetLedgerChangeTrend() {
        // 创建一些历史变更
        ledgerService.updateLedgerStatusWithHistory(testLedgerId, "安装中", testOperatorId, null, "开始安装");
        ledgerService.updateLedgerStatusWithHistory(testLedgerId, "已安装", testOperatorId, null, "安装完成");

        // 获取变更趋势
        List<Map<String, Object>> trendData = ledgerService.getLedgerChangeTrend(testOrganizationId, 7);

        assertNotNull(trendData);
        assertEquals(7, trendData.size()); // 7天的数据

        // 验证今天的数据
        Map<String, Object> todayData = trendData.get(trendData.size() - 1);
        assertTrue(todayData.containsKey("date"));
        assertTrue(todayData.containsKey("changeCount"));
        assertTrue(todayData.containsKey("changeTypeStats"));

        Integer todayChangeCount = (Integer) todayData.get("changeCount");
        assertTrue(todayChangeCount >= 2); // 至少有两次状态变更
    }

    private void createTestLedgerWithStatus(String operationStatus, String acceptanceStatus) {
        BlindPlateLedger ledger = new BlindPlateLedger();
        ledger.setId(UUID.randomUUID().toString());
        ledger.setLedgerNo("BL-" + UUID.randomUUID().toString().substring(0, 8));
        ledger.setFlangePointId(testFlangePointId);
        ledger.setOrganizationId(testOrganizationId);
        ledger.setLedgerType("在线盲板总台账");
        ledger.setOperationStatus(operationStatus);
        ledger.setAcceptanceStatus(acceptanceStatus);
        ledger.setOperationType("安装");
        ledger.setStatus(1);
        ledger.setCreatedAt(LocalDateTime.now());
        ledger.setUpdatedAt(LocalDateTime.now());
        blindPlateLedgerRepository.insert(ledger);
    }
}