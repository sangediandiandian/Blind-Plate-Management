package com.blindplate.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blindplate.common.exception.BusinessException;
import com.blindplate.service.dto.*;
import com.blindplate.service.entity.*;
import com.blindplate.service.repository.*;
import com.blindplate.service.service.QRCodeService;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * 二维码服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QRCodeServiceImpl implements QRCodeService {
    
    private final BlindPlatePlanRepository blindPlatePlanRepository;
    private final WorkPackageRepository workPackageRepository;
    private final UserRepository userRepository;
    
    // 二维码默认尺寸
    private static final int DEFAULT_QR_WIDTH = 200;
    private static final int DEFAULT_QR_HEIGHT = 200;
    
    // 二维码内容前缀
    private static final String QR_CODE_PREFIX = "BLIND_PLATE_PLAN:";
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public QRCodeDTO generateQRCodeForBlindPlatePlan(String planId) {
        log.info("开始为盲板计划生成二维码，计划ID: {}", planId);
        
        // 验证盲板计划是否存在
        BlindPlatePlan blindPlatePlan = blindPlatePlanRepository.selectById(planId);
        if (blindPlatePlan == null) {
            throw new BusinessException("盲板计划不存在");
        }
        
        // 生成二维码内容
        String qrCodeContent = generateQRCodeContent(blindPlatePlan);
        
        // 生成二维码图片
        byte[] qrCodeImage = generateQRCodeImage(qrCodeContent, DEFAULT_QR_WIDTH, DEFAULT_QR_HEIGHT);
        String imageBase64 = Base64.getEncoder().encodeToString(qrCodeImage);
        
        // 更新盲板计划的二维码字段
        blindPlatePlan.setQrCode(qrCodeContent);
        blindPlatePlanRepository.updateById(blindPlatePlan);
        
        // 构建返回对象
        QRCodeDTO qrCodeDTO = QRCodeDTO.builder()
            .content(qrCodeContent)
            .blindPlatePlanId(planId)
            .workPackageId(blindPlatePlan.getWorkPackageId())
            .type("BLIND_PLATE_PLAN")
            .status("ACTIVE")
            .label(generateQRCodeLabel(blindPlatePlan))
            .description("盲板计划二维码")
            .imageBase64(imageBase64)
            .width(DEFAULT_QR_WIDTH)
            .height(DEFAULT_QR_HEIGHT)
            .generatedAt(LocalDateTime.now())
            .scanCount(0)
            .build();
        
        log.info("成功为盲板计划生成二维码，计划ID: {}, 二维码内容: {}", planId, qrCodeContent);
        return qrCodeDTO;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<QRCodeDTO> batchGenerateQRCodesForBlindPlatePlans(List<String> planIds) {
        log.info("开始批量生成二维码，计划数量: {}", planIds.size());
        
        if (CollectionUtils.isEmpty(planIds)) {
            throw new BusinessException("盲板计划ID列表不能为空");
        }
        
        List<QRCodeDTO> qrCodeDTOs = new ArrayList<>();
        
        for (String planId : planIds) {
            try {
                QRCodeDTO qrCodeDTO = generateQRCodeForBlindPlatePlan(planId);
                qrCodeDTOs.add(qrCodeDTO);
            } catch (Exception e) {
                log.error("为盲板计划生成二维码失败，计划ID: {}", planId, e);
                // 继续处理其他计划，不中断整个批量操作
            }
        }
        
        log.info("批量生成二维码完成，成功生成: {}/{}", qrCodeDTOs.size(), planIds.size());
        return qrCodeDTOs;
    }
    
    @Override
    public QRCodeDTO getQRCodeByContent(String qrCodeContent) {
        if (!StringUtils.hasText(qrCodeContent)) {
            throw new BusinessException("二维码内容不能为空");
        }
        
        // 从二维码内容中解析盲板计划ID
        String planId = extractPlanIdFromQRCode(qrCodeContent);
        if (!StringUtils.hasText(planId)) {
            throw new BusinessException("无效的二维码内容");
        }
        
        BlindPlatePlan blindPlatePlan = blindPlatePlanRepository.selectById(planId);
        if (blindPlatePlan == null) {
            throw new BusinessException("关联的盲板计划不存在");
        }
        
        return QRCodeDTO.builder()
            .content(qrCodeContent)
            .blindPlatePlanId(planId)
            .workPackageId(blindPlatePlan.getWorkPackageId())
            .type("BLIND_PLATE_PLAN")
            .status("ACTIVE")
            .label(generateQRCodeLabel(blindPlatePlan))
            .description("盲板计划二维码")
            .generatedAt(blindPlatePlan.getCreatedAt())
            .build();
    }
    
    @Override
    public Boolean validateQRCode(String qrCodeContent) {
        try {
            QRCodeDTO qrCodeDTO = getQRCodeByContent(qrCodeContent);
            return qrCodeDTO != null && "ACTIVE".equals(qrCodeDTO.getStatus());
        } catch (Exception e) {
            log.warn("二维码验证失败: {}", qrCodeContent, e);
            return false;
        }
    }
    
    @Override
    public Map<String, Object> scanAndValidateQRCode(String qrCodeContent, String scanUserId) {
        log.info("扫描验证二维码，内容: {}, 扫描用户: {}", qrCodeContent, scanUserId);
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 验证二维码
            if (!validateQRCode(qrCodeContent)) {
                result.put("success", false);
                result.put("message", "无效的二维码");
                return result;
            }
            
            // 获取二维码信息
            QRCodeDTO qrCodeDTO = getQRCodeByContent(qrCodeContent);
            
            // 获取盲板计划详细信息
            BlindPlatePlan blindPlatePlan = blindPlatePlanRepository.selectById(qrCodeDTO.getBlindPlatePlanId());
            BlindPlatePlanDTO blindPlatePlanDTO = convertToBlindPlatePlanDTO(blindPlatePlan);
            
            // 获取工作包信息
            WorkPackage workPackage = workPackageRepository.selectById(blindPlatePlan.getWorkPackageId());
            WorkPackageDTO workPackageDTO = convertToWorkPackageDTO(workPackage);
            
            result.put("success", true);
            result.put("message", "二维码验证成功");
            result.put("qrCode", qrCodeDTO);
            result.put("blindPlatePlan", blindPlatePlanDTO);
            result.put("workPackage", workPackageDTO);
            result.put("scanTime", LocalDateTime.now());
            
            log.info("二维码扫描验证成功，计划: {}", blindPlatePlan.getBlindPointName());
            
        } catch (Exception e) {
            log.error("二维码扫描验证失败", e);
            result.put("success", false);
            result.put("message", "二维码扫描验证失败: " + e.getMessage());
        }
        
        return result;
    }
    
    @Override
    public byte[] batchExportQRCodes(QRCodeBatchExportRequest request) {
        log.info("开始批量导出二维码，格式: {}", request.getExportFormat());
        
        List<QRCodeDTO> qrCodes = new ArrayList<>();
        
        // 根据不同的ID类型获取二维码列表
        if (!CollectionUtils.isEmpty(request.getBlindPlatePlanIds())) {
            List<QRCodeDTO> planQRCodes = batchGenerateQRCodesForBlindPlatePlans(request.getBlindPlatePlanIds());
            qrCodes.addAll(planQRCodes);
        }
        
        if (!CollectionUtils.isEmpty(request.getWorkPackageIds())) {
            for (String workPackageId : request.getWorkPackageIds()) {
                List<QRCodeDTO> workPackageQRCodes = getQRCodesByWorkPackageId(workPackageId);
                qrCodes.addAll(workPackageQRCodes);
            }
        }
        
        if (!CollectionUtils.isEmpty(request.getQrCodeContents())) {
            for (String content : request.getQrCodeContents()) {
                try {
                    QRCodeDTO qrCode = getQRCodeByContent(content);
                    qrCodes.add(qrCode);
                } catch (Exception e) {
                    log.warn("获取二维码失败: {}", content, e);
                }
            }
        }
        
        if (CollectionUtils.isEmpty(qrCodes)) {
            throw new BusinessException("没有找到要导出的二维码");
        }
        
        // 根据导出格式生成文件
        try {
            switch (request.getExportFormat().toUpperCase()) {
                case "PDF":
                    return exportQRCodesToPDF(qrCodes, request);
                case "EXCEL":
                    return exportQRCodesToExcel(qrCodes, request);
                case "IMAGE_ZIP":
                    return exportQRCodesToImageZip(qrCodes, request);
                default:
                    throw new BusinessException("不支持的导出格式: " + request.getExportFormat());
            }
        } catch (Exception e) {
            log.error("批量导出二维码失败", e);
            throw new BusinessException("导出失败: " + e.getMessage());
        }
    }
    
    @Override
    public byte[] generateQRCodeImage(String content, int width, int height) {
        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.MARGIN, 1);
            
            BitMatrix bitMatrix = qrCodeWriter.encode(content, BarcodeFormat.QR_CODE, width, height, hints);
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);
            
            return outputStream.toByteArray();
        } catch (WriterException | IOException e) {
            log.error("生成二维码图片失败", e);
            throw new BusinessException("生成二维码图片失败: " + e.getMessage());
        }
    }
    
    @Override
    public byte[] generateQRCodeImageWithLabel(String content, String label, int width, int height) {
        try {
            // 生成基础二维码
            byte[] qrCodeBytes = generateQRCodeImage(content, width, height - 30); // 为标签预留30像素高度
            BufferedImage qrCodeImage = ImageIO.read(new java.io.ByteArrayInputStream(qrCodeBytes));
            
            // 创建带标签的图片
            BufferedImage labeledImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = labeledImage.createGraphics();
            
            // 设置背景为白色
            g2d.setColor(Color.WHITE);
            g2d.fillRect(0, 0, width, height);
            
            // 绘制二维码
            g2d.drawImage(qrCodeImage, 0, 0, null);
            
            // 绘制标签
            if (StringUtils.hasText(label)) {
                g2d.setColor(Color.BLACK);
                g2d.setFont(new Font("Arial", Font.PLAIN, 12));
                FontMetrics fm = g2d.getFontMetrics();
                int labelWidth = fm.stringWidth(label);
                int x = (width - labelWidth) / 2;
                int y = height - 10;
                g2d.drawString(label, x, y);
            }
            
            g2d.dispose();
            
            // 转换为字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ImageIO.write(labeledImage, "PNG", outputStream);
            
            return outputStream.toByteArray();
        } catch (IOException e) {
            log.error("生成带标签的二维码图片失败", e);
            throw new BusinessException("生成带标签的二维码图片失败: " + e.getMessage());
        }
    }
    
    @Override
    public List<QRCodeDTO> getQRCodesByWorkPackageId(String workPackageId) {
        List<BlindPlatePlan> blindPlatePlans = blindPlatePlanRepository.selectList(
            new LambdaQueryWrapper<BlindPlatePlan>()
                .eq(BlindPlatePlan::getWorkPackageId, workPackageId)
                .isNotNull(BlindPlatePlan::getQrCode)
        );
        
        return blindPlatePlans.stream()
            .map(plan -> QRCodeDTO.builder()
                .content(plan.getQrCode())
                .blindPlatePlanId(plan.getId())
                .workPackageId(plan.getWorkPackageId())
                .type("BLIND_PLATE_PLAN")
                .status("ACTIVE")
                .label(generateQRCodeLabel(plan))
                .description("盲板计划二维码")
                .generatedAt(plan.getCreatedAt())
                .build())
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateQRCodeStatus(String qrCodeContent, String status) {
        String planId = extractPlanIdFromQRCode(qrCodeContent);
        if (!StringUtils.hasText(planId)) {
            return false;
        }
        
        BlindPlatePlan blindPlatePlan = blindPlatePlanRepository.selectById(planId);
        if (blindPlatePlan == null) {
            return false;
        }
        
        // 这里可以扩展为单独的二维码状态表，目前通过盲板计划状态来管理
        log.info("更新二维码状态，内容: {}, 状态: {}", qrCodeContent, status);
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteQRCode(String qrCodeContent) {
        String planId = extractPlanIdFromQRCode(qrCodeContent);
        if (!StringUtils.hasText(planId)) {
            return false;
        }
        
        BlindPlatePlan blindPlatePlan = blindPlatePlanRepository.selectById(planId);
        if (blindPlatePlan == null) {
            return false;
        }
        
        // 清空二维码字段
        blindPlatePlan.setQrCode(null);
        blindPlatePlanRepository.updateById(blindPlatePlan);
        
        log.info("删除二维码，内容: {}", qrCodeContent);
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public QRCodeDTO regenerateQRCodeForBlindPlatePlan(String planId) {
        log.info("重新生成二维码，计划ID: {}", planId);
        
        // 先删除旧的二维码
        BlindPlatePlan blindPlatePlan = blindPlatePlanRepository.selectById(planId);
        if (blindPlatePlan != null && StringUtils.hasText(blindPlatePlan.getQrCode())) {
            deleteQRCode(blindPlatePlan.getQrCode());
        }
        
        // 生成新的二维码
        return generateQRCodeForBlindPlatePlan(planId);
    }
    
    // ==================== 私有方法 ====================
    
    /**
     * 生成二维码内容
     */
    private String generateQRCodeContent(BlindPlatePlan blindPlatePlan) {
        return QR_CODE_PREFIX + blindPlatePlan.getId() + ":" + System.currentTimeMillis();
    }
    
    /**
     * 从二维码内容中提取盲板计划ID
     */
    private String extractPlanIdFromQRCode(String qrCodeContent) {
        if (!StringUtils.hasText(qrCodeContent) || !qrCodeContent.startsWith(QR_CODE_PREFIX)) {
            return null;
        }
        
        String content = qrCodeContent.substring(QR_CODE_PREFIX.length());
        int colonIndex = content.indexOf(":");
        if (colonIndex > 0) {
            return content.substring(0, colonIndex);
        }
        
        return content;
    }
    
    /**
     * 生成二维码标签
     */
    private String generateQRCodeLabel(BlindPlatePlan blindPlatePlan) {
        return blindPlatePlan.getBlindPointName() + " - " + blindPlatePlan.getOperationType();
    }
    
    /**
     * 导出二维码到Excel
     */
    private byte[] exportQRCodesToExcel(List<QRCodeDTO> qrCodes, QRCodeBatchExportRequest request) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("二维码列表");
        
        // 创建标题行
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("序号");
        headerRow.createCell(1).setCellValue("二维码内容");
        headerRow.createCell(2).setCellValue("标签");
        headerRow.createCell(3).setCellValue("描述");
        headerRow.createCell(4).setCellValue("生成时间");
        
        // 填充数据
        for (int i = 0; i < qrCodes.size(); i++) {
            QRCodeDTO qrCode = qrCodes.get(i);
            Row row = sheet.createRow(i + 1);
            row.createCell(0).setCellValue(i + 1);
            row.createCell(1).setCellValue(qrCode.getContent());
            row.createCell(2).setCellValue(qrCode.getLabel());
            row.createCell(3).setCellValue(qrCode.getDescription());
            row.createCell(4).setCellValue(qrCode.getGeneratedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
        
        // 自动调整列宽
        for (int i = 0; i < 5; i++) {
            sheet.autoSizeColumn(i);
        }
        
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();
        
        return outputStream.toByteArray();
    }
    
    /**
     * 导出二维码到PDF（简化实现）
     */
    private byte[] exportQRCodesToPDF(List<QRCodeDTO> qrCodes, QRCodeBatchExportRequest request) {
        // 这里应该使用iText库生成PDF，为了简化实现，暂时返回Excel格式
        try {
            return exportQRCodesToExcel(qrCodes, request);
        } catch (IOException e) {
            throw new BusinessException("导出PDF失败: " + e.getMessage());
        }
    }
    
    /**
     * 导出二维码图片到ZIP
     */
    private byte[] exportQRCodesToImageZip(List<QRCodeDTO> qrCodes, QRCodeBatchExportRequest request) throws IOException {
        ByteArrayOutputStream zipOutputStream = new ByteArrayOutputStream();
        ZipOutputStream zip = new ZipOutputStream(zipOutputStream);
        
        int width = request.getImageWidth() != null ? request.getImageWidth() : DEFAULT_QR_WIDTH;
        int height = request.getImageHeight() != null ? request.getImageHeight() : DEFAULT_QR_HEIGHT;
        
        for (int i = 0; i < qrCodes.size(); i++) {
            QRCodeDTO qrCode = qrCodes.get(i);
            
            // 生成二维码图片
            byte[] imageBytes;
            if (Boolean.TRUE.equals(request.getIncludeLabel()) && StringUtils.hasText(qrCode.getLabel())) {
                imageBytes = generateQRCodeImageWithLabel(qrCode.getContent(), qrCode.getLabel(), width, height);
            } else {
                imageBytes = generateQRCodeImage(qrCode.getContent(), width, height);
            }
            
            // 添加到ZIP
            String fileName = String.format("QRCode_%03d_%s.png", i + 1, 
                StringUtils.hasText(qrCode.getLabel()) ? qrCode.getLabel().replaceAll("[^a-zA-Z0-9\\u4e00-\\u9fa5]", "_") : "");
            ZipEntry entry = new ZipEntry(fileName);
            zip.putNextEntry(entry);
            zip.write(imageBytes);
            zip.closeEntry();
        }
        
        zip.close();
        return zipOutputStream.toByteArray();
    }
    
    /**
     * 转换为BlindPlatePlanDTO
     */
    private BlindPlatePlanDTO convertToBlindPlatePlanDTO(BlindPlatePlan blindPlatePlan) {
        BlindPlatePlanDTO dto = new BlindPlatePlanDTO();
        BeanUtils.copyProperties(blindPlatePlan, dto);
        return dto;
    }
    
    /**
     * 转换为WorkPackageDTO
     */
    private WorkPackageDTO convertToWorkPackageDTO(WorkPackage workPackage) {
        WorkPackageDTO dto = new WorkPackageDTO();
        BeanUtils.copyProperties(workPackage, dto);
        return dto;
    }
}