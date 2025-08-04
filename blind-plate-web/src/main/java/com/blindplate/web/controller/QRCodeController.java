package com.blindplate.web.controller;

import com.blindplate.common.response.Result;
import com.blindplate.service.dto.QRCodeBatchExportRequest;
import com.blindplate.service.dto.QRCodeDTO;
import com.blindplate.service.service.QRCodeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * 二维码管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/qrcode")
@RequiredArgsConstructor
public class QRCodeController {
    
    private final QRCodeService qrCodeService;
    
    /**
     * 为盲板计划生成二维码
     */
    @PostMapping("/generate/{planId}")
    public Result<QRCodeDTO> generateQRCodeForBlindPlatePlan(@PathVariable String planId) {
        log.info("为盲板计划生成二维码，计划ID: {}", planId);
        
        QRCodeDTO qrCodeDTO = qrCodeService.generateQRCodeForBlindPlatePlan(planId);
        return Result.success(qrCodeDTO);
    }
    
    /**
     * 批量为盲板计划生成二维码
     */
    @PostMapping("/batch-generate")
    public Result<List<QRCodeDTO>> batchGenerateQRCodesForBlindPlatePlans(@RequestBody List<String> planIds) {
        log.info("批量为盲板计划生成二维码，计划数量: {}", planIds.size());
        
        List<QRCodeDTO> qrCodeDTOs = qrCodeService.batchGenerateQRCodesForBlindPlatePlans(planIds);
        return Result.success(qrCodeDTOs);
    }
    
    /**
     * 根据二维码内容获取二维码信息
     */
    @GetMapping("/info")
    public Result<QRCodeDTO> getQRCodeByContent(@RequestParam String content) {
        log.info("获取二维码信息，内容: {}", content);
        
        QRCodeDTO qrCodeDTO = qrCodeService.getQRCodeByContent(content);
        return Result.success(qrCodeDTO);
    }
    
    /**
     * 验证二维码
     */
    @PostMapping("/validate")
    public Result<Boolean> validateQRCode(@RequestParam String content) {
        log.info("验证二维码，内容: {}", content);
        
        Boolean isValid = qrCodeService.validateQRCode(content);
        return Result.success(isValid);
    }
    
    /**
     * 扫描验证二维码
     */
    @PostMapping("/scan")
    public Result<Map<String, Object>> scanAndValidateQRCode(
            @RequestParam String content,
            @RequestParam String scanUserId) {
        log.info("扫描验证二维码，内容: {}, 扫描用户: {}", content, scanUserId);
        
        Map<String, Object> result = qrCodeService.scanAndValidateQRCode(content, scanUserId);
        return Result.success(result);
    }
    
    /**
     * 根据工作包ID获取所有二维码
     */
    @GetMapping("/work-package/{workPackageId}")
    public Result<List<QRCodeDTO>> getQRCodesByWorkPackageId(@PathVariable String workPackageId) {
        log.info("获取工作包的二维码列表，工作包ID: {}", workPackageId);
        
        List<QRCodeDTO> qrCodes = qrCodeService.getQRCodesByWorkPackageId(workPackageId);
        return Result.success(qrCodes);
    }
    
    /**
     * 生成二维码图片
     */
    @GetMapping("/image")
    public ResponseEntity<byte[]> generateQRCodeImage(
            @RequestParam String content,
            @RequestParam(defaultValue = "200") int width,
            @RequestParam(defaultValue = "200") int height) {
        log.info("生成二维码图片，内容: {}, 尺寸: {}x{}", content, width, height);
        
        byte[] imageBytes = qrCodeService.generateQRCodeImage(content, width, height);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_PNG);
        headers.setContentLength(imageBytes.length);
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(imageBytes);
    }
    
    /**
     * 生成带标签的二维码图片
     */
    @GetMapping("/image-with-label")
    public ResponseEntity<byte[]> generateQRCodeImageWithLabel(
            @RequestParam String content,
            @RequestParam String label,
            @RequestParam(defaultValue = "200") int width,
            @RequestParam(defaultValue = "230") int height) {
        log.info("生成带标签的二维码图片，内容: {}, 标签: {}, 尺寸: {}x{}", content, label, width, height);
        
        byte[] imageBytes = qrCodeService.generateQRCodeImageWithLabel(content, label, width, height);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_PNG);
        headers.setContentLength(imageBytes.length);
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(imageBytes);
    }
    
    /**
     * 批量导出二维码
     */
    @PostMapping("/batch-export")
    public void batchExportQRCodes(@RequestBody QRCodeBatchExportRequest request, HttpServletResponse response) {
        log.info("批量导出二维码，格式: {}", request.getExportFormat());
        
        try {
            byte[] fileBytes = qrCodeService.batchExportQRCodes(request);
            
            // 设置响应头
            String fileName = generateExportFileName(request);
            response.setContentType(getContentType(request.getExportFormat()));
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
            response.setContentLength(fileBytes.length);
            
            // 写入响应
            response.getOutputStream().write(fileBytes);
            response.getOutputStream().flush();
            
        } catch (IOException e) {
            log.error("批量导出二维码失败", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 重新生成二维码
     */
    @PostMapping("/regenerate/{planId}")
    public Result<QRCodeDTO> regenerateQRCodeForBlindPlatePlan(@PathVariable String planId) {
        log.info("重新生成二维码，计划ID: {}", planId);
        
        QRCodeDTO qrCodeDTO = qrCodeService.regenerateQRCodeForBlindPlatePlan(planId);
        return Result.success(qrCodeDTO);
    }
    
    /**
     * 更新二维码状态
     */
    @PutMapping("/status")
    public Result<Boolean> updateQRCodeStatus(@RequestParam String content, @RequestParam String status) {
        log.info("更新二维码状态，内容: {}, 状态: {}", content, status);
        
        Boolean result = qrCodeService.updateQRCodeStatus(content, status);
        return Result.success(result);
    }
    
    /**
     * 删除二维码
     */
    @DeleteMapping
    public Result<Boolean> deleteQRCode(@RequestParam String content) {
        log.info("删除二维码，内容: {}", content);
        
        Boolean result = qrCodeService.deleteQRCode(content);
        return Result.success(result);
    }
    
    // ==================== 私有方法 ====================
    
    /**
     * 生成导出文件名
     */
    private String generateExportFileName(QRCodeBatchExportRequest request) {
        String prefix = request.getFileNamePrefix() != null ? request.getFileNamePrefix() : "QRCodes";
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String extension = getFileExtension(request.getExportFormat());
        
        return prefix + "_" + timestamp + "." + extension;
    }
    
    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String exportFormat) {
        switch (exportFormat.toUpperCase()) {
            case "PDF":
                return "pdf";
            case "EXCEL":
                return "xlsx";
            case "IMAGE_ZIP":
                return "zip";
            default:
                return "bin";
        }
    }
    
    /**
     * 获取内容类型
     */
    private String getContentType(String exportFormat) {
        switch (exportFormat.toUpperCase()) {
            case "PDF":
                return "application/pdf";
            case "EXCEL":
                return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case "IMAGE_ZIP":
                return "application/zip";
            default:
                return "application/octet-stream";
        }
    }
}