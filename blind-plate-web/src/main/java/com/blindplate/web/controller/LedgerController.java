package com.blindplate.web.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blindplate.common.response.Result;
import com.blindplate.service.dto.*;
import com.blindplate.service.service.LedgerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * 台账管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/ledger")
@RequiredArgsConstructor
public class LedgerController {
    
    private final LedgerService ledgerService;
    
    // ==================== 法兰副点位管理 ====================
    
    /**
     * 分页查询法兰副点位
     */
    @GetMapping("/flange-points")
    public Result<IPage<FlangePointDTO>> getFlangePoints(LedgerQueryRequest request) {
        IPage<FlangePointDTO> result = ledgerService.getFlangePoints(request);
        return Result.success(result);
    }
    
    /**
     * 根据ID获取法兰副点位详情
     */
    @GetMapping("/flange-points/{id}")
    public Result<FlangePointDTO> getFlangePointById(@PathVariable String id) {
        FlangePointDTO result = ledgerService.getFlangePointById(id);
        return Result.success(result);
    }
    
    /**
     * 创建法兰副点位
     */
    @PostMapping("/flange-points")
    public Result<FlangePointDTO> createFlangePoint(@RequestBody FlangePointDTO flangePointDTO) {
        FlangePointDTO result = ledgerService.createFlangePoint(flangePointDTO);
        return Result.success(result);
    }
    
    /**
     * 更新法兰副点位
     */
    @PutMapping("/flange-points/{id}")
    public Result<FlangePointDTO> updateFlangePoint(@PathVariable String id, @RequestBody FlangePointDTO flangePointDTO) {
        FlangePointDTO result = ledgerService.updateFlangePoint(id, flangePointDTO);
        return Result.success(result);
    }
    
    /**
     * 删除法兰副点位
     */
    @DeleteMapping("/flange-points/{id}")
    public Result<Void> deleteFlangePoint(@PathVariable String id) {
        ledgerService.deleteFlangePoint(id);
        return Result.success();
    }
    
    /**
     * 批量删除法兰副点位
     */
    @DeleteMapping("/flange-points/batch")
    public Result<Void> batchDeleteFlangePoints(@RequestBody List<String> ids) {
        ledgerService.batchDeleteFlangePoints(ids);
        return Result.success();
    }
    
    /**
     * 根据流程图ID获取法兰副点位列表
     */
    @GetMapping("/flange-points/by-diagram/{diagramId}")
    public Result<List<FlangePointDTO>> getFlangePointsByDiagramId(@PathVariable String diagramId) {
        List<FlangePointDTO> result = ledgerService.getFlangePointsByDiagramId(diagramId);
        return Result.success(result);
    }
    
    /**
     * 根据管线编号获取法兰副点位列表
     */
    @GetMapping("/flange-points/by-pipeline/{pipelineNo}")
    public Result<List<FlangePointDTO>> getFlangePointsByPipelineNo(@PathVariable String pipelineNo) {
        List<FlangePointDTO> result = ledgerService.getFlangePointsByPipelineNo(pipelineNo);
        return Result.success(result);
    }
    
    // ==================== 盲板台账管理 ====================
    
    /**
     * 分页查询盲板台账
     */
    @GetMapping("/blind-plate-ledgers")
    public Result<IPage<BlindPlateLedgerDTO>> getBlindPlateLedgers(LedgerQueryRequest request) {
        IPage<BlindPlateLedgerDTO> result = ledgerService.getBlindPlateLedgers(request);
        return Result.success(result);
    }
    
    /**
     * 根据ID获取盲板台账详情
     */
    @GetMapping("/blind-plate-ledgers/{id}")
    public Result<BlindPlateLedgerDTO> getBlindPlateLedgerById(@PathVariable String id) {
        BlindPlateLedgerDTO result = ledgerService.getBlindPlateLedgerById(id);
        return Result.success(result);
    }
    
    /**
     * 创建盲板台账
     */
    @PostMapping("/blind-plate-ledgers")
    public Result<BlindPlateLedgerDTO> createBlindPlateLedger(@RequestBody BlindPlateLedgerDTO ledgerDTO) {
        BlindPlateLedgerDTO result = ledgerService.createBlindPlateLedger(ledgerDTO);
        return Result.success(result);
    }
    
