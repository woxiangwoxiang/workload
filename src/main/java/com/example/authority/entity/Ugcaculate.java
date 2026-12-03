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
 * @ClassName:Ugcaculate
 * @description: 本科教学工作量 实体类
 * @author:dyy
 * @Version 3.0
 **/

@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
@TableName("sys_ugcaculate")
@Schema(title = "Ugcaculate对象", description = "本科教学工作量")
public class Ugcaculate implements Serializable{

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
    @Schema(title = "主讲教师姓名")
    @TableField("teachersname")
    @ExcelProperty("主讲教师姓名")
    private String teachersname;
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
    @Schema(title = "教学班组成")
    @TableField("classcomposition")
    @ExcelProperty("教学班组成")
    private String classcomposition;
    @Schema(title = "理论总学时")
    @TableField("totaltheoryhours")
    @ExcelProperty("理论总学时")
    private Double totaltheoryhours;
    @Schema(title = "学生人数")
    @TableField("studentnumber")
    @ExcelProperty("学生人数")
    private Integer studentnumber;
    @Schema(title = "普通人数")
    @TableField("regularstudents")
    @ExcelProperty("普通人数")
    private Integer regularstudents;
    @Schema(title = "留学生数")
    @TableField("internationalstudents")
    @ExcelProperty("留学生数")
    private Integer internationalstudents;
    @Schema(title = "人数系数")
    @TableField("studentcoefficient")
    @ExcelProperty("人数系数")
    private Double studentcoefficient;
    @Schema(title = "课程系数")
    @TableField("coursecoefficient")
    @ExcelProperty("课程系数")
    private Double coursecoefficient;
    @Schema(title = "修正系数")
    @TableField("correctioncoefficient")
    @ExcelProperty("修正系数")
    private Double correctioncoefficient;
    @Schema(title = "绩点")
    @TableField("workload")
    @ExcelProperty("绩点")
    private Double workload;
    @Schema(title = "备注")
    @TableField("remarks")
    @ExcelProperty("备注")
    private String remarks;
    @Schema(title = "所属课程分类")
    @TableField("courseid")
    @ExcelProperty("所属课程分类")
    private String courseid;
    @Schema(title = "审核状态")
    @TableField("status")
    @ExcelProperty("审核状态")
    private String status;
    @Schema(title = "监考绩点扣除")
    @TableField("statusid")
    @ExcelProperty("监考绩点扣除")
    private Integer statusid;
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
