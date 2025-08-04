package com.blindplate.service.integration;

import com.blindplate.service.util.SvgToPdfConverter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 流程图转换功能集成测试
 * 测试SVG到PDF转换、文件处理和预览功能
 */
@SpringBootTest
@ActiveProfiles("test")
class DiagramConversionIntegrationTest {
    
    private SvgToPdfConverter svgToPdfConverter;
    
    @TempDir
    Path tempDir;
    
    @BeforeEach
    void setUp() {
        svgToPdfConverter = new SvgToPdfConverter();
    }
    
    @Test
    void testSvgToPdfConversion_CompleteWorkflow() throws Exception {
        // Given - 创建一个复杂的SVG流程图
        String complexSvg = createComplexProcessDiagramSvg();
        
        // When - 转换为PDF
        byte[] pdfData = svgToPdfConverter.convert(complexSvg);
        
        // Then - 验证PDF生成成功
        assertNotNull(pdfData);
        assertTrue(pdfData.length > 0);
        
        // 验证PDF文件头
        String pdfHeader = new String(pdfData, 0, Math.min(4, pdfData.length));
        assertEquals("%PDF", pdfHeader);
        
        // 保存PDF文件用于验证
        Path pdfFile = tempDir.resolve("test_diagram.pdf");
        Files.write(pdfFile, pdfData);
        assertTrue(Files.exists(pdfFile));
        assertTrue(Files.size(pdfFile) > 0);
    }
    
    @Test
    void testSvgToPdfConversion_WithCustomSize() throws Exception {
        // Given - 创建SVG并指定自定义尺寸
        String svgData = createStandardProcessDiagramSvg();
        float width = 210f; // A4宽度
        float height = 297f; // A4高度
        
        // When - 使用自定义尺寸转换
        byte[] pdfData = svgToPdfConverter.convert(svgData, width, height);
        
        // Then - 验证转换成功
        assertNotNull(pdfData);
        assertTrue(pdfData.length > 0);
        
        // 验证PDF格式
        String pdfHeader = new String(pdfData, 0, Math.min(4, pdfData.length));
        assertEquals("%PDF", pdfHeader);
    }
    
    @Test
    void testSvgValidation_ValidFormats() {
        // Test valid SVG formats
        String validSvg1 = "<svg xmlns=\"http://www.w3.org/2000/svg\"><rect/></svg>";
        String validSvg2 = "<?xml version=\"1.0\"?><svg><circle/></svg>";
        String validSvg3 = "<svg version=\"1.1\"><path d=\"M10,10 L20,20\"/></svg>";
        
        assertTrue(svgToPdfConverter.isValidSvg(validSvg1));
        assertTrue(svgToPdfConverter.isValidSvg(validSvg2));
        assertTrue(svgToPdfConverter.isValidSvg(validSvg3));
    }
    
    @Test
    void testSvgValidation_InvalidFormats() {
        // Test invalid formats
        String invalidSvg1 = "<div>not svg</div>";
        String invalidSvg2 = "<svg>incomplete";
        String invalidSvg3 = "";
        String invalidSvg4 = null;
        
        assertFalse(svgToPdfConverter.isValidSvg(invalidSvg1));
        assertFalse(svgToPdfConverter.isValidSvg(invalidSvg2));
        assertFalse(svgToPdfConverter.isValidSvg(invalidSvg3));
        assertFalse(svgToPdfConverter.isValidSvg(invalidSvg4));
    }
    
    @Test
    void testSvgPreprocessing_AddMissingAttributes() {
        // Given - SVG缺少必要属性
        String incompleteSvg = "<svg><rect x=\"10\" y=\"10\" width=\"100\" height=\"50\"/></svg>";
        
        // When - 预处理SVG
        String processedSvg = svgToPdfConverter.preprocessSvg(incompleteSvg);
        
        // Then - 验证添加了必要属性
        assertNotNull(processedSvg);
        assertTrue(processedSvg.contains("xmlns=\"http://www.w3.org/2000/svg\""));
        assertTrue(processedSvg.contains("version=\"1.1\""));
    }
    
