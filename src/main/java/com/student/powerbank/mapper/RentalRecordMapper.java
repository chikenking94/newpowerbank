package com.student.powerbank.mapper;

import com.student.powerbank.entity.RentalRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RentalRecordMapper {

    @Insert("INSERT INTO rental_record(charger_id, user_name, rent_time, status) " +
            "VALUES(#{chargerId}, #{userName}, #{rentTime}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void rent(RentalRecord record);

    @Update("UPDATE rental_record SET return_time=#{returnTime}, status='RETURNED' " +
            "WHERE id=#{id}")
    void returnRecord(RentalRecord record);


    @Select("SELECT id,charger_id AS chargerId,user_name AS userName,rent_time AS rentTime,return_time AS returnTime,status FROM rental_record WHERE id=#{id}")
    RentalRecord findById(Long id);

    @Select("SELECT id,charger_id AS chargerId,user_name AS userName,rent_time AS rentTime,return_time AS returnTime,status FROM rental_record WHERE user_name=#{userName}")
    List<RentalRecord> findByUserName(String userName);

    // 新增：根据充电宝ID查找使用中的租借记录
    @Select("SELECT id,charger_id AS chargerId,user_name AS userName,rent_time AS rentTime,return_time AS returnTime,status FROM rental_record " +
            "WHERE charger_id = #{chargerId} " +
            "AND status = 'IN_USE' " +
            "ORDER BY rent_time DESC LIMIT 1")
    RentalRecord findActiveByChargerId(Long chargerId);

    // 新增：根据充电宝ID查找使用中的租借记录
    @Select("SELECT charger_id AS chargerId FROM rental_record " +
            "WHERE user_name = #{userName} " +
            "AND status = 'IN_USE' " +
            "ORDER BY rent_time ")
    List<Long> findChargerIdsByUserName(String userName);


    @Select("SELECT id,charger_id AS chargerId,user_name AS userName,rent_time AS rentTime,return_time AS returnTime,status FROM rental_record")
    List<RentalRecord> findAll();
}