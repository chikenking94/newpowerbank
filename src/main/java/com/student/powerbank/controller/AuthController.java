package com.student.powerbank.controller;

import com.student.powerbank.entity.User;
import com.student.powerbank.mapper.UserMapper;

import com.student.service.UserService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;
import java.util.Optional;

@Controller
public class AuthController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserService userService;
    /**
     * 显示登录页面（支持标签页切换）
     */
    @GetMapping("/login")
    public String showLoginPage(
            @RequestParam(defaultValue = "login") String tab,
            @RequestParam(required = false) String error,
            @RequestParam(required = false) String registered,
            HttpSession session,
            Model model) {

// 检查会话用户有效性
        Object userObj = session.getAttribute("user");
        if (userObj instanceof User sessionUser) {
            if (userService.isValidUser(sessionUser.username)) {
                return "redirect:/chargers";
            }
            session.removeAttribute("user"); // 清除无效会话
        }

// 向前端传递参数
        model.addAttribute("activeTab", tab);
        Optional.ofNullable(error).ifPresent(e -> model.addAttribute("error", true));
        Optional.ofNullable(registered).ifPresent(r -> model.addAttribute("registered", true));

        return "login";
    }

    /**
     * 处理登录请求
     */
    @PostMapping("/login")
    public String processLogin(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam(required = false) String rememberMe,
            HttpSession session,
            RedirectAttributes redirectAttrs) {
        try {
            Map<String, Object> user = jdbcTemplate.queryForMap(
                    "SELECT password, user_role FROM user_list WHERE user_name = ?",
                    username
            );

            if (user.get("password").equals(password)) {
// 创建会话
                session.setAttribute("user", new User(
                        username,
                        password,
                        (int) user.get("user_role")
                ));
                session.setAttribute("username",username);
                return "redirect:/chargers";
            } else {
// 修复1：移除Model操作 + 统一错误处理
                redirectAttrs.addFlashAttribute("error", "密码错误");
                return "redirect:/login";
            }
        } catch (EmptyResultDataAccessException e) {
// 修复1：移除Model操作 + 统一错误处理
            redirectAttrs.addFlashAttribute("error", "用户名或密码错误");
            return "redirect:/login";
        }
    }

    /**
     * 处理用户注册
     */
    @PostMapping("/register")
    public String processRegister(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String role,
            HttpSession session,
            RedirectAttributes redirectAttrs) {
// 1. 检查用户名存在性（安全写法）
        Boolean exists = userMapper.existsByUsername(username);
        if (exists != null && exists) {
            redirectAttrs.addFlashAttribute("error", "用户名已存在");
            return "redirect:/login";
        }

// 2. 执行注册（不含自动登录逻辑）
        try {
            int roleValue = (role == null || role.isEmpty()) ? 1 : Integer.parseInt(role);
            userMapper.insertUser(new User(username, password,roleValue));
            redirectAttrs.addFlashAttribute("enerror", "注册成功");
            return "redirect:/login"; // 注册成功页
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "注册失败");
            return "redirect:/login";
        }
    }


    /**
     * 注销处理
     */
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    /**
     * 内部用户模型
     */
    @Data
    public static class User {
        private final String username;
        private final String password;
        private final int role;
    }
}