    @Test
    void testSvgPreprocessing_PreserveExistingAttributes() {
        // Given - 完整的SVG
        String completeSvg = "<svg xmlns=\"http://www.w3.org/2000/svg\" version=\"1.1\"><rect/></svg>";
        
        // When - 预处理SVG
        String processedSvg = svgToPdfConverter.preprocessSvg(completeSvg);
        
        // Then - 验证保持原样
        assertEquals(completeSvg, processedSvg);
    }
    
    @Test
    void testMultipleFormatConversion_Workflow() throws Exception {
        // Given - 不同类型的SVG内容
        String[] svgContents = {
            createSimpleShapeSvg(),
            createTextSvg(),
            createComplexProcessDiagramSvg()
        };
        
        // When & Then - 测试每种类型的转换
        for (int i = 0; i < svgContents.length; i++) {
            String svgContent = svgContents[i];
            
            // 验证SVG有效性
            assertTrue(svgToPdfConverter.isValidSvg(svgContent), 
                    "SVG " + i + " should be valid");
            
            // 预处理SVG
            String processedSvg = svgToPdfConverter.preprocessSvg(svgContent);
            assertNotNull(processedSvg);
            
            // 转换为PDF
            byte[] pdfData = svgToPdfConverter.convert(processedSvg);
            assertNotNull(pdfData);
            assertTrue(pdfData.length > 0);
            
            // 保存文件用于验证
            Path pdfFile = tempDir.resolve("test_" + i + ".pdf");
            Files.write(pdfFile, pdfData);
            assertTrue(Files.exists(pdfFile));
        }
    }
    
    @Test
    void testErrorHandling_InvalidSvgConversion() {
        // Test error handling for invalid SVG
        String invalidSvg = "<invalid>not svg content</invalid>";
        
        Exception exception = assertThrows(Exception.class, () -> {
            svgToPdfConverter.convert(invalidSvg);
        });
        
        assertTrue(exception.getMessage().contains("SVG转PDF失败"));
    }
    
    @Test
    void testErrorHandling_EmptyInput() {
        // Test error handling for empty input
        IllegalArgumentException exception1 = assertThrows(IllegalArgumentException.class, () -> {
            svgToPdfConverter.convert("");
        });
        assertEquals("SVG数据不能为空", exception1.getMessage());
        
        IllegalArgumentException exception2 = assertThrows(IllegalArgumentException.class, () -> {
            svgToPdfConverter.convert(null);
        });
        assertEquals("SVG数据不能为空", exception2.getMessage());
    }
    
    @Test
    void testPerformance_LargeSvgConversion() throws Exception {
        // Given - 创建大型SVG文件
        String largeSvg = createLargeProcessDiagramSvg();
        
        // When - 测量转换时间
        long startTime = System.currentTimeMillis();
        byte[] pdfData = svgToPdfConverter.convert(largeSvg);
        long endTime = System.currentTimeMillis();
        
        // Then - 验证性能和结果
        assertNotNull(pdfData);
        assertTrue(pdfData.length > 0);
        
        long conversionTime = endTime - startTime;
        System.out.println("Large SVG conversion time: " + conversionTime + "ms");
        
        // 转换时间应该在合理范围内（小于10秒）
        assertTrue(conversionTime < 10000, "Conversion should complete within 10 seconds");
    }
    
    // ========== 辅助方法 ==========
    
