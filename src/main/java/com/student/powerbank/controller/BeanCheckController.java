package com.student.powerbank.controller;

// 导入Spring框架相关注解和类
import org.springframework.beans.factory.annotation.Autowired; // 自动注入依赖的注解
import org.springframework.context.ApplicationContext; // Spring应用上下文接口
import org.springframework.web.bind.annotation.GetMapping; // 定义GET请求映射的注解
import org.springframework.web.bind.annotation.RestController; // 标识REST风格控制器的注解

/**
 * Bean检查控制器
 * 功能：用于检查应用中特定Mapper组件是否被Spring容器正确加载
 */
@RestController // 标识这是一个REST控制器，所有方法返回值直接作为HTTP响应体
public class BeanCheckController {

    @Autowired // 自动注入Spring应用上下文实例
    private ApplicationContext context; // 用于访问Spring容器中的Bean

    /**
     * 检查Mapper组件是否存在
     * @return 返回检查结果的字符串
     * 访问路径：GET /check-beans
     */
    @GetMapping("/check-beans") // 映射GET请求到/check-beans路径
    public String checkBeans() {
// 使用StringBuilder构建响应字符串
        StringBuilder sb = new StringBuilder();

// 检查chargerMapper是否存在
        sb.append("ChargerMapper exists: ")
                .append(context.containsBean("chargerMapper")) // 检查容器是否包含指定Bean
                .append("\n"); // 换行

// 检查rentalRecordMapper是否存在
        sb.append("RentalRecordMapper exists: ")
                .append(context.containsBean("rentalRecordMapper")) // 检查容器是否包含指定Bean
                .append("\n"); // 换行

        return sb.toString(); // 返回构建好的检查结果
    }
}