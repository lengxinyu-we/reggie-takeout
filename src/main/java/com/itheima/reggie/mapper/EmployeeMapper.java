package com.itheima.reggie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itheima.reggie.entity.Employee;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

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

    /**
     * 按条件查员工列表，name 模糊匹配、status 等值，都可为 null
     * SQL 用动态标签写在 EmployeeMapper.xml 里
     */
    List<Employee> list(@Param("name") String name, @Param("status") Integer status);
}
