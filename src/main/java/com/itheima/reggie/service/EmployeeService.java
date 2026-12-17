package com.itheima.reggie.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.itheima.reggie.entity.Employee;

import java.util.List;

/**
 * 员工 Service 接口，继承 IService 获得通用业务方法
 */
public interface EmployeeService extends IService<Employee> {

    /**
     * 按条件查员工列表：name 模糊、status 等值，都可为 null
     */
    List<Employee> listByCondition(String name, Integer status);

    /**
     * 批量停用：把 ids 对应的员工 status 改为 0，返回受影响的行数
     */
    int disableByIds(List<Long> ids);
}
