package com.blindplate.service.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * 二维码数据传输对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QRCodeDTO {
    
    /**
     * 二维码内容
     */
    private String content;
    
    /**
     * 关联的盲板计划ID
     */
    private String blindPlatePlanId;
    
    /**
     * 关联的工作包ID
     */
    private String workPackageId;
    
    /**
     * 二维码类型：BLIND_PLATE_PLAN-盲板计划
     */
    private String type;
    
    /**
     * 二维码状态：ACTIVE-有效，INACTIVE-无效，EXPIRED-已过期
     */
    private String status;
    
    /**
     * 二维码标签（用于打印显示）
     */
    private String label;
    
    /**
     * 二维码描述
     */
    private String description;
    
    /**
     * 二维码图片Base64编码
     */
    private String imageBase64;
    
    /**
     * 二维码图片URL
     */
    private String imageUrl;
    
    /**
     * 二维码宽度
     */
    private Integer width;
    
    /**
     * 二维码高度
     */
    private Integer height;
    
    /**
     * 生成时间
     */
    private LocalDateTime generatedAt;
    
    /**
     * 过期时间
     */
    private LocalDateTime expiresAt;
    
    /**
     * 最后扫描时间
     */
    private LocalDateTime lastScannedAt;
    
    /**
     * 扫描次数
     */
    private Integer scanCount;
    
    /**
     * 创建人
     */
    private String createdBy;
    
    /**
     * 创建人姓名
     */
    private String createdByName;
    
    /**
     * 关联的盲板计划信息（非数据库字段）
     */
    private BlindPlatePlanDTO blindPlatePlan;
    
    /**
     * 关联的工作包信息（非数据库字段）
     */
    private WorkPackageDTO workPackage;
}