    /**
     * 更新盲板台账
     */
    @PutMapping("/blind-plate-ledgers/{id}")
    public Result<BlindPlateLedgerDTO> updateBlindPlateLedger(@PathVariable String id, @RequestBody BlindPlateLedgerDTO ledgerDTO) {
        BlindPlateLedgerDTO result = ledgerService.updateBlindPlateLedger(id, ledgerDTO);
        return Result.success(result);
    }
    
    /**
     * 删除盲板台账
     */
    @DeleteMapping("/blind-plate-ledgers/{id}")
    public Result<Void> deleteBlindPlateLedger(@PathVariable String id) {
        ledgerService.deleteBlindPlateLedger(id);
        return Result.success();
    }
    
    /**
     * 更新盲板台账状态
     */
    @PutMapping("/blind-plate-ledgers/{id}/status")
    public Result<Void> updateBlindPlateLedgerStatus(
            @PathVariable String id,
            @RequestParam String operationStatus,
            @RequestParam String operatorId) {
        ledgerService.updateBlindPlateLedgerStatus(id, operationStatus, operatorId);
        return Result.success();
    }
    
    /**
     * 根据工作包ID获取盲板台账列表
     */
    @GetMapping("/blind-plate-ledgers/by-work-package/{workPackageId}")
    public Result<List<BlindPlateLedgerDTO>> getBlindPlateLedgersByWorkPackageId(@PathVariable String workPackageId) {
        List<BlindPlateLedgerDTO> result = ledgerService.getBlindPlateLedgersByWorkPackageId(workPackageId);
        return Result.success(result);
    }
    
    /**
     * 根据法兰副点位ID获取盲板台账列表
     */
    @GetMapping("/blind-plate-ledgers/by-flange-point/{flangePointId}")
    public Result<List<BlindPlateLedgerDTO>> getBlindPlateLedgersByFlangePointId(@PathVariable String flangePointId) {
        List<BlindPlateLedgerDTO> result = ledgerService.getBlindPlateLedgersByFlangePointId(flangePointId);
        return Result.success(result);
    }
    
    /**
     * 根据二维码获取盲板台账
     */
    @GetMapping("/blind-plate-ledgers/by-qr-code/{qrCode}")
    public Result<BlindPlateLedgerDTO> getBlindPlateLedgerByQrCode(@PathVariable String qrCode) {
        BlindPlateLedgerDTO result = ledgerService.getBlindPlateLedgerByQrCode(qrCode);
        return Result.success(result);
    }
    
    // ==================== Excel导入导出功能 ====================
    
    /**
     * 导入法兰副点位Excel数据
     */
    @PostMapping("/flange-points/import")
    public Result<LedgerImportResult> importFlangePoints(
            @RequestParam("file") MultipartFile file,
            @RequestParam("organizationId") String organizationId,
            @RequestParam(value = "overwrite", defaultValue = "false") Boolean overwrite,
            @RequestParam("operatorId") String operatorId) {
        
        LedgerImportRequest request = new LedgerImportRequest();
        request.setFile(file);
        request.setOrganizationId(organizationId);
        request.setImportType("flange_point");
        request.setOverwrite(overwrite);
        request.setOperatorId(operatorId);
        
        LedgerImportResult result = ledgerService.importFlangePoints(request);
        return Result.success(result);
    }
    
    /**
     * 导入盲板台账Excel数据
     */
    @PostMapping("/blind-plate-ledgers/import")
    public Result<LedgerImportResult> importBlindPlateLedgers(
            @RequestParam("file") MultipartFile file,
            @RequestParam("organizationId") String organizationId,
            @RequestParam(value = "overwrite", defaultValue = "false") Boolean overwrite,
            @RequestParam("operatorId") String operatorId) {
        
        LedgerImportRequest request = new LedgerImportRequest();
        request.setFile(file);
        request.setOrganizationId(organizationId);
        request.setImportType("blind_plate_ledger");
        request.setOverwrite(overwrite);
        request.setOperatorId(operatorId);
        
        LedgerImportResult result = ledgerService.importBlindPlateLedgers(request);
        return Result.success(result);
    }
    
