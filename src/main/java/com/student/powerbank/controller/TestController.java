package com.student.powerbank.controller;

// 导入Spring框架相关类
import org.springframework.beans.factory.annotation.Autowired; // 依赖注入注解
import org.springframework.jdbc.core.JdbcTemplate; // JDBC操作模板类
import org.springframework.web.bind.annotation.GetMapping; // GET请求映射注解
import org.springframework.web.bind.annotation.RestController; // REST控制器注解

/**
 * 测试控制器
 * 功能：提供简单的数据库连接测试接口
 */
@RestController // 标识为REST控制器，返回数据直接作为HTTP响应体
public class TestController {

    @Autowired // 自动注入JDBC操作模板
    private JdbcTemplate jdbcTemplate; // 用于执行SQL语句

    /**
     * 数据库连接测试接口
     * 请求路径：GET /test-db
     * @return 测试结果字符串（包含充电宝表记录数）
     */
    @GetMapping("/test-db") // 映射GET请求到/test-db路径
    public String testDb() {
// 执行SQL查询充电宝表记录总数
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM charger", // SQL查询语句
                Integer.class); // 指定返回结果为Integer类型

// 返回测试结果
        return "数据库连接正常! 充电宝数量: " + count;
    }
}