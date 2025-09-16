package com.example.msamzanalysis.csv;

import com.example.msamzanalysis.csv.config.CsvConfig;
import com.example.msamzanalysis.csv.parser.CsvParser;
import com.example.msamzanalysis.csv.parser.DefaultCsvParser;
import com.example.msamzanalysis.csv.result.CsvParseResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import java.io.StringReader;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 测试BOM移除功能
 */
public class BomRemovalTest {
    
    private CsvParser csvParser;
    
    @BeforeEach
    void setUp() {
        csvParser = new DefaultCsvParser();
    }
    
    @Test
    void testUtf8BomRemoval() throws Exception {
        // UTF-8 BOM + CSV内容
        String csvWithBom = "\uFEFF日期,金额,描述\n2023-01-01,100.50,测试数据\n2023-01-02,200.75,中文测试";
        
        CsvConfig config = CsvConfig.builder()
                .hasHeader(true)
                .removeBOM(true)
                .encoding("UTF-8")
                .build();
        
        CsvParseResult<Map<String, String>> result = csvParser.parseToMap(new StringReader(csvWithBom), config);
        
        assertFalse(result.getData().isEmpty());
        assertEquals(2, result.getData().size());
        
        // 验证表头没有BOM字符
        Map<String, String> firstRow = result.getData().get(0);
        assertTrue(firstRow.containsKey("日期"));
        assertFalse(firstRow.containsKey("\uFEFF日期")); // 确保BOM被移除
        
        assertEquals("2023-01-01", firstRow.get("日期"));
        assertEquals("100.50", firstRow.get("金额"));
        assertEquals("测试数据", firstRow.get("描述"));
    }
    
    @Test
    void testBomRemovalDisabled() throws Exception {
        // UTF-8 BOM + CSV内容
        String csvWithBom = "\uFEFF日期,金额,描述\n2023-01-01,100.50,测试数据";
        
        CsvConfig config = CsvConfig.builder()
                .hasHeader(true)
                .removeBOM(false) // 禁用BOM移除
                .encoding("UTF-8")
                .build();
        
        CsvParseResult<Map<String, String>> result = csvParser.parseToMap(new StringReader(csvWithBom), config);
        
        assertFalse(result.getData().isEmpty());
        
        // 验证表头包含BOM字符（因为禁用了BOM移除）
        Map<String, String> firstRow = result.getData().get(0);
        assertTrue(firstRow.containsKey("\uFEFF日期")); // BOM应该保留
    }
    
    @Test
    void testNoBomContent() throws Exception {
        // 没有BOM的正常CSV内容
        String csvNoBom = "日期,金额,描述\n2023-01-01,100.50,测试数据";
        
        CsvConfig config = CsvConfig.builder()
                .hasHeader(true)
                .removeBOM(true)
                .encoding("UTF-8")
                .build();
        
        CsvParseResult<Map<String, String>> result = csvParser.parseToMap(new StringReader(csvNoBom), config);
        
        assertFalse(result.getData().isEmpty());
        Map<String, String> firstRow = result.getData().get(0);
        assertTrue(firstRow.containsKey("日期"));
        assertEquals("2023-01-01", firstRow.get("日期"));
    }
    
    @Test
    void testBomRemovalWithArrayParsing() throws Exception {
        // 测试parseToArray方法的BOM移除
        String csvWithBom = "\uFEFF日期,金额,描述\n2023-01-01,100.50,测试数据";
        
        CsvConfig config = CsvConfig.builder()
                .removeBOM(true)
                .encoding("UTF-8")
                .build();
        
        CsvParseResult<String[]> result = csvParser.parseToArray(new StringReader(csvWithBom), config);
        
        assertFalse(result.getData().isEmpty());
        assertEquals(2, result.getData().size());
        
        // 验证第一行（表头）没有BOM
        String[] firstRow = result.getData().get(0);
        assertEquals("日期", firstRow[0]); // 应该没有BOM字符
        assertNotEquals("\uFEFF日期", firstRow[0]); // 确保BOM被移除
    }
    
    @Test
    void testMultipleBomTypes() throws Exception {
        // 测试不同类型的BOM
        String[] bomTypes = {
            "\uFEFF", // UTF-8 BOM
            "\uFFFE"  // UTF-16 LE BOM
        };
        
        for (String bom : bomTypes) {
            String csvWithBom = bom + "name,value\ntest,123";
            
            CsvConfig config = CsvConfig.builder()
                    .hasHeader(true)
                    .removeBOM(true)
                    .build();
            
            CsvParseResult<Map<String, String>> result = csvParser.parseToMap(new StringReader(csvWithBom), config);
            
            assertFalse(result.getData().isEmpty());
            Map<String, String> firstRow = result.getData().get(0);
            assertTrue(firstRow.containsKey("name"));
            assertEquals("test", firstRow.get("name"));
        }
    }
}
