package com.example.msamzanalysis.controller;

import com.example.msamzanalysis.csv.config.CsvConfig;
import com.example.msamzanalysis.csv.exception.CsvParseException;
import com.example.msamzanalysis.csv.model.CsvParseResult;
import com.example.msamzanalysis.csv.parser.CsvParser;
import com.example.msamzanalysis.entity.AmazonTransactionDO;
import com.example.msamzanalysis.service.AmazonTransactionService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Amazon交易数据CSV文件解析控制器
 * 处理CSV文件上传并返回解析后的JSON字符串
 */
@RestController
@RequestMapping("/api/amazon")
@CrossOrigin(origins = "*")
public class AmazonTransactionController {
    
    private final CsvParser csvParser;
    private final AmazonTransactionService amazonTransactionService;
    private final ObjectMapper objectMapper;
    
    @Autowired
    public AmazonTransactionController(CsvParser csvParser, AmazonTransactionService amazonTransactionService) {
        this.csvParser = csvParser;
        this.amazonTransactionService = amazonTransactionService;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }
    
    /**
     * 解析CSV文件并批量上传到数据库
     * 
     * @param file CSV文件
     * @param encoding 文件编码，默认UTF-8，支持GBK、GB2312等中文编码
     * @return 上传结果统计信息
     */
    @PostMapping(value = "/parse-csv", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> parseCsv(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "encoding", defaultValue = "UTF-8") String encoding) {
        
        try {
            // 验证文件
            if (file.isEmpty()) {
                return createErrorResponse("文件不能为空");
            }
            
            if (!isValidCsvFile(file)) {
                return createErrorResponse("请上传有效的CSV文件");
            }
            
            // 配置CSV解析器
            CsvConfig config = CsvConfig.builder()
                    .delimiter(',')
                    .hasHeader(true)
                    .encoding(encoding)  // 使用传入的编码参数
                    .trimWhitespace(true)
                    .skipEmptyLines(true)
                    .build();
            
            // 解析CSV文件为Amazon交易对象
            CsvParseResult<AmazonTransactionDO> parseResult = csvParser.parseToObject(
                    file.getInputStream(), 
                    AmazonTransactionDO.class,
                    config
            );
            
            // 调用服务层进行批量上传
            int savedCount = amazonTransactionService.batchUpload(parseResult.getData());
            
            // 创建响应结果
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "CSV文件解析并上传完成");
            response.put("totalRecords", parseResult.getData().size());
            response.put("savedRecords", savedCount);
            response.put("duplicateRecords", parseResult.getData().size() - savedCount);
            response.put("timestamp", System.currentTimeMillis());
            
            String jsonResponse = objectMapper.writeValueAsString(response);
            
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(jsonResponse);
            
        } catch (IOException e) {
            return createErrorResponse("文件读取失败: " + e.getMessage());
        } catch (CsvParseException e) {
            return createErrorResponse("CSV解析失败: " + e.getMessage());
        } catch (Exception e) {
            return createErrorResponse("处理失败: " + e.getMessage());
        }
    }
    
    /**
     * 验证是否为有效的CSV文件
     */
    private boolean isValidCsvFile(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        return fileName != null && fileName.toLowerCase().endsWith(".csv");
    }
    
    /**
     * 创建错误响应
     */
    private ResponseEntity<String> createErrorResponse(String message) {
        try {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", message);
            errorResponse.put("timestamp", System.currentTimeMillis());
            
            String jsonResponse = objectMapper.writeValueAsString(errorResponse);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(jsonResponse);
        } catch (JsonProcessingException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body("{\"success\":false,\"error\":\"" + message + "\"}");
        }
    }
}
