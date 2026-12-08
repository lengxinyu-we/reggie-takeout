package com.itheima.reggie.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户实体类（用户端手机号登录的用户）
 */
@Data
@TableName("user")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;            // 主键

    private String name;        // 姓名

    private String phone;       // 手机号

    private String sex;         // 性别

    private String idNumber;    // 身份证号

    private String avatar;      // 头像

    private Integer status;     // 状态 0:禁用，1:正常
}
