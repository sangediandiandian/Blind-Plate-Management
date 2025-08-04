package com.blindplate.service.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * SvgToPdfConverter单元测试
 */
class SvgToPdfConverterTest {
    
    private SvgToPdfConverter svgToPdfConverter;
    
    @BeforeEach
    void setUp() {
        svgToPdfConverter = new SvgToPdfConverter();
    }
    
    @Test
    void testConvert_ValidSvg() throws Exception {
        // Given
        String validSvg = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<svg xmlns=\"http://www.w3.org/2000/svg\" version=\"1.1\" width=\"200\" height=\"200\">\n" +
                "  <rect x=\"10\" y=\"10\" width=\"100\" height=\"100\" fill=\"blue\"/>\n" +
                "  <circle cx=\"150\" cy=\"60\" r=\"40\" fill=\"red\"/>\n" +
                "</svg>";
        
        // When
        byte[] pdfData = svgToPdfConverter.convert(validSvg);
        
        // Then
        assertNotNull(pdfData);
        assertTrue(pdfData.length > 0);
        // PDF文件应该以PDF标识符开头
        String pdfHeader = new String(pdfData, 0, Math.min(4, pdfData.length));
        assertEquals("%PDF", pdfHeader);
    }
    
    @Test
    void testConvert_WithCustomSize() throws Exception {
        // Given
        String validSvg = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<svg xmlns=\"http://www.w3.org/2000/svg\" version=\"1.1\" width=\"200\" height=\"200\">\n" +
                "  <rect x=\"10\" y=\"10\" width=\"100\" height=\"100\" fill=\"blue\"/>\n" +
                "</svg>";
        float width = 210f; // A4宽度（毫米）
        float height = 297f; // A4高度（毫米）
        
        // When
        byte[] pdfData = svgToPdfConverter.convert(validSvg, width, height);
        
        // Then
        assertNotNull(pdfData);
        assertTrue(pdfData.length > 0);
        String pdfHeader = new String(pdfData, 0, Math.min(4, pdfData.length));
        assertEquals("%PDF", pdfHeader);
    }
    
    @Test
    void testConvert_EmptySvg() {
        // Given
        String emptySvg = "";
        
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> svgToPdfConverter.convert(emptySvg));
        assertEquals("SVG数据不能为空", exception.getMessage());
    }
    
    @Test
    void testConvert_NullSvg() {
        // Given
        String nullSvg = null;
        
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> svgToPdfConverter.convert(nullSvg));
        assertEquals("SVG数据不能为空", exception.getMessage());
    }
    
    @Test
    void testConvert_InvalidSvg() {
        // Given
        String invalidSvg = "<invalid>not svg</invalid>";
        
        // When & Then
        Exception exception = assertThrows(Exception.class, 
            () -> svgToPdfConverter.convert(invalidSvg));
        assertTrue(exception.getMessage().contains("SVG转PDF失败"));
    }
    
    @Test
    void testIsValidSvg_ValidSvg() {
        // Given
        String validSvg = "<svg xmlns=\"http://www.w3.org/2000/svg\"><rect/></svg>";
        
        // When
        boolean result = svgToPdfConverter.isValidSvg(validSvg);
        
        // Then
        assertTrue(result);
    }
    
    @Test
    void testIsValidSvg_InvalidSvg() {
        // Given
        String invalidSvg = "<div>not svg</div>";
        
        // When
        boolean result = svgToPdfConverter.isValidSvg(invalidSvg);
        
        // Then
        assertFalse(result);
    }
    
    @Test
    void testIsValidSvg_EmptySvg() {
        // Given
        String emptySvg = "";
        
        // When
        boolean result = svgToPdfConverter.isValidSvg(emptySvg);
        
        // Then
        assertFalse(result);
    }
    
    @Test
    void testIsValidSvg_NullSvg() {
        // Given
        String nullSvg = null;
        
        // When
        boolean result = svgToPdfConverter.isValidSvg(nullSvg);
        
        // Then
        assertFalse(result);
    }
    
    @Test
    void testPreprocessSvg_AddNamespace() {
        // Given
        String svgWithoutNamespace = "<svg version=\"1.1\"><rect/></svg>";
        
        // When
        String result = svgToPdfConverter.preprocessSvg(svgWithoutNamespace);
        
        // Then
        assertTrue(result.contains("xmlns=\"http://www.w3.org/2000/svg\""));
    }
    
    @Test
    void testPreprocessSvg_AddVersion() {
        // Given
        String svgWithoutVersion = "<svg xmlns=\"http://www.w3.org/2000/svg\"><rect/></svg>";
        
        // When
        String result = svgToPdfConverter.preprocessSvg(svgWithoutVersion);
        
        // Then
        assertTrue(result.contains("version=\"1.1\""));
    }
    
    @Test
    void testPreprocessSvg_AlreadyComplete() {
        // Given
        String completeSvg = "<svg xmlns=\"http://www.w3.org/2000/svg\" version=\"1.1\"><rect/></svg>";
        
        // When
        String result = svgToPdfConverter.preprocessSvg(completeSvg);
        
        // Then
        assertEquals(completeSvg, result);
    }
    
    @Test
    void testPreprocessSvg_EmptyInput() {
        // Given
        String emptySvg = "";
        
        // When
        String result = svgToPdfConverter.preprocessSvg(emptySvg);
        
        // Then
        assertEquals(emptySvg, result);
    }
    
    @Test
    void testPreprocessSvg_NullInput() {
        // Given
        String nullSvg = null;
        
        // When
        String result = svgToPdfConverter.preprocessSvg(nullSvg);
        
        // Then
        assertEquals(nullSvg, result);
    }
    
    @Test
    void testPreprocessSvg_WithWhitespace() {
        // Given
        String svgWithWhitespace = "  \n  <svg><rect/></svg>  \n  ";
        
        // When
        String result = svgToPdfConverter.preprocessSvg(svgWithWhitespace);
        
        // Then
        assertTrue(result.startsWith("<svg"));
        assertTrue(result.endsWith("</svg>"));
        assertTrue(result.contains("xmlns=\"http://www.w3.org/2000/svg\""));
        assertTrue(result.contains("version=\"1.1\""));
    }
}