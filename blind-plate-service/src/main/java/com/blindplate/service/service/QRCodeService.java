package com.blindplate.service.service;

import com.blindplate.service.dto.QRCodeDTO;
import com.blindplate.service.dto.QRCodeBatchExportRequest;

import java.util.List;
import java.util.Map;

/**
 * 二维码服务接口
 * 处理二维码的生成、管理和验证功能
 */
public interface QRCodeService {
    
    /**
     * 为盲板计划生成二维码
     * @param planId 盲板计划ID
     * @return 二维码信息
     */
    QRCodeDTO generateQRCodeForBlindPlatePlan(String planId);
    
    /**
     * 批量为盲板计划生成二维码
     * @param planIds 盲板计划ID列表
     * @return 二维码信息列表
     */
    List<QRCodeDTO> batchGenerateQRCodesForBlindPlatePlans(List<String> planIds);
    
    /**
     * 根据二维码内容获取二维码信息
     * @param qrCodeContent 二维码内容
     * @return 二维码信息
     */
    QRCodeDTO getQRCodeByContent(String qrCodeContent);
    
    /**
     * 验证二维码是否有效
     * @param qrCodeContent 二维码内容
     * @return 验证结果
     */
    Boolean validateQRCode(String qrCodeContent);
    
    /**
     * 扫描验证二维码并返回关联的盲板计划信息
     * @param qrCodeContent 二维码内容
     * @param scanUserId 扫描用户ID
     * @return 盲板计划信息
     */
    Map<String, Object> scanAndValidateQRCode(String qrCodeContent, String scanUserId);
    
    /**
     * 批量导出二维码
     * @param request 批量导出请求
     * @return 导出文件的字节数组
     */
    byte[] batchExportQRCodes(QRCodeBatchExportRequest request);
    
    /**
     * 生成二维码图片
     * @param content 二维码内容
     * @param width 图片宽度
     * @param height 图片高度
     * @return 二维码图片字节数组
     */
    byte[] generateQRCodeImage(String content, int width, int height);
    
    /**
     * 生成带标签的二维码图片
     * @param content 二维码内容
     * @param label 标签文本
     * @param width 图片宽度
     * @param height 图片高度
     * @return 二维码图片字节数组
     */
    byte[] generateQRCodeImageWithLabel(String content, String label, int width, int height);
    
    /**
     * 根据工作包ID获取所有二维码
     * @param workPackageId 工作包ID
     * @return 二维码列表
     */
    List<QRCodeDTO> getQRCodesByWorkPackageId(String workPackageId);
    
    /**
     * 更新二维码状态
     * @param qrCodeContent 二维码内容
     * @param status 新状态
     * @return 更新结果
     */
    Boolean updateQRCodeStatus(String qrCodeContent, String status);
    
    /**
     * 删除二维码
     * @param qrCodeContent 二维码内容
     * @return 删除结果
     */
    Boolean deleteQRCode(String qrCodeContent);
    
    /**
     * 重新生成二维码
     * @param planId 盲板计划ID
     * @return 新的二维码信息
     */
    QRCodeDTO regenerateQRCodeForBlindPlatePlan(String planId);
}