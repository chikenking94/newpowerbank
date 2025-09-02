package com.student.powerbank.mapper;


import com.student.powerbank.controller.AuthController;
import com.student.powerbank.entity.User;
import org.apache.ibatis.annotations.*;


import java.util.List;

@Mapper
public interface UserMapper {
    @Select("SELECT * FROM user_list")
    List<User> findAll();

    // 插入用户（明文密码）
    @Insert("INSERT INTO user_list (user_name, password, user_role) " +
            "VALUES (#{username}, #{password}, #{role})")
    int insertUser(AuthController.User user);

    // 检查用户名是否存在
    @Select("SELECT * FROM user_list WHERE user_name = #{username}")
    Boolean existsByUsername(String username);

    // 按用户名查询（用于登录验证）
    @Select("SELECT user_role AS userRole FROM user_list WHERE user_name = #{username}")
    Long findRoleByUsername(String username);


}