    /**
     * 创建简单形状SVG
     */
    private String createSimpleShapeSvg() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<svg xmlns=\"http://www.w3.org/2000/svg\" version=\"1.1\" width=\"200\" height=\"200\">\n" +
                "  <rect x=\"10\" y=\"10\" width=\"100\" height=\"100\" fill=\"blue\" stroke=\"black\"/>\n" +
                "  <circle cx=\"150\" cy=\"60\" r=\"40\" fill=\"red\" stroke=\"black\"/>\n" +
                "  <ellipse cx=\"100\" cy=\"150\" rx=\"50\" ry=\"30\" fill=\"green\" stroke=\"black\"/>\n" +
                "</svg>";
    }
    
    /**
     * 创建包含文本的SVG
     */
    private String createTextSvg() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<svg xmlns=\"http://www.w3.org/2000/svg\" version=\"1.1\" width=\"300\" height=\"200\">\n" +
                "  <rect x=\"10\" y=\"10\" width=\"280\" height=\"180\" fill=\"white\" stroke=\"black\"/>\n" +
                "  <text x=\"150\" y=\"50\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"16\" fill=\"black\">\n" +
                "    流程图转换测试\n" +
                "  </text>\n" +
                "  <text x=\"150\" y=\"80\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"12\" fill=\"gray\">\n" +
                "    SVG to PDF Conversion Test\n" +
                "  </text>\n" +
                "  <text x=\"150\" y=\"120\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"14\" fill=\"blue\">\n" +
                "    盲板管理系统\n" +
                "  </text>\n" +
                "</svg>";
    }
    
    /**
     * 创建标准工艺流程图SVG
     */
    private String createStandardProcessDiagramSvg() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<svg xmlns=\"http://www.w3.org/2000/svg\" version=\"1.1\" width=\"600\" height=\"400\">\n" +
                "  <!-- 背景 -->\n" +
                "  <rect x=\"0\" y=\"0\" width=\"600\" height=\"400\" fill=\"white\" stroke=\"black\"/>\n" +
                "  \n" +
                "  <!-- 标题 -->\n" +
                "  <text x=\"300\" y=\"30\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"18\" font-weight=\"bold\">工艺流程图</text>\n" +
                "  \n" +
                "  <!-- 设备1 -->\n" +
                "  <rect x=\"50\" y=\"100\" width=\"80\" height=\"60\" fill=\"lightblue\" stroke=\"black\" stroke-width=\"2\"/>\n" +
                "  <text x=\"90\" y=\"135\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"12\">反应器</text>\n" +
                "  \n" +
                "  <!-- 管道 -->\n" +
                "  <line x1=\"130\" y1=\"130\" x2=\"200\" y2=\"130\" stroke=\"black\" stroke-width=\"3\"/>\n" +
                "  <polygon points=\"195,125 205,130 195,135\" fill=\"black\"/>\n" +
                "  \n" +
                "  <!-- 阀门 -->\n" +
                "  <circle cx=\"165\" cy=\"130\" r=\"8\" fill=\"yellow\" stroke=\"black\" stroke-width=\"2\"/>\n" +
                "  <text x=\"165\" y=\"150\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"10\">V-001</text>\n" +
                "  \n" +
                "  <!-- 设备2 -->\n" +
                "  <circle cx=\"250\" cy=\"130\" r=\"40\" fill=\"lightgreen\" stroke=\"black\" stroke-width=\"2\"/>\n" +
                "  <text x=\"250\" y=\"135\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"12\">分离器</text>\n" +
                "  \n" +
                "  <!-- 更多管道 -->\n" +
                "  <line x1=\"290\" y1=\"130\" x2=\"360\" y2=\"130\" stroke=\"black\" stroke-width=\"3\"/>\n" +
                "  <polygon points=\"355,125 365,130 355,135\" fill=\"black\"/>\n" +
                "  \n" +
                "  <!-- 设备3 -->\n" +
                "  <rect x=\"380\" y=\"100\" width=\"80\" height=\"60\" fill=\"lightcoral\" stroke=\"black\" stroke-width=\"2\"/>\n" +
                "  <text x=\"420\" y=\"135\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"12\">冷却器</text>\n" +
                "  \n" +
                "  <!-- 盲板标识 -->\n" +
                "  <rect x=\"320\" y=\"120\" width=\"20\" height=\"20\" fill=\"red\" stroke=\"black\" stroke-width=\"2\"/>\n" +
                "  <text x=\"330\" y=\"133\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"8\" fill=\"white\">BP</text>\n" +
                "  <text x=\"330\" y=\"150\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"10\">盲板点</text>\n" +
                "</svg>";
    }
    
    /**
     * 创建复杂工艺流程图SVG
     */
    private String createComplexProcessDiagramSvg() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<svg xmlns=\"http://www.w3.org/2000/svg\" version=\"1.1\" width=\"800\" height=\"600\">\n" +
                "  <!-- 背景和边框 -->\n" +
                "  <rect x=\"0\" y=\"0\" width=\"800\" height=\"600\" fill=\"white\" stroke=\"black\" stroke-width=\"2\"/>\n" +
                "  \n" +
                "  <!-- 标题区域 -->\n" +
                "  <rect x=\"10\" y=\"10\" width=\"780\" height=\"50\" fill=\"lightgray\" stroke=\"black\"/>\n" +
                "  <text x=\"400\" y=\"35\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"20\" font-weight=\"bold\">盲板管理系统 - 复杂工艺流程图</text>\n" +
                "  \n" +
                "  <!-- 进料系统 -->\n" +
                "  <g id=\"feed-system\">\n" +
                "    <rect x=\"50\" y=\"100\" width=\"100\" height=\"80\" fill=\"lightblue\" stroke=\"black\" stroke-width=\"2\"/>\n" +
                "    <text x=\"100\" y=\"145\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"14\" font-weight=\"bold\">进料罐</text>\n" +
                "    <text x=\"100\" y=\"160\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"10\">T-001</text>\n" +
                "  </g>\n" +
                "  \n" +
                "  <!-- 主管道系统 -->\n" +
                "  <g id=\"main-pipeline\">\n" +
                "    <line x1=\"150\" y1=\"140\" x2=\"250\" y2=\"140\" stroke=\"black\" stroke-width=\"4\"/>\n" +
                "    <polygon points=\"245,135 255,140 245,145\" fill=\"black\"/>\n" +
                "    \n" +
                "    <!-- 阀门组 -->\n" +
                "    <circle cx=\"200\" cy=\"140\" r=\"12\" fill=\"yellow\" stroke=\"black\" stroke-width=\"2\"/>\n" +
                "    <line x1=\"188\" y1=\"140\" x2=\"212\" y2=\"140\" stroke=\"black\" stroke-width=\"2\"/>\n" +
                "    <text x=\"200\" y=\"165\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"10\">V-001</text>\n" +
                "  </g>\n" +
                "  \n" +
                "  <!-- 反应系统 -->\n" +
                "  <g id=\"reaction-system\">\n" +
                "    <circle cx=\"320\" cy=\"140\" r=\"60\" fill=\"lightgreen\" stroke=\"black\" stroke-width=\"3\"/>\n" +
                "    <text x=\"320\" y=\"140\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"14\" font-weight=\"bold\">反应器</text>\n" +
                "    <text x=\"320\" y=\"155\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"10\">R-001</text>\n" +
                "    \n" +
                "    <!-- 温度指示 -->\n" +
                "    <circle cx=\"350\" cy=\"110\" r=\"15\" fill=\"orange\" stroke=\"black\"/>\n" +
                "    <text x=\"350\" y=\"115\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"8\">TI</text>\n" +
                "    \n" +
                "    <!-- 压力指示 -->\n" +
                "    <circle cx=\"290\" cy=\"110\" r=\"15\" fill=\"lightcyan\" stroke=\"black\"/>\n" +
                "    <text x=\"290\" y=\"115\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"8\">PI</text>\n" +
                "  </g>\n" +
                "  \n" +
                "  <!-- 分离系统 -->\n" +
                "  <g id=\"separation-system\">\n" +
                "    <rect x=\"450\" y=\"100\" width=\"80\" height=\"120\" fill=\"lightcoral\" stroke=\"black\" stroke-width=\"2\"/>\n" +
                "    <text x=\"490\" y=\"155\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"14\" font-weight=\"bold\">分离塔</text>\n" +
                "    <text x=\"490\" y=\"170\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"10\">C-001</text>\n" +
                "    \n" +
                "    <!-- 塔板 -->\n" +
                "    <line x1=\"460\" y1=\"130\" x2=\"520\" y2=\"130\" stroke=\"black\"/>\n" +
                "    <line x1=\"460\" y1=\"150\" x2=\"520\" y2=\"150\" stroke=\"black\"/>\n" +
                "    <line x1=\"460\" y1=\"170\" x2=\"520\" y2=\"170\" stroke=\"black\"/>\n" +
                "    <line x1=\"460\" y1=\"190\" x2=\"520\" y2=\"190\" stroke=\"black\"/>\n" +
                "  </g>\n" +
                "  \n" +
                "  <!-- 连接管道 -->\n" +
                "  <line x1=\"380\" y1=\"140\" x2=\"450\" y2=\"140\" stroke=\"black\" stroke-width=\"4\"/>\n" +
                "  <polygon points=\"445,135 455,140 445,145\" fill=\"black\"/>\n" +
                "  \n" +
                "  <!-- 盲板点标识 -->\n" +
                "  <g id=\"blind-plate-points\">\n" +
                "    <!-- 盲板点1 -->\n" +
                "    <rect x=\"410\" y=\"130\" width=\"25\" height=\"20\" fill=\"red\" stroke=\"black\" stroke-width=\"2\"/>\n" +
                "    <text x=\"422\" y=\"143\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"10\" fill=\"white\" font-weight=\"bold\">BP1</text>\n" +
                "    <text x=\"422\" y=\"160\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"9\">盲板点-001</text>\n" +
                "    \n" +
                "    <!-- 盲板点2 -->\n" +
                "    <rect x=\"175\" y=\"130\" width=\"25\" height=\"20\" fill=\"red\" stroke=\"black\" stroke-width=\"2\"/>\n" +
                "    <text x=\"187\" y=\"143\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"10\" fill=\"white\" font-weight=\"bold\">BP2</text>\n" +
                "    <text x=\"187\" y=\"160\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"9\">盲板点-002</text>\n" +
                "  </g>\n" +
                "  \n" +
                "  <!-- 产品出口 -->\n" +
                "  <g id=\"product-outlet\">\n" +
                "    <line x1=\"530\" y1=\"140\" x2=\"630\" y2=\"140\" stroke=\"black\" stroke-width=\"4\"/>\n" +
                "    <polygon points=\"625,135 635,140 625,145\" fill=\"black\"/>\n" +
                "    \n" +
                "    <rect x=\"650\" y=\"120\" width=\"100\" height=\"40\" fill=\"lightyellow\" stroke=\"black\" stroke-width=\"2\"/>\n" +
                "    <text x=\"700\" y=\"145\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"12\" font-weight=\"bold\">产品储罐</text>\n" +
                "  </g>\n" +
                "  \n" +
                "  <!-- 副产品管道 -->\n" +
                "  <g id=\"byproduct-line\">\n" +
                "    <line x1=\"490\" y1=\"220\" x2=\"490\" y2=\"280\" stroke=\"black\" stroke-width=\"3\"/>\n" +
                "    <polygon points=\"485,275 490,285 495,275\" fill=\"black\"/>\n" +
                "    \n" +
                "    <rect x=\"440\" y=\"300\" width=\"100\" height=\"40\" fill=\"lightsteelblue\" stroke=\"black\" stroke-width=\"2\"/>\n" +
                "    <text x=\"490\" y=\"325\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"12\">副产品罐</text>\n" +
                "  </g>\n" +
                "  \n" +
                "  <!-- 控制系统 -->\n" +
                "  <g id=\"control-system\">\n" +
                "    <rect x=\"50\" y=\"400\" width=\"200\" height=\"100\" fill=\"lightgray\" stroke=\"black\" stroke-width=\"2\"/>\n" +
                "    <text x=\"150\" y=\"425\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"14\" font-weight=\"bold\">控制系统</text>\n" +
                "    \n" +
                "    <!-- 控制回路 -->\n" +
                "    <circle cx=\"100\" cy=\"450\" r=\"20\" fill=\"white\" stroke=\"black\"/>\n" +
                "    <text x=\"100\" y=\"455\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"10\">FIC-001</text>\n" +
                "    \n" +
                "    <circle cx=\"200\" cy=\"450\" r=\"20\" fill=\"white\" stroke=\"black\"/>\n" +
                "    <text x=\"200\" y=\"455\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"10\">TIC-001</text>\n" +
                "    \n" +
                "    <!-- 控制线 -->\n" +
                "    <line x1=\"100\" y1=\"430\" x2=\"200\" y2=\"120\" stroke=\"blue\" stroke-width=\"1\" stroke-dasharray=\"5,5\"/>\n" +
                "    <line x1=\"200\" y1=\"430\" x2=\"350\" y2=\"110\" stroke=\"red\" stroke-width=\"1\" stroke-dasharray=\"5,5\"/>\n" +
                "  </g>\n" +
                "  \n" +
                "  <!-- 图例 -->\n" +
                "  <g id=\"legend\">\n" +
                "    <rect x=\"550\" y=\"400\" width=\"200\" height=\"150\" fill=\"white\" stroke=\"black\" stroke-width=\"2\"/>\n" +
                "    <text x=\"650\" y=\"420\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"14\" font-weight=\"bold\">图例</text>\n" +
                "    \n" +
                "    <!-- 盲板点图例 -->\n" +
                "    <rect x=\"570\" y=\"440\" width=\"20\" height=\"15\" fill=\"red\" stroke=\"black\"/>\n" +
                "    <text x=\"600\" y=\"452\" font-family=\"Arial\" font-size=\"10\">盲板点</text>\n" +
                "    \n" +
                "    <!-- 阀门图例 -->\n" +
                "    <circle cx=\"580\" cy=\"470\" r=\"8\" fill=\"yellow\" stroke=\"black\"/>\n" +
                "    <text x=\"600\" y=\"475\" font-family=\"Arial\" font-size=\"10\">阀门</text>\n" +
                "    \n" +
                "    <!-- 设备图例 -->\n" +
                "    <rect x=\"570\" y=\"490\" width=\"20\" height=\"15\" fill=\"lightblue\" stroke=\"black\"/>\n" +
                "    <text x=\"600\" y=\"502\" font-family=\"Arial\" font-size=\"10\">设备</text>\n" +
                "    \n" +
                "    <!-- 管道图例 -->\n" +
                "    <line x1=\"570\" y1=\"520\" x2=\"590\" y2=\"520\" stroke=\"black\" stroke-width=\"3\"/>\n" +
                "    <text x=\"600\" y=\"525\" font-family=\"Arial\" font-size=\"10\">管道</text>\n" +
                "  </g>\n" +
                "</svg>";
    }
    
    /**
     * 创建大型工艺流程图SVG（用于性能测试）
     */
    private String createLargeProcessDiagramSvg() {
        StringBuilder svg = new StringBuilder();
        svg.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        svg.append("<svg xmlns=\"http://www.w3.org/2000/svg\" version=\"1.1\" width=\"1200\" height=\"800\">\n");
        svg.append("  <rect x=\"0\" y=\"0\" width=\"1200\" height=\"800\" fill=\"white\" stroke=\"black\"/>\n");
        svg.append("  <text x=\"600\" y=\"30\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"20\" font-weight=\"bold\">大型工艺流程图 - 性能测试</text>\n");
        
        // 生成大量设备和管道
        for (int i = 0; i < 50; i++) {
            int x = 50 + (i % 10) * 100;
            int y = 80 + (i / 10) * 120;
            
            // 设备
            svg.append(String.format("  <rect x=\"%d\" y=\"%d\" width=\"80\" height=\"60\" fill=\"lightblue\" stroke=\"black\" stroke-width=\"2\"/>\n", x, y));
            svg.append(String.format("  <text x=\"%d\" y=\"%d\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"10\">设备-%03d</text>\n", x + 40, y + 35, i + 1));
            
            // 连接管道（如果不是最后一列）
            if ((i % 10) < 9) {
                svg.append(String.format("  <line x1=\"%d\" y1=\"%d\" x2=\"%d\" y2=\"%d\" stroke=\"black\" stroke-width=\"2\"/>\n", 
                        x + 80, y + 30, x + 100, y + 30));
                svg.append(String.format("  <polygon points=\"%d,%d %d,%d %d,%d\" fill=\"black\"/>\n", 
                        x + 95, y + 25, x + 105, y + 30, x + 95, y + 35));
            }
            
            // 垂直连接（如果不是最后一行）
            if (i < 40) {
                svg.append(String.format("  <line x1=\"%d\" y1=\"%d\" x2=\"%d\" y2=\"%d\" stroke=\"black\" stroke-width=\"2\"/>\n", 
                        x + 40, y + 60, x + 40, y + 80));
                svg.append(String.format("  <polygon points=\"%d,%d %d,%d %d,%d\" fill=\"black\"/>\n", 
                        x + 35, y + 75, x + 40, y + 85, x + 45, y + 75));
            }
            
            // 添加一些盲板点
            if (i % 5 == 0) {
                svg.append(String.format("  <rect x=\"%d\" y=\"%d\" width=\"20\" height=\"15\" fill=\"red\" stroke=\"black\" stroke-width=\"2\"/>\n", 
                        x + 30, y - 20));
                svg.append(String.format("  <text x=\"%d\" y=\"%d\" text-anchor=\"middle\" font-family=\"Arial\" font-size=\"8\" fill=\"white\">BP%d</text>\n", 
                        x + 40, y - 10, (i / 5) + 1));
            }
        }
        
        svg.append("</svg>");
        return svg.toString();
    }
}