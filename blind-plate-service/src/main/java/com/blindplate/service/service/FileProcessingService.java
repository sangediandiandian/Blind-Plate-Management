package com.blindplate.service.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件处理服务接口
 * 处理多格式文档的上传、转换和预览
 */
public interface FileProcessingService {
    
    /**
     * 上传并处理文档文件
     * @param file 上传的文件
     * @param organizationId 组织ID
     * @param diagramId 流程图ID（可选）
     * @return 处理结果信息
     */
    FileProcessingResult uploadAndProcessFile(MultipartFile file, String organizationId, String diagramId);
    
    /**
     * 转换文档为SVG格式
     * @param fileUrl 文件URL
     * @param fileType 文件类型
     * @return SVG数据
     */
    String convertToSvg(String fileUrl, String fileType);
    
    /**
     * 生成文件预览URL
     * @param fileUrl 原始文件URL
     * @param fileType 文件类型
     * @return 预览URL
     */
    String generatePreviewUrl(String fileUrl, String fileType);
    
    /**
     * 检查文件类型是否支持
     * @param fileType 文件类型
     * @return 是否支持
     */
    boolean isSupportedFileType(String fileType);
    
    /**
     * 获取支持的文件类型列表
     * @return 支持的文件类型数组
     */
    String[] getSupportedFileTypes();
    
    /**
     * 删除文件
     * @param fileUrl 文件URL
     * @return 是否删除成功
     */
    boolean deleteFile(String fileUrl);
}