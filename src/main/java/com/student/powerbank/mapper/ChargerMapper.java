package com.student.powerbank.mapper;

// 导入相关类
import com.student.powerbank.entity.Charger;
import com.student.powerbank.entity.Location;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 定义了一个 数据库充电桩表（charger）的操作接口，通过方法注解实现：
 * 插入数据（带自增ID回填）
 * 查询所有充电桩
 * 按ID查单个充电桩
 * 更新状态
 * 预留了更新/删除的XML扩展点
 * **/

// @Mapper 注解标识这是一个MyBatis的Mapper接口
// Spring Boot启动时会自动为其创建实现类
@Mapper
public interface ChargerMapper {

    /**
     * 插入充电桩记录
     * @param charger 充电桩实体对象
     */
    @Insert("INSERT INTO charger(charger_name, status, location_id) " +
            "VALUES(#{chargerName}, #{status}, #{locationId})")
    @Options(useGeneratedKeys = true, keyProperty = "chargerId") // 使用数据库自增主键，并将生成的值赋给实体对象的id属性
    void insert(Charger charger);

    /**
     * 查询所有充电桩记录
     * @return 充电桩列表
     */
    @Select("SELECT charger_id AS chargerId, charger_name AS chargerName, status, location_id AS locationId" +
            "FROM charger")
    List<Charger> findAll(); //查询所有充电桩记 返回：包含所有充电桩对象的列表


    @Select("SELECT charger_id AS chargerId, charger_name AS chargerName, status, location_id AS locationId " +
            "FROM charger WHERE charger_id = #{chargerId}")
    Charger findById(Long chargerId); //作用：根据ID查询单个充电桩 返回匹配的充电桩对象（若无则返回null）


    @Update("UPDATE charger SET status = #{status} WHERE charger_id = #{chargerId}")
    int updateStatus( Long chargerId, String status);//作用：更新指定充电桩的状态

    /**
     * 更新充电桩全部信息
     * @param charger 充电桩实体对象
     */
    @Update(" UPDATE charger" +
            " SET charger_name=#{chargerName}, status=#{status}, location_id=#{locationId}" +
            " WHERE charger_id=#{chargerId} ")
    void update(Charger charger);


    @Delete(" DELETE FROM charger WHERE charger_id=#{chargerId} ")
    void deleteById(Long chargerId);// 根据ID删除充电宝

    @Select("SELECT location_id AS locationId,location_name AS locationName,location_address FROM location WHERE location_id = #{chargerId}")
    Location locationOfCharger(Charger charger);
}