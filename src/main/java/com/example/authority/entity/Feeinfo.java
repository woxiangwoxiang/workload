package com.example.authority.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

    import lombok.experimental.Accessors;


/**
 * @program: authority-2026.0.3
 * @ClassName:Feeinfo
 * @description: 酬金信息 实体类
 * @author:dyy
 * @Version 3.0
 **/

@Data
    @Builder(toBuilder = true)
    @AllArgsConstructor
    @NoArgsConstructor
@TableName("sys_feeinfo")
@Schema(title = "Feeinfo对象", description = "酬金信息")
    public class Feeinfo implements Serializable{

    private static final long serialVersionUID = 1L;
        @Schema(title = "序列号")
                @TableId(value = "id", type = IdType.AUTO)
        @ExcelProperty("序列号")
private Long id;
        @Schema(title = "姓名")
    @TableField("name")
@ExcelProperty("姓名")
private String name;
    @Schema(title = "工号")
    @TableField("employeeid")
    @ExcelProperty("工号")
    private String employeeid;
        @Schema(title = "归属部门")
    @TableField("department")
@ExcelProperty("归属部门")
private String department;
        @Schema(title = "优课优酬1")
    @TableField("quality1")
@ExcelProperty("优课优酬1")
private Double quality1;
        @Schema(title = "优课优酬1备注")
    @TableField("qualityremark1")
@ExcelProperty("优课优酬1备注")
private String qualityremark1;
        @Schema(title = "优课优酬2")
    @TableField("quality2")
@ExcelProperty("优课优酬2")
private Double quality2;
        @Schema(title = "优课优酬2备注")
    @TableField("qualityremark2")
@ExcelProperty("优课优酬2备注")
private String qualityremark2;
        @Schema(title = "研究生招生面试酬金")
    @TableField("interviewfee")
@ExcelProperty("研究生招生面试酬金")
private Double interviewfee;
        @Schema(title = "督导工作酬金")
    @TableField("supervisionfee")
@ExcelProperty("督导工作酬金")
private Double supervisionfee;
        @Schema(title = "支部工作酬金")
    @TableField("partyfee")
@ExcelProperty("支部工作酬金")
private Double partyfee;
        @Schema(title = "青年教师导师酬金")
    @TableField("teacherfee")
@ExcelProperty("青年教师导师酬金")
private Double teacherfee;
        @Schema(title = "其他酬金1")
    @TableField("otherfee1")
@ExcelProperty("其他酬金1")
private Double otherfee1;
        @Schema(title = "其他酬金1备注")
    @TableField("otherremark1")
@ExcelProperty("其他酬金1备注")
private String otherremark1;
        @Schema(title = "其他酬金2")
    @TableField("otherfee2")
@ExcelProperty("其他酬金2")
private Double otherfee2;
        @Schema(title = "其他酬金2备注")
    @TableField("otherremark2")
@ExcelProperty("其他酬金2备注")
private String otherremark2;
        @Schema(title = "其他酬金3")
    @TableField("otherfee3")
@ExcelProperty("其他酬金3")
private Double otherfee3;
        @Schema(title = "其他酬金3备注")
    @TableField("otherremark3")
@ExcelProperty("其他酬金3备注")
private String otherremark3;
        @Schema(title = "统计年份")
    @TableField("yearid")
@ExcelProperty("统计年份")
private String yearid;
        @Schema(title = "年度合计酬金")
    @TableField("money")
@ExcelProperty("年度合计酬金")
private Double money;
}
