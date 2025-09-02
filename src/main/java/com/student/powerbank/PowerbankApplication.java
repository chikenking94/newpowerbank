package com.student.powerbank;

import com.student.powerbank.config.LoginInterceptor;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// 声明这是一个Spring Boot应用
@SpringBootApplication
// 指定MyBatis的Mapper接口扫描路径
@MapperScan("com.student.powerbank.mapper")
public class PowerbankApplication implements CommandLineRunner {

    // 自动注入JdbcTemplate用于数据库操作
    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 主方法，启动Spring Boot应用
    public static void main(String[] args) {
        SpringApplication.run(PowerbankApplication.class, args);
    }

    // 实现CommandLineRunner接口的run方法，应用启动后执行
    @Override
    public void run(String... args) {
        initializeDatabase();
    }

    // 初始化数据库的方法
    private void initializeDatabase() {
        try {
// 1. 创建表
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS charger (" +
                    "charger_id BIGINT AUTO_INCREMENT PRIMARY KEY, " + // 自增主键
                    "charger_name VARCHAR(255) NOT NULL, " + // 充电宝名称
                    "status VARCHAR(50) NOT NULL, " + // 充电宝状态
                    "location_id BIGINT NOT NULL)"); // 位置ID



            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS rental_record (" +
                    "id BIGINT AUTO_INCREMENT PRIMARY KEY, " + // 自增主键
                    "charger_id BIGINT NOT NULL, " + // 关联的充电宝ID
                    "user_name VARCHAR(255) NOT NULL, " + // 用户ID
                    "rent_time TIMESTAMP NOT NULL, " + // 租借时间
                    "return_time TIMESTAMP, " + // 归还时间（可为空）
                    "status VARCHAR(20) NOT NULL)"); // 租借状态

            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS user_list (" +
                    "user_name VARCHAR(255) PRIMARY KEY," + // 用户名（唯一）
                    "password VARCHAR(100) NOT NULL, " + // 加密后的密码
                    "user_role INT NOT NULL)"); // 用户角色（ADMIN/USER）

            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS location (" +
                    "location_id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                    "location_name VARCHAR(255) NOT NULL," +
                    "location_address VARCHAR(255) NOT NULL)");

//
// 3. 添加外键约束
            try {
                jdbcTemplate.execute(
                        "ALTER TABLE rental_record ADD CONSTRAINT fk_charger_id " +
                                "FOREIGN KEY (charger_id) REFERENCES charger(charger_id) ON DELETE CASCADE");
            } catch (Exception e) {
                System.out.println(" 外键可能已存在: " + e.getMessage());
            }
            try {
                jdbcTemplate.execute(
                        "ALTER TABLE charger ADD CONSTRAINT fk_location_id " +
                                "FOREIGN KEY (location_id) REFERENCES location(location_id) ON DELETE CASCADE");
            } catch (Exception e) {
                System.out.println(" 外键可能已存在: " + e.getMessage());
            }
// 4. 清空现有数据 - 使用DELETE而不是TRUNCATE（避免外键约束问题）
            jdbcTemplate.execute("DELETE FROM rental_record");
            jdbcTemplate.execute("DELETE FROM charger");


//插入数据
            jdbcTemplate.update("INSERT INTO user_list (user_name, password, user_role) VALUES " +
                    "('admin1', '123456', 2)");
            jdbcTemplate.update("INSERT INTO location (location_name,location_address) VALUES " +
                    "('A区充电站','天河路天河广场'), " +
                    "('B区服务台','天河路天河广场') , " +
                    "('C区休息室','天河路天河广场'), " +
                    "('一饭','广药生活区'), " +
                    "('二饭','广药生活区'), " +
                    "('饭堂','广药教学区'), " +
                    "('A栋','广药教学区'), " +
                    "( 'D区入口','天河路天河广场')");
            jdbcTemplate.update("INSERT INTO charger ( charger_name, status, location_id) VALUES " +
                    "('充电宝A01', 'AVAILABLE', 1), " + // 可用状态
                    "('充电宝B02', 'IN_USE', 2), " + // 使用中
                    "('充电宝C03', 'AVAILABLE', 3), " + // 可用状态
                    "('充电宝D04', 'MAINTENANCE', 4)"); // 维护中
            jdbcTemplate.update("INSERT INTO rental_record (charger_id, user_name, rent_time, return_time, status) VALUES " +
                    "(1, 'admin1', '2023-06-01 10:00:00', '2023-06-01 12:30:00', 'RETURNED'), " + // 已归还
                    "(2, 'admin1', '2023-06-02 14:00:00', NULL, 'IN_USE'), " + // 使用中（未归还）
                    "(3, 'admin1', '2023-05-30 09:15:00', '2023-05-30 18:45:00', 'RETURNED')"); // 已归还


            System.out.println(" 数据库初始化成功!");
        } catch (Exception e) {
            System.err.println(" 数据库初始化失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // 配置WebMvc的拦截器
    @Bean
    public WebMvcConfigurer webMvcConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(InterceptorRegistry registry) {
// 添加登录拦截器
                registry.addInterceptor(new LoginInterceptor())
                        .addPathPatterns("/**") // 拦截所有路径
                        .excludePathPatterns( // 排除以下路径
                                "/login", // 登录接口
                                "/register",//注册接口
                                "/static/**", // 静态资源
                                "/css/**", // CSS文件
                                "/js/**", // JS文件
                                "/error", // 错误页面
                                "/h2-console/**" // H2数据库控制台（如果使用）
                        );
            }
        };
    }


}