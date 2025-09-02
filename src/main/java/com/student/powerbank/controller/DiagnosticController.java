package com.student.powerbank.controller;

// 导入Spring框架相关类
import org.springframework.beans.factory.annotation.Autowired; // 依赖注入注解
import org.springframework.core.io.Resource; // 资源抽象接口
import org.springframework.core.io.ResourceLoader; // 资源加载器
import org.springframework.jdbc.core.JdbcTemplate; // JDBC操作模板
import org.springframework.web.bind.annotation.GetMapping; // GET请求映射
import org.springframework.web.bind.annotation.RestController; // REST控制器注解

// 导入Java IO和流处理类
import java.io.BufferedReader; // 缓冲读取器
import java.io.InputStreamReader; // 输入流读取器
import java.util.List; // 列表接口
import java.util.Map; // 键值对映射接口
import java.util.stream.Collectors; // 流收集器

@RestController // 声明为REST控制器，返回数据直接作为HTTP响应体
public class DiagnosticController {

    @Autowired // 自动注入JDBC模板
    private JdbcTemplate jdbcTemplate;

    @Autowired // 自动注入资源加载器
    private ResourceLoader resourceLoader;

    /**
     * 检查数据库健康状态
     * 端点：GET /diag/health
     * 功能：验证数据库表和基础数据是否正常
     */
    @GetMapping("/diag/health")
    public String checkDatabaseHealth() {
        try {
// 简单查询验证表是否存在
            jdbcTemplate.execute("SELECT 1 FROM charger LIMIT 1");
            jdbcTemplate.execute("SELECT 1 FROM rental_record LIMIT 1");

// 统计各表记录数
            int chargerCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM charger", Integer.class);
            int recordCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM rental_record", Integer.class);

            return String.format(" 数据库健康! Charger表: %d条记录, Rental表: %d条记录",
                    chargerCount, recordCount);
        } catch (Exception e) {
            return "数据库异常: " + e.getMessage(); // 捕获并返回错误信息
        }
    }

    /**
     * 检查数据库表列表
     * 端点：GET /diag/tables
     * 功能：列出数据库中所有表
     */
    @GetMapping("/diag/tables")
    public String checkTables() {
        try {
            List<Map<String, Object>> tables = jdbcTemplate.queryForList(
                    "SHOW TABLES"); // 查询所有表
            return "数据库表: " + tables.toString(); // 返回表列表
        } catch (Exception e) {
            return "数据库错误: " + e.getMessage();
        }
    }

    /**
     * 检查数据库schema脚本
     * 端点：GET /diag/schema
     * 功能：读取并返回schema.sql 文件内容
     */
    @GetMapping("/diag/schema")
    public String checkSchema() {
        return readResource("classpath:schema.sql"); // 读取类路径下的schema文件
    }

    /**
     * 检查初始化数据脚本
     * 端点：GET /diag/data
     * 功能：读取并返回data.sql 文件内容
     */
    @GetMapping("/diag/data")
    public String checkData() {
        return readResource("classpath:data.sql"); // 读取类路径下的数据文件
    }

    /**
     * 通用资源读取方法
     * @param location 资源路径（如"classpath:xxx.sql" ）
     * @return 资源内容字符串
     */
    private String readResource(String location) {
        try {
            Resource resource = resourceLoader.getResource(location); // 加载资源
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(resource.getInputStream()))) {
                return reader.lines().collect(Collectors.joining("\n")); // 按行读取并合并
            }
        } catch (Exception e) {
            return "无法读取资源: " + e.getMessage(); // 异常处理
        }
    }
}