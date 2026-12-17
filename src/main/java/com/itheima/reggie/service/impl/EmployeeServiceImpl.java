package com.itheima.reggie.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itheima.reggie.entity.Employee;
import com.itheima.reggie.mapper.EmployeeMapper;
import com.itheima.reggie.service.EmployeeService;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.List;

/**
 * 员工 Service 实现类
 */
@Service
public class EmployeeServiceImpl extends ServiceImpl<EmployeeMapper, Employee> implements EmployeeService {

    /**
     * 按编号查员工：改走 Mapper 里手写的 SQL（EmployeeMapper.xml 中的 getById）
     */
    @Override
    public Employee getById(Serializable id) {
        return baseMapper.getById((Long) id);
    }

    /**
     * 按条件查列表：走 Mapper 里手写的动态 SQL（EmployeeMapper.xml 中的 list）
     */
    @Override
    public List<Employee> listByCondition(String name, Integer status) {
        return baseMapper.list(name, status);
    }

    /**
     * 批量停用：走 Mapper 里手写的 foreach update（EmployeeMapper.xml 中的 disableByIds）
     */
    @Override
    public int disableByIds(List<Long> ids) {
        return baseMapper.disableByIds(ids);
    }
}
