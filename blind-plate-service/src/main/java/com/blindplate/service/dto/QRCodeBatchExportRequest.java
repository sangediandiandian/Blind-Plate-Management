package com.blindplate.service.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

/**
 * 二维码批量导出请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QRCodeBatchExportRequest {
    
    /**
     * 工作包ID列表
     */
    private List<String> workPackageIds;
    
    /**
     * 盲板计划ID列表
     */
    private List<String> blindPlatePlanIds;
    
    /**
     * 二维码内容列表
     */
    private List<String> qrCodeContents;
    
    /**
     * 导出格式：PDF, EXCEL, IMAGE_ZIP
     */
    private String exportFormat;
    
    /**
     * 二维码图片宽度
     */
    private Integer imageWidth;
    
    /**
     * 二维码图片高度
     */
    private Integer imageHeight;
    
    /**
     * 是否包含标签
     */
    private Boolean includeLabel;
    
    /**
     * 每页二维码数量（PDF格式时使用）
     */
    private Integer qrCodesPerPage;
    
    /**
     * 页面布局：GRID-网格布局，LIST-列表布局
     */
    private String pageLayout;
    
    /**
     * 是否包含盲板计划详细信息
     */
    private Boolean includeDetails;
    
    /**
     * 文件名前缀
     */
    private String fileNamePrefix;
    
    /**
     * 导出用户ID
     */
    private String exportUserId;
    
    /**
     * 导出用户姓名
     */
    private String exportUserName;
}