    /**
     * 导出法兰副点位Excel数据
     */
    @GetMapping("/flange-points/export")
    public ResponseEntity<byte[]> exportFlangePoints(LedgerQueryRequest request) {
        byte[] excelData = ledgerService.exportFlangePoints(request);
        
        String fileName = "法兰副点位台账_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFileName)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(excelData);
    }
    
    /**
     * 导出盲板台账Excel数据
     */
    @GetMapping("/blind-plate-ledgers/export")
    public ResponseEntity<byte[]> exportBlindPlateLedgers(LedgerQueryRequest request) {
        byte[] excelData = ledgerService.exportBlindPlateLedgers(request);
        
        String fileName = "盲板台账_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFileName)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(excelData);
    }
    
    /**
     * 获取法兰副点位Excel模板
     */
    @GetMapping("/flange-points/template")
    public ResponseEntity<byte[]> getFlangePointTemplate() {
        byte[] templateData = ledgerService.getFlangePointTemplate();
        
        String fileName = "法兰副点位导入模板.xlsx";
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFileName)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(templateData);
    }
    
    /**
     * 获取盲板台账Excel模板
     */
    @GetMapping("/blind-plate-ledgers/template")
    public ResponseEntity<byte[]> getBlindPlateLedgerTemplate() {
        byte[] templateData = ledgerService.getBlindPlateLedgerTemplate();
        
        String fileName = "盲板台账导入模板.xlsx";
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFileName)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(templateData);
    }
    
    // ==================== 批量操作功能 ====================
    
    /**
     * 批量操作法兰副点位
     */
    @PostMapping("/flange-points/batch-operation")
    public Result<Boolean> batchOperateFlangePoints(@RequestBody LedgerBatchOperationRequest request) {
        Boolean result = ledgerService.batchOperateFlangePoints(request);
        return Result.success(result);
    }
    
    /**
     * 批量操作盲板台账
     */
    @PostMapping("/blind-plate-ledgers/batch-operation")
    public Result<Boolean> batchOperateBlindPlateLedgers(@RequestBody LedgerBatchOperationRequest request) {
        Boolean result = ledgerService.batchOperateBlindPlateLedgers(request);
        return Result.success(result);
    }
    
    /**
     * 批量更新盲板台账状态
     */
    @PutMapping("/blind-plate-ledgers/batch-status")
    public Result<Integer> batchUpdateBlindPlateLedgerStatus(
            @RequestParam List<String> ledgerIds,
            @RequestParam String operationStatus,
            @RequestParam String operatorId) {
        Integer result = ledgerService.batchUpdateBlindPlateLedgerStatus(ledgerIds, operationStatus, operatorId);
        return Result.success(result);
    }
    
    // ==================== 统计和查询功能 ====================
    
    /**
     * 获取待验收的盲板台账列表
     */
    @GetMapping("/blind-plate-ledgers/pending-acceptance")
    public Result<List<BlindPlateLedgerDTO>> getPendingAcceptanceLedgers(
            @RequestParam String organizationId,
            @RequestParam(required = false) String acceptancePerson) {
        List<BlindPlateLedgerDTO> result = ledgerService.getPendingAcceptanceLedgers(organizationId, acceptancePerson);
        return Result.success(result);
    }
    
    /**
     * 获取超期未完成的盲板台账列表
     */
    @GetMapping("/blind-plate-ledgers/overdue")
    public Result<List<BlindPlateLedgerDTO>> getOverdueLedgers(@RequestParam String organizationId) {
        List<BlindPlateLedgerDTO> result = ledgerService.getOverdueLedgers(organizationId);
        return Result.success(result);
    }
    
    /**
     * 统计各操作状态的台账数量
     */
    @GetMapping("/blind-plate-ledgers/count-by-operation-status")
    public Result<List<Map<String, Object>>> countLedgersByOperationStatus(@RequestParam String organizationId) {
        List<Map<String, Object>> result = ledgerService.countLedgersByOperationStatus(organizationId);
        return Result.success(result);
    }
    
    /**
     * 统计各验收状态的台账数量
     */
    @GetMapping("/blind-plate-ledgers/count-by-acceptance-status")
    public Result<List<Map<String, Object>>> countLedgersByAcceptanceStatus(@RequestParam String organizationId) {
        List<Map<String, Object>> result = ledgerService.countLedgersByAcceptanceStatus(organizationId);
        return Result.success(result);
    }
}