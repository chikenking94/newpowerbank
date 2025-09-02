package com.student.powerbank.controller;

import com.student.powerbank.entity.Charger;
import com.student.powerbank.entity.Location;
import com.student.powerbank.entity.RentalRecord;
import com.student.powerbank.entity.User;
import com.student.powerbank.mapper.ChargerMapper;
import com.student.powerbank.mapper.LocationMapper;
import com.student.powerbank.mapper.RentalRecordMapper;
import com.student.powerbank.service.RentalService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.jdbc.core.RowMapper;

@Controller
public class ChargerController {

    private static final Logger logger = LoggerFactory.getLogger(ChargerController.class);

    @Autowired
    private ChargerMapper chargerMapper;

    @Autowired
    private RentalService rentalService;

    @Autowired
    private LocationMapper locationMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private RentalRecordMapper rentalRecordMapper;

    @GetMapping("/test-mapper")
    @ResponseBody
    public String testMapper() {
        try {
// 测试查询所有
            List<Charger> chargers = chargerMapper.findAll();
            logger.info("查询到 {} 个充电宝", chargers.size());

// 测试按ID查询
            Charger charger = chargerMapper.findById(1L);
            logger.info("充电宝1: {}", charger.getChargerName());

// 测试更新状态
            chargerMapper.update(charger);
            logger.info("状态更新成功");

            return "Mapper 工作正常!";
        } catch (Exception e) {
            logger.error("Mapper 测试失败", e);
            return "Mapper 错误: " + e.getMessage();
        }
    }

    @GetMapping("/chargers")
    public String listChargers(Model model,HttpSession session) {
        try {
            logger.info("==== 开始查询充电宝 ====");

// 1. 检查Mapper是否注入成功
            if(chargerMapper == null) {
                logger.error("chargerMapper 未注入！");
            } else {
                logger.info("chargerMapper 实例: {}", chargerMapper.getClass().getName());
            }

// 2. 使用JDBC直接查询（绕过MyBatis）
            logger.info("尝试直接JDBC查询...");
// 获取所有充电宝
            List<Charger> chargers = directJdbcQuery();

// 获取所有投放点信息（建议使用Service层）
            List<Location> locations = locationMapper.findAllLocation();

// 创建投放点ID到投放点对象的映射
            Map<Long, Location> locationMap = locations.stream()
                    .collect(Collectors.toMap(Location::getLocationId, Function.identity()));

// 将投放点信息添加到Model
            model.addAttribute("locationMap", locationMap);
            List<RentalRecord> rentalRecords = directJdbcQueryRR();
            model.addAttribute("chargers", chargers);

            String username = (String) session.getAttribute("username");
            System.out.println(username);
            List<Long> rentedChargerIds = rentalService.getRentedChargerIdsByUser(username);
            System.out.println(rentedChargerIds);
            model.addAttribute("rentedChargerIds", rentedChargerIds); // 存入Model


// 3. 记录查询到的数据
            if(chargers.isEmpty()) {
                logger.warn("未查询到任何充电宝数据");
// 添加模拟数据作为后备
                chargers = createMockData();
                logger.info("使用模拟数据: {} 条记录", chargers.size());
            } else {
                logger.info("共查询到 {} 个充电宝", chargers.size());
                for(Charger c : chargers) {
// 使用 getter 方法访问属性
                    logger.debug("充电宝: ID={}, 名称={}, 状态={}, 位置={}",
                            c.getChargerId(), c.getChargerName(), c.getStatus(), c.getLocationId());
                }
            }
            return "charger/list";
        } catch (Exception e) {
            logger.error("!!! 查询充电宝列表失败 !!!", e);
// 使用模拟数据作为错误后备
            List<Charger> mockChargers = createMockData();
            model.addAttribute("chargers", mockChargers);
            model.addAttribute("error", "数据库错误: " + e.getMessage());
            return "charger/list";
        }
    }


