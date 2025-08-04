package com.blindplate.service.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.batik.transcoder.TranscoderInput;
import org.apache.batik.transcoder.TranscoderOutput;
import org.apache.fop.svg.PDFTranscoder;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.StringReader;

/**
 * SVG转PDF工具类
 * 使用Apache Batik库进行SVG到PDF的转换
 */
@Slf4j
@Component
public class SvgToPdfConverter {
    
    /**
     * 将SVG数据转换为PDF字节数组
     * 
     * @param svgData SVG数据字符串
     * @return PDF字节数组
     * @throws Exception 转换异常
     */
    public byte[] convert(String svgData) throws Exception {
        log.debug("Starting SVG to PDF conversion");
        
        if (svgData == null || svgData.trim().isEmpty()) {
            throw new IllegalArgumentException("SVG数据不能为空");
        }
        
        try {
            // 创建PDF转换器
            PDFTranscoder transcoder = new PDFTranscoder();
            
            // 设置转换参数
            transcoder.addTranscodingHint(PDFTranscoder.KEY_PIXEL_UNIT_TO_MILLIMETER, 0.264583f);
            
            // 创建输入源
            TranscoderInput input = new TranscoderInput(new StringReader(svgData));
            
            // 创建输出流
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            TranscoderOutput output = new TranscoderOutput(outputStream);
            
            // 执行转换
            transcoder.transcode(input, output);
            
            byte[] pdfData = outputStream.toByteArray();
            outputStream.close();
            
            log.debug("SVG to PDF conversion completed, PDF size: {} bytes", pdfData.length);
            return pdfData;
            
        } catch (Exception e) {
            log.error("SVG to PDF conversion failed", e);
            throw new Exception("SVG转PDF失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 将SVG数据转换为PDF字节数组（带自定义尺寸）
     * 
     * @param svgData SVG数据字符串
     * @param width PDF宽度（毫米）
     * @param height PDF高度（毫米）
     * @return PDF字节数组
     * @throws Exception 转换异常
     */
    public byte[] convert(String svgData, float width, float height) throws Exception {
        log.debug("Starting SVG to PDF conversion with custom size: {}x{} mm", width, height);
        
        if (svgData == null || svgData.trim().isEmpty()) {
            throw new IllegalArgumentException("SVG数据不能为空");
        }
        
        try {
            // 创建PDF转换器
            PDFTranscoder transcoder = new PDFTranscoder();
            
            // 设置转换参数
            transcoder.addTranscodingHint(PDFTranscoder.KEY_PIXEL_UNIT_TO_MILLIMETER, 0.264583f);
            transcoder.addTranscodingHint(PDFTranscoder.KEY_WIDTH, width);
            transcoder.addTranscodingHint(PDFTranscoder.KEY_HEIGHT, height);
            
            // 创建输入源
            TranscoderInput input = new TranscoderInput(new StringReader(svgData));
            
            // 创建输出流
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            TranscoderOutput output = new TranscoderOutput(outputStream);
            
            // 执行转换
            transcoder.transcode(input, output);
            
            byte[] pdfData = outputStream.toByteArray();
            outputStream.close();
            
            log.debug("SVG to PDF conversion completed, PDF size: {} bytes", pdfData.length);
            return pdfData;
            
        } catch (Exception e) {
            log.error("SVG to PDF conversion failed", e);
            throw new Exception("SVG转PDF失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 验证SVG数据格式
     * 
     * @param svgData SVG数据字符串
     * @return 是否为有效的SVG格式
     */
    public boolean isValidSvg(String svgData) {
        if (svgData == null || svgData.trim().isEmpty()) {
            return false;
        }
        
        String trimmedData = svgData.trim();
        return trimmedData.startsWith("<svg") && trimmedData.contains("</svg>");
    }
    
    /**
     * 预处理SVG数据，确保格式正确
     * 
     * @param svgData 原始SVG数据
     * @return 处理后的SVG数据
     */
    public String preprocessSvg(String svgData) {
        if (svgData == null || svgData.trim().isEmpty()) {
            return svgData;
        }
        
        String processedData = svgData.trim();
        
        // 确保SVG标签包含必要的命名空间
        if (!processedData.contains("xmlns=\"http://www.w3.org/2000/svg\"")) {
            processedData = processedData.replaceFirst("<svg", 
                "<svg xmlns=\"http://www.w3.org/2000/svg\"");
        }
        
        // 确保SVG标签包含版本信息
        if (!processedData.contains("version=")) {
            processedData = processedData.replaceFirst("<svg", 
                "<svg version=\"1.1\"");
        }
        
        return processedData;
    }
}