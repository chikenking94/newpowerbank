package com.student.powerbank.controller;

// 导入所需的类和接口
import com.student.powerbank.entity.Charger;
import com.student.powerbank.mapper.LocationMapper; // 地点数据访问接口
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired; // 依赖注入注解
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller; // 标识为Spring MVC控制器
import org.springframework.ui.Model; // Spring MVC的模型对象，用于向视图传递数据
import org.springframework.web.bind.annotation.*;
import com.student.powerbank.entity.Location; // 地点实体类


import java.util.List;
import java.util.stream.Collectors;

/**
 * 地点管理控制器
 * 功能：处理地点相关的页面请求和表单提交
 */
@Controller // 标识这是一个Spring MVC控制器，返回视图名称
public class LocationController {
    private static final Logger logger = LoggerFactory.getLogger(LocationController.class);

    @Autowired // 自动注入地点数据访问对象
    private LocationMapper locationMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/locations")
    public String listLocations(@RequestParam(value = "address", required = false) String address,
                                Model model) {
        try {
            logger.info("==== 开始查询投放点 ====");

// 1. 检查Mapper是否注入成功
            if(locationMapper == null) {
                logger.error("locationMapper 未注入！");
            } else {
                logger.info("locationMapper 实例: {}", locationMapper.getClass().getName());
            }

// 2. 获取所有投放点数据
            List<Location> locations;
            if(address != null && !address.isEmpty()) {
                logger.info(" 按地址筛选: {}", address);
                locations = directJdbcQueryByAddress(address); // 使用JDBC按地址查询
            } else {
                locations = directJdbcQuery(); // 使用JDBC查询全部
            }

// 3. 获取所有不重复的地址（用于下拉框）
            List<String> uniqueAddresses = getUniqueAddressesFromLocations(locations);
            model.addAttribute("uniqueAddresses", uniqueAddresses);

// 4. 记录查询结果
            if(locations.isEmpty()) {
                logger.warn(" 未查询到任何投放点数据");
            } else {
                logger.info(" 共查询到 {} 个投放点", locations.size());
                locations.forEach(l -> logger.debug(" 投放点: ID={}, 名称={}, 地址={}",
                        l.getLocationId(), l.getLocationName(), l.getLocationAddress()));
            }

            model.addAttribute("locations", locations);
            if(address != null) {
                model.addAttribute("selectedAddress", address);
            }

            return "location/list";
        } catch (Exception e) {
            logger.error(" 查询投放点列表失败", e);
            model.addAttribute("error", "数据库错误: " + e.getMessage());
            return "location/list";
        }
    }

    // 辅助方法：从locations列表中提取不重复的地址
    private List<String> getUniqueAddressesFromLocations(List<Location> locations) {
        return locations.stream()
                .map(Location::getLocationAddress)
                .distinct()
                .collect(Collectors.toList());
    }

    // JDBC直接查询方法（按地址筛选）
    private List<Location> directJdbcQueryByAddress(String address) {
        String sql = "SELECT location_id, location_name, location_address FROM location WHERE location_address = ?";
        return jdbcTemplate.query(sql,
                (rs, rowNum) -> {
                    Location location = new Location();
                    location.setLocationId(rs.getLong("location_id"));
                    location.setLocationName(rs.getString("location_name"));
                    location.setLocationAddress(rs.getString("location_address"));
                    return location;
                },
                address);
    }


    private List<Location> directJdbcQuery() {
        try {
            return jdbcTemplate.query(
                    "SELECT location_id,location_name,location_address FROM location",
                    (rs, rowNum) -> {
                        Location location = new Location();
                        location.setLocationId(rs.getLong("location_id"));
                        location.setLocationName(rs.getString("location_name"));
                        location.setLocationAddress(rs.getString("location_address"));
                        return location;
                    }
            );
        } catch (Exception e) {
            logger.error("JDBC查询失败", e);
            throw e;
        }
    }

    /**
     * 显示新增地点表单
     * 请求路径：GET /locations/new
     * @param model Spring MVC模型对象
     * @return 视图名称（对应templates/location/add.html ）
     */
    @GetMapping("/locations/new") // 映射GET /locations/new
    public String showAddForm(Model model) {
        model.addAttribute("location", new Location());
        return "location/add";

    }

    @GetMapping("/locations/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("location", locationMapper.findByLocationId(id));
        return "location/edit-form"; // 需要创建这个模板
    }

    @PostMapping("/locations/{id}/delete")
    public String locationDelete(@PathVariable Long id) {
        locationMapper.deleteById(id);
        return "redirect:/locations"; // 需要创建这个模板
    }

    @PostMapping("locations/{id}")
    public String locationEdit(@PathVariable Long id, @ModelAttribute Location location){
        location.setLocationId(id); // 确保ID设置
        locationMapper.updata(location);
        return "redirect:/locations";
    }

    @PostMapping("/locations/add")
    public String addLocation(Location location) {
// 添加非空检查
        if(location != null) {
            logger.info("添加投放点: {}", location.getLocationName());
            locationMapper.insert(location);
        }
        return "redirect:/locations";
    }


}