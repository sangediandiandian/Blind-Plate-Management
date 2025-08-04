package com.blindplate.service.service;

import com.blindplate.service.dto.FileProcessingResult;
import com.blindplate.service.service.impl.FileProcessingServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 文件处理服务集成测试
 */
class FileProcessingServiceTest {
    
    private FileProcessingService fileProcessingService;
    
    @TempDir
    Path tempDir;
    
    @BeforeEach
    void setUp() {
        fileProcessingService = new FileProcessingServiceImpl();
        // 设置临时上传路径
        ReflectionTestUtils.setField(fileProcessingService, "uploadPath", tempDir.toString());
        ReflectionTestUtils.setField(fileProcessingService, "previewBaseUrl", "http://localhost:8080/api/files/preview");
    }
    
    @Test
    void testUploadAndProcessFile_SvgFile() throws IOException {
        // Given
        String svgContent = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<svg xmlns=\"http://www.w3.org/2000/svg\" version=\"1.1\" width=\"200\" height=\"200\">\n" +
                "  <rect x=\"10\" y=\"10\" width=\"100\" height=\"100\" fill=\"blue\"/>\n" +
                "</svg>";
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.svg", "image/svg+xml", svgContent.getBytes());
        
        // When
        FileProcessingResult result = fileProcessingService.uploadAndProcessFile(file, "org1", null);
        
        // Then
        assertNotNull(result);
        assertEquals(FileProcessingResult.ProcessingStatus.SUCCESS, result.getStatus());
        assertEquals("test.svg", result.getFileName());
        assertEquals("svg", result.getFileType());
        assertEquals(file.getSize(), result.getFileSize());
        assertNotNull(result.getOriginalFileUrl());
        assertNotNull(result.getPreviewUrl());
        assertNotNull(result.getSvgData());
        assertTrue(result.getSvgData().contains("<svg"));
        
        // 验证文件已保存
        assertTrue(Files.exists(Path.of(result.getOriginalFileUrl())));
    }
    
    @Test
    void testUploadAndProcessFile_ImageFile() throws IOException {
        // Given
        byte[] imageData = createTestImageData();
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.png", "image/png", imageData);
        
        // When
        FileProcessingResult result = fileProcessingService.uploadAndProcessFile(file, "org1", null);
        
        // Then
        assertNotNull(result);
        assertEquals(FileProcessingResult.ProcessingStatus.SUCCESS, result.getStatus());
        assertEquals("test.png", result.getFileName());
        assertEquals("png", result.getFileType());
        assertEquals(file.getSize(), result.getFileSize());
        assertNotNull(result.getOriginalFileUrl());
        assertNotNull(result.getPreviewUrl());
        assertNotNull(result.getSvgData());
        assertTrue(result.getSvgData().contains("<svg"));
        assertTrue(result.getSvgData().contains("data:image/png;base64"));
        
        // 验证文件已保存
        assertTrue(Files.exists(Path.of(result.getOriginalFileUrl())));
    }
    
    @Test
    void testUploadAndProcessFile_PdfFile() throws IOException {
        // Given
        byte[] pdfData = createTestPdfData();
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.pdf", "application/pdf", pdfData);
        
        // When
        FileProcessingResult result = fileProcessingService.uploadAndProcessFile(file, "org1", null);
        
        // Then
        assertNotNull(result);
        assertEquals(FileProcessingResult.ProcessingStatus.SUCCESS, result.getStatus());
        assertEquals("test.pdf", result.getFileName());
        assertEquals("pdf", result.getFileType());
        assertEquals(file.getSize(), result.getFileSize());
        assertNotNull(result.getOriginalFileUrl());
        assertNotNull(result.getPreviewUrl());
        assertNotNull(result.getSvgData());
        assertTrue(result.getSvgData().contains("<svg"));
        assertTrue(result.getSvgData().contains("PDF文件"));
        
        // 验证文件已保存
        assertTrue(Files.exists(Path.of(result.getOriginalFileUrl())));
    }
    
    @Test
    void testUploadAndProcessFile_UnsupportedFile() {
        // Given
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.exe", "application/octet-stream", "fake exe content".getBytes());
        
        // When
        FileProcessingResult result = fileProcessingService.uploadAndProcessFile(file, "org1", null);
        
        // Then
        assertNotNull(result);
        assertEquals(FileProcessingResult.ProcessingStatus.UNSUPPORTED, result.getStatus());
        assertEquals("test.exe", result.getFileName());
        assertEquals("exe", result.getFileType());
        assertNotNull(result.getErrorMessage());
        assertTrue(result.getErrorMessage().contains("不支持的文件类型"));
    }
    
    @Test
    void testUploadAndProcessFile_EmptyFile() {
        // Given
        MockMultipartFile file = new MockMultipartFile(
                "file", "empty.txt", "text/plain", new byte[0]);
        
        // When & Then
        assertThrows(Exception.class, () -> {
            fileProcessingService.uploadAndProcessFile(file, "org1", null);
        });
    }
    
    @Test
    void testConvertToSvg_SvgFile() throws IOException {
        // Given
        String svgContent = "<svg xmlns=\"http://www.w3.org/2000/svg\"><rect/></svg>";
        Path svgFile = tempDir.resolve("test.svg");
        Files.write(svgFile, svgContent.getBytes());
        
        // When
        String result = fileProcessingService.convertToSvg(svgFile.toString(), "svg");
        
        // Then
        assertNotNull(result);
        assertEquals(svgContent, result);
    }
    