    /**
     * 直接使用JDBC查询数据库
     */
    private List<Charger> directJdbcQuery() {
        try {
            logger.info("执行JDBC查询: SELECT id, name, status, location_id FROM charger");

            return jdbcTemplate.query(
                    "SELECT charger_id, charger_name, status, location_id FROM charger",
                    (rs, rowNum) -> {
                        Charger charger = new Charger();
                        charger.setChargerId(rs.getLong("charger_id"));
                        charger.setChargerName(rs.getString("charger_name"));
                        charger.setStatus(rs.getString("status"));
                        charger.setLocationId(rs.getLong("location_id"));
                        return charger;
                    }
            );
        } catch (Exception e) {
            logger.error("JDBC查询失败", e);
            throw e;
        }
    }

    private List<RentalRecord> directJdbcQueryRR() {
        try {
            logger.info("执行JDBC查询: SELECT id,charger_id,user_name,rent_time,return_time,status FROM rental_record");

            return jdbcTemplate.query(
                    "SELECT id,charger_id,user_name,rent_time,return_time,status FROM rental_record",
                    (rs, rowNum) -> {
                        RentalRecord rentalRecord = new RentalRecord();
                        rentalRecord.setId(rs.getLong("id"));
                        rentalRecord.setChargerId(rs.getLong("charger_id"));
                        rentalRecord.setUserName(rs.getString("user_name"));
                        rentalRecord.setRentTime(rs.getDate("rent_time"));
                        rentalRecord.setReturnTime(rs.getDate("return_time"));
                        rentalRecord.setStatus(rs.getString("status"));
                        return rentalRecord;
                    }
            );
        } catch (Exception e) {
            logger.error("JDBC查询失败", e);
            throw e;
        }
    }


    /**
     * 创建模拟数据（数据库查询失败时使用）
     */
    private List<Charger> createMockData() {
        List<Charger> mockChargers = new ArrayList<>();

        Charger c1 = new Charger();
        c1.setChargerId(1L);
        c1.setChargerName("备用充电宝A");
        c1.setStatus("可用");
        c1.setLocationId(1001L);
        mockChargers.add(c1);

        Charger c2 = new Charger();
        c2.setChargerId(2L);
        c2.setChargerName("备用充电宝B");
        c2.setStatus("使用中");
        c2.setLocationId(1002L);
        mockChargers.add(c2);

        return mockChargers;
    }

    @GetMapping("/chargers/new")
    public String showAddForm(Model model) {
        model.addAttribute("charger", new Charger());
        return "charger/add";
    }

    @PostMapping("/chargers/add")
    public String addCharger(Charger charger) {
// 添加非空检查
        if(charger != null) {
            logger.info("添加充电宝: {}", charger.getChargerName());
            chargerMapper.insert(charger);
        }
        return "redirect:/chargers";
    }


    // 更新充电宝
    @PostMapping("/chargers/{id}")
    public String updateCharger(@PathVariable Long id, Charger charger) {
        charger.setChargerId(id);
        chargerMapper.update(charger);
        return "redirect:/chargers";
    }

    // 删除充电宝
    @PostMapping("/chargers/{id}/delete")
    public String deleteCharger(@PathVariable Long id) {
        chargerMapper.deleteById(id);
        return "redirect:/chargers";
    }

    @GetMapping("/chargers/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("charger", chargerMapper.findById(id));
        List<Long> locations = locationMapper.findAllLocationId();
        model.addAttribute("locations",locations);
        return "charger/edit-form"; // 需要创建这个模板
    }



    @RestController
    @RequestMapping("/api/locations")
    @RequiredArgsConstructor
    public class LocationController {


        @GetMapping("/{id}")
        public ResponseEntity<Map<String, String>> getLocation(@PathVariable Long id) {
            try {
                return jdbcTemplate.queryForObject(
                        "SELECT location_name, location_address FROM location WHERE location_id = ?",
                        (rs, rowNum) -> {
                            Map<String, String> result = new HashMap<>();
                            result.put("locationName", rs.getString("location_name"));
                            result.put("locationAddress", rs.getString("location_address"));
                            return ResponseEntity.ok(result);
                        },
                        id
                );
            } catch (EmptyResultDataAccessException e) {
                return ResponseEntity.notFound().build();
            }
        }
    }
}