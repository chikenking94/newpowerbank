package com.student.powerbank.entity;

// 导入Lombok注解
import lombok.Getter;
import lombok.Setter;

/**
 * 充电桩实体类
 * 使用Lombok自动生成getter/setter方法
 */

@Setter // Lombok注解：自动生成所有字段的setter方法
@Getter // Lombok注解：自动生成所有字段的getter方法
public class Charger {
    private Long chargerId;
    private String chargerName;
    private String status;
    private Long locationId;
}