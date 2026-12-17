package com.itheima.reggie.controller;

import com.itheima.reggie.common.Result;
import com.itheima.reggie.common.ResultCode;
import com.itheima.reggie.common.exception.BusinessException;
import com.itheima.reggie.entity.Employee;
import com.itheima.reggie.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 管理端员工接口：按编号查一个账号、按条件查列表
 * 请求地址 GET /admin/employee/{id}、GET /admin/employees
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

    /**
     * 员工列表：姓名模糊、状态等值，两个参数都可选
     * 都不传查全部，传哪个加哪个条件，都传两个条件同时生效
     */
    @GetMapping("/employees")
    public Result<List<Employee>> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        log.info("按条件查询员工列表：name={}, status={}", name, status);
        return Result.success(employeeService.listByCondition(name, status));
    }

    /**
     * 批量停用：请求体是 id 数组，如 [3, 4]，返回实际停用的行数
     * 空数组直接抛业务异常返回 400，避免拼出 where id in () 的非法 SQL
     */
    @PutMapping("/employees/disable")
    public Result<Integer> disable(@RequestBody List<Long> ids) {
        log.info("批量停用员工：ids={}", ids);
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "id 数组不能为空");
        }
        return Result.success(employeeService.disableByIds(ids));
    }
}
