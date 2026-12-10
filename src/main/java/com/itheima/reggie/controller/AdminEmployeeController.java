package com.itheima.reggie.controller;

import com.itheima.reggie.common.Result;
import com.itheima.reggie.entity.Employee;
import com.itheima.reggie.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端员工接口：按编号查询一个账号
 * 请求地址 GET /admin/employee/{id}
 */
@Slf4j
@RestController
@RequestMapping("/admin")
public class AdminEmployeeController {

    /** 构造器注入，字段声明为 final */
    private final EmployeeService employeeService;

    public AdminEmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    /**
     * 按 id 查询员工
     * 查到返回 code 200 和员工数据，查不到 data 为 null 仍是 200，未登录由过滤器返回 401
     */
    @GetMapping("/employee/{id}")
    public Result<Employee> getById(@PathVariable Long id) {
        log.info("根据 id 查询员工：{}", id);
        return Result.success(employeeService.getById(id));
    }
}
