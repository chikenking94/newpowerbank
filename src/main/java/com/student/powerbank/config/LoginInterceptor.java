package com.student.powerbank.config;


// 导入所需的Servlet和Spring相关类
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor; // Spring拦截器接口

/**
 * 登录拦截器
 * 功能：检查用户是否登录，未登录则重定向到登录页
 */
public class LoginInterceptor implements HandlerInterceptor { // 实现Spring的HandlerInterceptor接口

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

// 获取当前会话对象
        HttpSession session = request.getSession();

// 检查session中是否存在用户信息
        if (session.getAttribute("user") == null) { // 用户未登录
// 重定向到登录页面
            response.sendRedirect("/login");
// 中断请求继续执行
            return false;
        }

// 用户已登录，放行请求
        return true;
    }
}