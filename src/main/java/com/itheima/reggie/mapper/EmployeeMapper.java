package com.itheima.reggie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itheima.reggie.entity.Employee;
import org.apache.ibatis.annotations.Mapper;

/**
 * 员工 Mapper 接口，继承 BaseMapper 获得通用增删改查方法
 */
@Mapper
public interface EmployeeMapper extends BaseMapper<Employee> {
}
