package com.student.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;


@Service
public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 用户验证服务逻辑
    public boolean isValidUser(String username) {

        try {
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM user_list WHERE user_name = ?",
                    Integer.class, username);

            if (count > 0) {
                logger.info("✅ 用户验证通过 | 账号: {}", username); // 成功日志
                return true;
            } else {
                logger.info("⚠️ 用户不存在 | 账号: {}", username); // 业务级提示
                return false;
            }
        } catch (DataAccessException e) {
// 异常分类处理
            if (e instanceof EmptyResultDataAccessException) {
                logger.info("ℹ️ 数据库无匹配记录 | 账号: {}", username);
            } else {
                logger.error("‼️ 数据库访问异常 | 账号: {} | 错误: {}", username, e.getMessage(), e); // 保留关键错误日志
            }
            return false;
        }
    }
}