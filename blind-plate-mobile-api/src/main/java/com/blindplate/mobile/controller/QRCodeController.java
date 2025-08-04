package com.blindplate.mobile.controller;

import com.blindplate.common.response.Result;
import com.blindplate.service.dto.QRCodeDTO;
import com.blindplate.service.service.QRCodeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 移动端二维码控制器
 */
@Slf4j
@RestController
@RequestMapping("/mobile/api/qrcode")
@RequiredArgsConstructor
public class QRCodeController {
    
    private final QRCodeService qrCodeService;
    
    /**
     * 扫描验证二维码
     */
    @PostMapping("/scan")
    public Result<Map<String, Object>> scanAndValidateQRCode(
            @RequestParam String content,
            @RequestParam String scanUserId) {
        log.info("移动端扫描验证二维码，内容: {}, 扫描用户: {}", content, scanUserId);
        
        Map<String, Object> result = qrCodeService.scanAndValidateQRCode(content, scanUserId);
        return Result.success(result);
    }
    
    /**
     * 验证二维码
     */
    @PostMapping("/validate")
    public Result<Boolean> validateQRCode(@RequestParam String content) {
        log.info("移动端验证二维码，内容: {}", content);
        
        Boolean isValid = qrCodeService.validateQRCode(content);
        return Result.success(isValid);
    }
    
    /**
     * 根据二维码内容获取二维码信息
     */
    @GetMapping("/info")
    public Result<QRCodeDTO> getQRCodeByContent(@RequestParam String content) {
        log.info("移动端获取二维码信息，内容: {}", content);
        
        QRCodeDTO qrCodeDTO = qrCodeService.getQRCodeByContent(content);
        return Result.success(qrCodeDTO);
    }
}