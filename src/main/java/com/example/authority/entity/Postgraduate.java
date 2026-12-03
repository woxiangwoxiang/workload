package com.example.authority.entity;
import com.alibaba.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.time.LocalDateTime;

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
 * @ClassName:Postgraduate
 * @description: 研究生教学工作量 实体类
 * @author:dyy
 * @Version 3.0
 **/

@Data
    @Builder(toBuilder = true)
    @AllArgsConstructor
    @NoArgsConstructor
@TableName("sys_postgraduate")
@Schema(title = "Postgraduate对象", description = "研究生教学工作量")
    public class Postgraduate implements Serializable{

    private static final long serialVersionUID = 1L;
        @Schema(title = "序列号")
                @TableId(value = "id", type = IdType.AUTO)
        @ExcelProperty("序列号")
private Long id;
        @Schema(title = "学年")
    @TableField("academicyear")
@ExcelProperty("学年")
private String academicyear;
        @Schema(title = "学期")
    @TableField("semester")
@ExcelProperty("学期")
private String semester;
        @Schema(title = "任课教师")
    @TableField("name")
@ExcelProperty("任课教师")
private String name;
    @Schema(title = "工号")
    @TableField("employeeid")
    @ExcelProperty("工号")
    private String employeeid;
        @Schema(title = "归属部门")
    @TableField("department")
@ExcelProperty("归属部门")
private String department;
        @Schema(title = "教学班名称")
    @TableField("classname")
@ExcelProperty("教学班名称")
private String classname;
        @Schema(title = "课程名称")
    @TableField("coursename")
@ExcelProperty("课程名称")
private String coursename;
        @Schema(title = "开课单位")
    @TableField("unit")
@ExcelProperty("开课单位")
private String unit;
        @Schema(title = "所属课程分类")
    @TableField("category")
@ExcelProperty("所属课程分类")
private String category;
        @Schema(title = "计划学时数")
    @TableField("plannedhours")
@ExcelProperty("计划学时数")
private Double plannedhours;
        @Schema(title = "学生人数")
    @TableField("studentcount")
@ExcelProperty("学生人数")
private Integer studentcount;
        @Schema(title = "人数系数")
    @TableField("studentfactor")
@ExcelProperty("人数系数")
private Double studentfactor;
        @Schema(title = "权重系数")
    @TableField("weightfactor")
@ExcelProperty("权重系数")
private Integer weightfactor;
        @Schema(title = "工作当量")
    @TableField("workload")
@ExcelProperty("工作当量")
private Double workload;
        @Schema(title = "备注")
    @TableField("remarks")
@ExcelProperty("备注")
private String remarks;
        @Schema(title = "审核状态")
    @TableField("status")
@ExcelProperty("审核状态")
private String status;
    @Schema(title = "创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;
    @Schema(title = "审核时间")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ExcelProperty("审核时间")
    private LocalDateTime updateTime;
    @TableField(exist = false)
    @ExcelIgnore
    private Teacherinfo teacherinfo = new Teacherinfo ();
    @Schema(title = "核算年份")
    @TableField("yearid")
    @ExcelProperty("核算年份")
    private String yearid;
}
