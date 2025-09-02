package com.student.powerbank.controller;

// 导入相关类和接口
import com.student.powerbank.entity.RentalRecord; // 租借记录实体类
import com.student.powerbank.mapper.RentalRecordMapper; // 租借记录数据访问接口
import com.student.powerbank.mapper.UserMapper;
import com.student.powerbank.service.RentalService; // 租借业务服务类
import org.springframework.beans.factory.annotation.Autowired; // 依赖注入注解
import org.springframework.stereotype.Controller; // 标识为Spring MVC控制器
import org.springframework.ui.Model; // Spring MVC模型对象，用于向视图传递数据
import org.springframework.web.bind.annotation.*; // Spring Web相关注解
import java.util.List; // List集合接口

/**
 * 租借管理控制器
 * 功能：处理充电宝租借、归还和相关查询操作
 */
@Controller // 标识为Spring MVC控制器
@RequestMapping("/rental") // 类级别请求路径映射
public class RentalController {

    @Autowired // 自动注入租借业务服务
    private RentalService rentalService;

    @Autowired // 自动注入租借记录数据访问对象
    private RentalRecordMapper rentalRecordMapper;

    @Autowired
    private UserMapper userMapper;

    @PostMapping("/rent") // 映射POST /rental/rent
    public String rent(@RequestParam("chargerId") Long chargerId,
                       @RequestParam("userName") String userName) {
        rentalService.rentCharger(chargerId,userName); // 调用租借服务
        return "redirect:/chargers"; // 重定向到充电宝列表
    }

    /**
     * 通过记录ID归还充电宝
     * @param recordId 租借记录ID
     * @return 重定向到租借历史页
     */
    @PostMapping("/return/{recordId}") // 映射POST /rental/return/{recordId}
    public String returnCharger(@PathVariable("recordId") Long recordId) {
        rentalService.returnCharger(recordId); // 调用归还服务
        return "redirect:/rental/history"; // 重定向到历史记录
    }

    /**
     * 通过充电宝ID直接归还
     * @param chargerId 充电宝ID
     * @return 重定向到充电宝列表页
     */
    @PostMapping("/return/direct/{id}") // 映射POST /rental/return/direct/{id}
    public String returnChargerDirect(@PathVariable("id") Long chargerId) {
// 查询该充电宝的未归还记录
        RentalRecord activeRecord = rentalRecordMapper.findActiveByChargerId(chargerId);

        if (activeRecord != null) {
            rentalService.returnCharger(activeRecord.getId()); // 调用归还服务
        }
        return "redirect:/chargers"; // 重定向到充电宝列表
    }

    @PostMapping("/return/directRR/{id}") // 映射POST /rental/return/direct/{id}
    public String returnChargerDirectRR(Model model,
                                        @PathVariable("id") Long chargerId,
                                        @RequestParam("userName") String userName) {
// 查询该充电宝的未归还记录
        RentalRecord activeRecord = rentalRecordMapper.findActiveByChargerId(chargerId);

        if (activeRecord != null) {
            rentalService.returnCharger(activeRecord.getId()); // 调用归还服务
        }
        List<RentalRecord> records = rentalRecordMapper.findByUserName(userName); // 查询记录
        model.addAttribute("records", records); // 添加数据到模型
        return "rental/history"; // 重定向到充电宝列表
    }

    @GetMapping("/history/{userName}") // 映射GET /rental/history
    public String rentalHistory(Model model,
                                @PathVariable("userName") String userName) {
        List<RentalRecord> records = rentalRecordMapper.findByUserName(userName); // 查询记录
        model.addAttribute("records", records); // 添加数据到模型}
        return "rental/history"; // 返回历史记录视图
    }

    /**
     * 查询所有租借订单（可按状态筛选）
     * @param model Spring MVC模型对象
     * @param status 订单状态（可选参数）
     * @return 订单列表视图
     */
    @GetMapping("/orders") // 映射GET /rental/orders
    public String listOrders(Model model,
                             @RequestParam(required = false) String status) {
// 预留按状态筛选订单的逻辑
        return "rental/orders"; // 返回订单列表视图
    }
}