    @Test
    void testConvertToSvg_ImageFile() throws IOException {
        // Given
        byte[] imageData = createTestImageData();
        Path imageFile = tempDir.resolve("test.png");
        Files.write(imageFile, imageData);
        
        // When
        String result = fileProcessingService.convertToSvg(imageFile.toString(), "png");
        
        // Then
        assertNotNull(result);
        assertTrue(result.contains("<svg"));
        assertTrue(result.contains("xmlns=\"http://www.w3.org/2000/svg\""));
        assertTrue(result.contains("data:image/png;base64"));
    }
    
    @Test
    void testConvertToSvg_UnsupportedType() {
        // Given
        String fileUrl = tempDir.resolve("test.exe").toString();
        
        // When & Then
        assertThrows(Exception.class, () -> {
            fileProcessingService.convertToSvg(fileUrl, "exe");
        });
    }
    
    @Test
    void testGeneratePreviewUrl() {
        // Given
        String fileUrl = tempDir.resolve("test_20241203_12345678.png").toString();
        String fileType = "png";
        
        // When
        String previewUrl = fileProcessingService.generatePreviewUrl(fileUrl, fileType);
        
        // Then
        assertNotNull(previewUrl);
        assertTrue(previewUrl.contains("test_20241203_12345678.png"));
        assertTrue(previewUrl.contains("type=png"));
        assertTrue(previewUrl.startsWith("http://localhost:8080/api/files/preview"));
    }
    
    @Test
    void testIsSupportedFileType() {
        // Test supported types
        assertTrue(fileProcessingService.isSupportedFileType("pdf"));
        assertTrue(fileProcessingService.isSupportedFileType("jpg"));
        assertTrue(fileProcessingService.isSupportedFileType("PNG"));
        assertTrue(fileProcessingService.isSupportedFileType("svg"));
        assertTrue(fileProcessingService.isSupportedFileType("dwg"));
        
        // Test unsupported types
        assertFalse(fileProcessingService.isSupportedFileType("exe"));
        assertFalse(fileProcessingService.isSupportedFileType("doc"));
        assertFalse(fileProcessingService.isSupportedFileType(""));
        assertFalse(fileProcessingService.isSupportedFileType(null));
    }
    
    @Test
    void testGetSupportedFileTypes() {
        // When
        String[] supportedTypes = fileProcessingService.getSupportedFileTypes();
        
        // Then
        assertNotNull(supportedTypes);
        assertTrue(supportedTypes.length > 0);
        assertTrue(java.util.Arrays.asList(supportedTypes).contains("pdf"));
        assertTrue(java.util.Arrays.asList(supportedTypes).contains("jpg"));
        assertTrue(java.util.Arrays.asList(supportedTypes).contains("svg"));
    }
    
    @Test
    void testDeleteFile() throws IOException {
        // Given
        Path testFile = tempDir.resolve("test_delete.txt");
        Files.write(testFile, "test content".getBytes());
        assertTrue(Files.exists(testFile));
        
        // When
        boolean deleted = fileProcessingService.deleteFile(testFile.toString());
        
        // Then
        assertTrue(deleted);
        assertFalse(Files.exists(testFile));
    }
    
    @Test
    void testDeleteFile_NonExistentFile() {
        // Given
        String nonExistentFile = tempDir.resolve("non_existent.txt").toString();
        
        // When
        boolean deleted = fileProcessingService.deleteFile(nonExistentFile);
        
        // Then
        assertFalse(deleted);
    }
    
    /**
     * 创建测试用的图片数据
     */
    private byte[] createTestImageData() {
        // 创建一个简单的PNG文件头（简化版本）
        return new byte[]{
            (byte)0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, // PNG signature
            0x00, 0x00, 0x00, 0x0D, // IHDR chunk length
            0x49, 0x48, 0x44, 0x52, // IHDR
            0x00, 0x00, 0x00, 0x01, // width = 1
            0x00, 0x00, 0x00, 0x01, // height = 1
            0x08, 0x02, 0x00, 0x00, 0x00, // bit depth, color type, compression, filter, interlace
            (byte)0x90, 0x77, 0x53, (byte)0xDE, // CRC
            0x00, 0x00, 0x00, 0x00, // IEND chunk length
            0x49, 0x45, 0x4E, 0x44, // IEND
            (byte)0xAE, 0x42, 0x60, (byte)0x82 // CRC
        };
    }
    
    /**
     * 创建测试用的PDF数据
     */
    private byte[] createTestPdfData() {
        // 创建一个最简单的PDF文件
        String pdfContent = "%PDF-1.4\n" +
                "1 0 obj\n" +
                "<<\n" +
                "/Type /Catalog\n" +
                "/Pages 2 0 R\n" +
                ">>\n" +
                "endobj\n" +
                "2 0 obj\n" +
                "<<\n" +
                "/Type /Pages\n" +
                "/Kids [3 0 R]\n" +
                "/Count 1\n" +
                ">>\n" +
                "endobj\n" +
                "3 0 obj\n" +
                "<<\n" +
                "/Type /Page\n" +
                "/Parent 2 0 R\n" +
                "/MediaBox [0 0 612 792]\n" +
                ">>\n" +
                "endobj\n" +
                "xref\n" +
                "0 4\n" +
                "0000000000 65535 f \n" +
                "0000000009 00000 n \n" +
                "0000000074 00000 n \n" +
                "0000000120 00000 n \n" +
                "trailer\n" +
                "<<\n" +
                "/Size 4\n" +
                "/Root 1 0 R\n" +
                ">>\n" +
                "startxref\n" +
                "202\n" +
                "%%EOF";
        return pdfContent.getBytes();
    }
}