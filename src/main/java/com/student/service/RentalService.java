package com.student.service;

import com.student.powerbank.entity.Charger;
import com.student.powerbank.entity.RentalRecord;
import com.student.powerbank.mapper.ChargerMapper;
import com.student.powerbank.mapper.RentalRecordMapper;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.List;

@Service
public class RentalService {
    private static final Logger logger = LoggerFactory.getLogger(RentalService.class);

    @Autowired
    private ChargerMapper chargerMapper;

    @Autowired
    private RentalRecordMapper rentalRecordMapper;

    @Transactional(rollbackFor = Exception.class)
    public void rentCharger(Long chargerId, String userName) {


// 2. 检查充电宝状态（增加状态详情）
        Charger charger = chargerMapper.findById(chargerId);
        if (charger == null) {
            throw new RuntimeException("充电宝ID[" + chargerId + "]不存在");
        }
        if (!"AVAILABLE".equals(charger.getStatus())) {
            throw new RuntimeException("充电宝[" + chargerId + "]当前状态为：" + charger.getStatus());
        }

// 3. 更新充电宝状态（增加并发检查）
        int updated = chargerMapper.updateStatus(chargerId, "IN_USE");
        if (updated == 0) {
            throw new RuntimeException("充电宝状态更新失败，可能已被其他用户租借");
        }

// 4. 创建租借记录（保持原样）
        RentalRecord record = new RentalRecord();
        record.setChargerId(chargerId);
        record.setUserName(userName);
        record.setRentTime(new Date());
        record.setStatus("IN_USE");
        rentalRecordMapper.rent(record);

        logger.info(" 租借成功: 充电宝ID[{}], 用户[{}]", chargerId, userName);
    }

    @Transactional
    public void returnCharger(Long recordId) {
// 1. 获取租借记录（添加日志验证）
        RentalRecord record = rentalRecordMapper.findById(recordId);
        logger.debug(" 获取租借记录：ID={}, 充电宝ID={}", recordId, record.getChargerId());

// 2. 更新充电宝状态（添加空值检查）
        if (record.getChargerId() != null) {
            chargerMapper.updateStatus(record.getChargerId(), "AVAILABLE");
        } else {
            logger.error(" 充电宝ID为空！记录ID：{}", recordId);
        }

// 3. 更新租借记录
        record.setReturnTime(new Date());
        record.setStatus("RETURNED");
        rentalRecordMapper.returnRecord(record);

        logger.info("归还成功! 记录ID: {}, 充电宝ID: {}", recordId, record.getChargerId());
    }

    @Transactional
    public List<Long> getRentedChargerIdsByUser(String username) {
        return rentalRecordMapper.findChargerIdsByUserName(username);
    }
}