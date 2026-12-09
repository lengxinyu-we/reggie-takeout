package com.itheima.reggie.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 员工实体类
 */
@Data
@TableName("employee")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Employee implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;                // 主键

    private String name;            // 姓名

    private String username;        // 用户名

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;        // 密码（MD5 加密后存储）：只接收前端提交，不随 JSON 响应返回

    private String phone;           // 手机号

    private String sex;             // 性别

    private String idNumber;        // 身份证号

    private Integer status;         // 状态 0:禁用，1:正常

    private Integer failCount;      // 连续登录失败次数

    private LocalDateTime firstFailTime;    // 本轮首次登录失败时间

    private LocalDateTime lockUntil;        // 锁定截止时间，为空表示未锁定

    private LocalDateTime createTime;   // 创建时间

    private LocalDateTime updateTime;   // 更新时间

    private Long createUser;        // 创建人

    private Long updateUser;        // 修改人
}
