package com.senior.domain.model;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.senior.common.base.BaseEntity;

import lombok.Data;
import lombok.experimental.SuperBuilder;

/**
 * 角色表 sys_role
 *
 *
 */
@Data
@SuperBuilder
public class SysRole extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 角色ID */
    @ExcelProperty(value = "角色ID")
    private Long roleId;

    /** 角色名称 */
    @ExcelProperty(value = "角色名称")
    @NotBlank(message = "角色名称不能为空")
    @Size(min = 0, max = 30, message = "角色名称长度不能超过30个字符")
    private String roleName;

    /** 角色排序 */
    @ExcelIgnore
    private String roleSort;

    /** 数据范围（1：所有数据权限；2：自定义数据权限；3：本部门数据权限；4：本部门及以下数据权限；5：仅本人数据权限） */
    @ExcelIgnore
    private String dataScope;

    /** 菜单树选择项是否关联显示（ 0：父子不互相关联显示 1：父子互相关联显示） */
    @ExcelIgnore
    private boolean menuCheckStrictly;

    /** 部门树选择项是否关联显示（0：父子不互相关联显示 1：父子互相关联显示 ） */
    @ExcelIgnore
    private boolean deptCheckStrictly;

    /** 角色状态（0正常 1停用） */
    @ExcelIgnore
    private String status;

    @ExcelProperty(value = "角色状态")
    private String statusDesc;
    /** 删除标志（0代表存在 2代表删除） */
    @ExcelIgnore
    private String delFlag;
    /** 用户是否存在此角色标识 默认不存在 */
    @ExcelIgnore
    private boolean flag = false;
    /** 菜单组 */
    @ExcelIgnore
    private Long[] menuIds;
    /** 部门组（数据权限） */
    @ExcelIgnore
    private Long[] deptIds;

    public SysRole() {

    }

    public SysRole(Long roleId) {
        this.roleId = roleId;
    }

    public static boolean isAdmin(Long roleId) {
        return roleId != null && 1L == roleId;
    }

    public String getStatusDesc() {
        if ("0".equals(this.status)) {
            return "正常";
        } else if ("1".equals(this.status)) {
            return "停用";
        } else {
            return "";
        }
    }

    public boolean isAdmin() {
        return isAdmin(this.roleId);
    }

    public boolean isMenuCheckStrictly() {
        return menuCheckStrictly;
    }

    public boolean isDeptCheckStrictly() {
        return deptCheckStrictly;
    }

    public boolean isFlag() {
        return flag;
    }

}
