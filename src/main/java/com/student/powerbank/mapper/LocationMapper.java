package com.student.powerbank.mapper;

// 导入MyBatis相关注解

import com.student.powerbank.entity.Location;
import org.apache.ibatis.annotations.*;

// 导入实体类和相关类
import java.util.List; // 导入List集合类

/**
 * Location数据访问接口
 * 功能：定义对location表的数据库操作
 */
@Mapper // 标识这是一个MyBatis的Mapper接口，Spring Boot启动时会自动为其创建实现类
public interface LocationMapper {

    /**
     * 查询所有地点记录
     *
     * @return 包含所有地点对象的列表
     */
    @Select("SELECT location_id AS locationId FROM location")
// MyBatis注解，定义查询SQL：获取location表所有记录
    List<Long> findAllLocationId(); //

    @Select("SELECT location_id AS locationId,location_name AS locationName,location_address AS locationAddress " +
            "FROM location")
    List<Location >findAllLocation();


    @Select("SELECT location_id AS locationId,location_name AS locationName,location_address AS locationAddress " +
            "FROM location WHERE location_id = #{locationId}")
    Location findByLocationId(Long locationId);

    /**
     * 插入新地点记录
     *
     * @param location 要插入的地点对象
     */
    @Insert("INSERT INTO location(location_name, location_address) VALUES(#{locationName}, #{locationAddress})")
    @Options(useGeneratedKeys = true, keyProperty = "locationId")
// 使用数据库自增主键，并将生成的值赋给实体对象的id属性
    void insert(Location location); // 方法声明：插入地点记录

    @Update(" UPDATE location" +
            " SET location_name=#{locationName}, location_address=#{locationAddress}" +
            " WHERE location_id=#{locationId} ")
    void updata(Location location);

    @Delete(" DELETE FROM location WHERE location_id=#{locationId} ")
    void deleteById(Long locationId);// 根据ID删除投放点

    // 获取所有不重复的地址
    @Select("SELECT DISTINCT location_address AS locationAddress FROM location")
    List<String> findAllUniqueAddresses();

    // 根据地址查询投放点
    @Select("SELECT location_is AS locationId,location_name AS locationName,location_address AS locationAddress FROM location WHERE location_address = #{address}")
    List<Location> findByAddress(String address);


    // 根据地址查询投放点
    @Select("SELECT location_is AS locationId,location_name AS locationName,location_address AS locationAddress FROM location ")
    List<Location> findAll();
}