package com.itheima.reggie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itheima.reggie.entity.Employee;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 员工 Mapper 接口，继承 BaseMapper 获得通用增删改查方法
 */
@Mapper
public interface EmployeeMapper extends BaseMapper<Employee> {

    /**
     * 按编号查一个账号，SQL 写在 EmployeeMapper.xml 里
     * 条目里只有一句 select * from employee where id = #{id}
     */
    Employee getById(@Param("id") Long id);
}
