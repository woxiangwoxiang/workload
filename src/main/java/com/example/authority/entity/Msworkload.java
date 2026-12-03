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
 * @ClassName:Msworkload
 * @description: 管理服务绩点 实体类
 * @author:dyy
 * @Version 3.0
 **/

@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
@TableName("sys_msworkload")
@Schema(title = "Msworkload对象", description = "管理服务绩点")
public class Msworkload implements Serializable{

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
    @Schema(title = "新教师助教绩点(汇总到教学)")
    @TableField("point1")
    @ExcelProperty("新教师助教绩点(汇总到教学)")
    private Double point1;
    @Schema(title = "班主任绩点")
    @TableField("point2")
    @ExcelProperty("班主任绩点")
    private Double point2;
    @Schema(title = "竞赛指导绩点")
    @TableField("point3")
    @ExcelProperty("竞赛指导绩点")
    private Double point3;
    @Schema(title = "院级中层绩点")
    @TableField("point4")
    @ExcelProperty("院级中层绩点")
    private Double point4;
    @Schema(title = "其他管理服务绩点")
    @TableField("point5")
    @ExcelProperty("其他管理服务绩点")
    private Double point5;
    @Schema(title = "统计年份")
    @TableField("yearid")
    @ExcelProperty("统计年份")
    private String yearid;
    @Schema(title = "年度管理服务绩点")
    @TableField("workload")
    @ExcelProperty("年度管理服务绩点")
    private Double workload;
    @Schema(title = "新增管理服务绩点1")
    @TableField("point6")
    @ExcelProperty("新增管理服务绩点1")
    private Double point6;
    @Schema(title = "新增管理服务绩点2")
    @TableField("point7")
    @ExcelProperty("新增管理服务绩点2")
    private Double point7;
    @Schema(title = "新增管理服务绩点3")
    @TableField("point8")
    @ExcelProperty("新增管理服务绩点3")
    private Double point8;
    @Schema(title = "备注")
    @TableField("remarks")
    @ExcelProperty("备注")
    private String remarks;
}
