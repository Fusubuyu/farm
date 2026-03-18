package com.senior.domain.model;

import java.util.Date;
import java.util.List;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.senior.common.base.BaseEntity;

import lombok.Data;
import lombok.experimental.SuperBuilder;

/**
 * 用户对象 sys_user
 *
 *
 */
@Data
@SuperBuilder
public class SysUser extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 用户ID */
    @ExcelProperty(value = "用户ID")
    private Long userId;

    /** 部门ID */
    @ExcelIgnore
    private Long deptId;

    /** 用户账号 */
    @ExcelProperty(value = "用户账号")
    @NotBlank(message = "用户账号不能为空")
    @Size(min = 0, max = 30, message = "用户账号长度不能超过30个字符")
    private String userName;

    /** 用户昵称 */
    @ExcelProperty(value = "用户昵称")
    @Size(min = 0, max = 30, message = "用户昵称长度不能超过30个字符")
    private String nickName;

    /** 用户邮箱 */
    @ExcelProperty(value = "用户邮箱")
    @Email(message = "邮箱格式不正确")
    @Size(min = 0, max = 50, message = "邮箱长度不能超过50个字符")
    private String email;

    /** 手机号码 */
    @ExcelProperty(value = "手机号码")
    @Size(min = 0, max = 11, message = "手机号码长度不能超过11个字符")
    private String phonenumber;

    /** 用户性别 */
    @ExcelIgnore
    private String sex;

    @ExcelProperty(value = "用户性别")
    private String sexDesc;
    /** 用户头像 */
    @ExcelIgnore
    private String avatar;
    /** 密码 */
    @ExcelIgnore
    private String password;
    /** 盐加密 */
    @ExcelIgnore
    private String salt;
    /** 帐号状态（0正常 1停用） */
    @ExcelIgnore
    private String status;
    @ExcelProperty(value = "帐号状态")
    private String statusDesc;
    /** 删除标志（0代表存在 2代表删除） */
    @ExcelIgnore
    private String delFlag;
    /** 最后登录IP */
    @ExcelIgnore
    private String loginIp;
    /** 最后登录时间 */
    @ExcelIgnore
    private Date loginDate;
    /** 角色对象 */
    @ExcelIgnore
    private List<SysRole> roles;
    /** 角色组 */
    @ExcelIgnore
    private Long[] roleIds;
    /** 岗位组 */
    @ExcelIgnore
    private Long[] postIds;
    /** 角色ID */
    @ExcelIgnore
    private Long roleId;

    public SysUser() {

    }

    public SysUser(Long userId) {
        this.userId = userId;
    }

    public static boolean isAdmin(Long userId) {
        return userId != null && 1L == userId;
    }

    public String getSexDesc() {
        if ("0".equals(sex)) {
            return "男";
        } else if ("1".equals(sex)) {
            return "女";
        } else {
            return "未知";
        }
    }

    public String getStatusDesc() {
        if ("0".equals(status)) {
            return "正常";
        }
        if ("1".equals(status)) {
            return "停用";
        } else {
            return "";
        }
    }

    public boolean isAdmin() {
        return userId != null && 1L == userId;
    }

    @JsonIgnore
    @JsonProperty
    public String getPassword() {
        return password;
    }

}
