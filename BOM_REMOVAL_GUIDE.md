# BOM Removal Guide

## Overview

The CSV parsing module now includes comprehensive BOM (Byte Order Mark) removal functionality to handle CSV files with Chinese characters and various encodings properly.

## What is BOM?

BOM (Byte Order Mark) is a Unicode character used to signal the endianness of a text file or stream. It appears at the beginning of files and can cause parsing issues, especially with CSV files containing Chinese characters.

Common BOM patterns:
- UTF-8: `EF BB BF` (displays as `\uFEFF`)
- UTF-16 BE: `FE FF`
- UTF-16 LE: `FF FE` (displays as `\uFFFE`)
- UTF-32 BE: `00 00 FE FF`
- UTF-32 LE: `FF FE 00 00`

## Configuration

### Enable/Disable BOM Removal

```java
// Enable BOM removal (default)
CsvConfig config = CsvConfig.builder()
    .removeBOM(true)
    .encoding("UTF-8")
    .build();

// Disable BOM removal
CsvConfig config = CsvConfig.builder()
    .removeBOM(false)
    .encoding("UTF-8")
    .build();
```

## Usage Examples

### 1. Parsing CSV with Chinese Characters

```java
// CSV file with BOM and Chinese headers
String csvContent = "\uFEFF日期,金额,描述\n2023-01-01,100.50,测试数据\n2023-01-02,200.75,中文测试";

CsvConfig config = CsvConfig.builder()
    .hasHeader(true)
    .removeBOM(true)
    .encoding("UTF-8")
    .build();

CsvParser parser = new DefaultCsvParser();
CsvParseResult<Map<String, String>> result = parser.parseToMap(new StringReader(csvContent), config);

// Headers will be clean without BOM
Map<String, String> firstRow = result.getData().get(0);
System.out.println(firstRow.get("日期")); // "2023-01-01"
```

### 2. Controller Usage

```java
@PostMapping("/parse-csv")
public ResponseEntity<String> parseCsv(
    @RequestParam("file") MultipartFile file,
    @RequestParam(value = "encoding", defaultValue = "UTF-8") String encoding) {
    
    // BOM removal is enabled by default in the controller
    CsvConfig config = CsvConfig.builder()
        .delimiter(',')
        .hasHeader(true)
        .encoding(encoding)
        .trimWhitespace(true)
        .skipEmptyLines(true)
        .removeBOM(true) // Automatically removes BOM
        .build();
    
    // Parse and return JSON
    CsvParseResult<AmazonTransaction> result = csvParser.parseToObject(
        file.getInputStream(), AmazonTransaction.class, config);
    
    return ResponseEntity.ok(objectMapper.writeValueAsString(result.getData()));
}
```

### 3. Different Encoding Support

```java
// For GBK encoded files with BOM
CsvConfig gbkConfig = CsvConfig.builder()
    .encoding("GBK")
    .removeBOM(true)
    .build();

// For UTF-16 files with BOM
CsvConfig utf16Config = CsvConfig.builder()
    .encoding("UTF-16")
    .removeBOM(true)
    .build();
```

## Field Mapping with @CsvField

The BOM removal works seamlessly with field mapping:

```java
public class AmazonTransaction {
    @CsvField(name = "日期")
    private String date;
    
    @CsvField(name = "金额")
    private String amount;
    
    @CsvField(name = "描述")
    private String description;
    
    // getters and setters
}
```

## Troubleshooting

### Problem: "PK" characters at start of CSV

**Cause**: This is typically a BOM artifact from UTF-8 encoding.

**Solution**: Ensure `removeBOM(true)` is set in your CsvConfig:

```java
CsvConfig config = CsvConfig.builder()
    .removeBOM(true) // This will remove the "PK" characters
    .encoding("UTF-8")
    .build();
```

### Problem: Chinese headers not mapping correctly

**Cause**: BOM characters are interfering with header parsing.

**Solution**: Use BOM removal with proper encoding:

```java
CsvConfig config = CsvConfig.builder()
    .hasHeader(true)
    .removeBOM(true)
    .encoding("UTF-8") // or "GBK", "GB2312" as needed
    .build();
```

### Problem: Empty or malformed first field

**Cause**: BOM characters are being included in the first field value.

**Solution**: Enable BOM removal and verify encoding:

```java
// Check if BOM removal is enabled
CsvConfig config = CsvConfig.builder()
    .removeBOM(true)
    .encoding("UTF-8")
    .build();

// Verify the configuration
System.out.println("BOM removal enabled: " + config.isRemoveBOM());
```

## Testing

Run the BOM removal tests to verify functionality:

```bash
mvn test -Dtest=BomRemovalTest
```

The test suite covers:
- UTF-8 BOM removal
- UTF-16 BOM removal
- BOM removal disabled scenarios
- Multiple BOM type handling
- Array parsing with BOM removal

## Performance Notes

- BOM detection only occurs on the first line of the CSV file
- Minimal performance impact as BOM checking is optimized
- No additional memory overhead for files without BOM

## Default Behavior

- BOM removal is **enabled by default** (`removeBOM = true`)
- Works with all parsing methods: `parseToMap`, `parseToArray`, `parseToObject`
- Supports all major BOM formats: UTF-8, UTF-16 BE/LE, UTF-32 BE/LE
