package com.student.powerbank.controller;

import org.springframework.ui.Model;

// 导入Spring相关注解
import org.springframework.stereotype.Controller; // 标识为Spring MVC控制器
import org.springframework.web.bind.annotation.GetMapping; // 处理GET请求
import org.springframework.web.bind.annotation.PathVariable; // 获取路径变量
import org.springframework.web.bind.annotation.RequestMapping; // 类级别请求映射

/**
 * 用户管理控制器
 * 功能：处理用户相关的页面请求
 */
@Controller // 标识这是一个页面控制器，返回视图名称
@RequestMapping("/user") // 类级别路径映射，所有方法路径前加/user
public class UserController {

    /**
     * 用户列表页
     * 请求路径：GET /user
     * @param model 页面数据模型（⚠️当前导入错误）
     * @return 用户列表视图路径
     */
    @GetMapping // 映射GET /user
    public String listUsers(Model model) {
// 预留用户列表查询逻辑
        return "user/list"; // 对应templates/user/list.html
    }

    /**
     * 用户详情页
     * 请求路径：GET /user/{id}
     * @param id 用户ID（从路径获取）
     * @param model 页面数据模型（⚠️当前导入错误）
     * @return 用户详情视图路径
     */
    @GetMapping("/{id}") // 映射GET /user/{id}
    public String userDetail(@PathVariable Long id, Model model) {
// 预留用户详情查询逻辑
        return "user/detail"; // 对应templates/user/detail.html
    }
}