package com.blindplate.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件处理结果DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileProcessingResult {
    
    /**
     * 原始文件URL
     */
    private String originalFileUrl;
    
    /**
     * 文件类型
     */
    private String fileType;
    
    /**
     * 文件大小（字节）
     */
    private Long fileSize;
    
    /**
     * 文件名
     */
    private String fileName;
    
    /**
     * 预览URL
     */
    private String previewUrl;
    
    /**
     * SVG数据（如果转换成功）
     */
    private String svgData;
    
    /**
     * 处理状态
     */
    private ProcessingStatus status;
    
    /**
     * 错误信息（如果处理失败）
     */
    private String errorMessage;
    
    /**
     * 处理时间戳
     */
    private Long timestamp;
    
    /**
     * 处理状态枚举
     */
    public enum ProcessingStatus {
        SUCCESS,        // 处理成功
        PARTIAL_SUCCESS, // 部分成功（如上传成功但转换失败）
        FAILED,         // 处理失败
        UNSUPPORTED     // 不支持的文件类型
    }
}