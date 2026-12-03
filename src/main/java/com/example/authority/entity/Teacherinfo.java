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
 * @ClassName:Teacherinfo
 * @description: 教师信息 实体类
 * @author:dyy
 * @Version 3.0
 **/

@Data
    @Builder(toBuilder = true)
    @AllArgsConstructor
    @NoArgsConstructor
@TableName("sys_teacherinfo")
@Schema(title = "Teacherinfo对象", description = "教师信息")
    public class Teacherinfo implements Serializable{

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
        @Schema(title = "考核类型")
    @TableField("evaluationtype")
@ExcelProperty("考核类型")
private String evaluationtype;
        @Schema(title = "X岗等级")
    @TableField("positionlevel")
@ExcelProperty("X岗等级")
private String positionlevel;
        @Schema(title = "教学工作量基准")
    @TableField("teachingstandard")
@ExcelProperty("教学工作量基准")
private Double teachingstandard;
        @Schema(title = "研究工作量基准")
    @TableField("researchstandard")
@ExcelProperty("研究工作量基准")
private Double researchstandard;
        @Schema(title = "管理服务工作量基准")
    @TableField("msstandard")
@ExcelProperty("管理服务工作量基准")
private Double msstandard;
        @Schema(title = "考核月份")
    @TableField("evaluationmonth")
@ExcelProperty("考核月份")
private String evaluationmonth;
        @Schema(title = "年度教学绩点")
    @TableField("teachingpoints")
@ExcelProperty("年度教学绩点")
private Double teachingpoints;
        @Schema(title = "年度研究绩点")
    @TableField("researchpoints")
@ExcelProperty("年度研究绩点")
private Double researchpoints;
        @Schema(title = "年度管理服务绩点")
    @TableField("mspoints")
@ExcelProperty("年度管理服务绩点")
private Double mspoints;
        @Schema(title = "合计超工作量绩点")
    @TableField("excesspoints")
@ExcelProperty("合计超工作量绩点")
private Double excesspoints;
        @Schema(title = "合计酬金")
    @TableField("compensation")
@ExcelProperty("合计酬金")
private Double compensation;
        @Schema(title = "统计年份")
    @TableField("yearid")
@ExcelProperty("统计年份")
private String yearid;
        @Schema(title = "职称")
    @TableField("employid")
@ExcelProperty("职称")
private String employid;
        @Schema(title = "特殊工作量基准备注")
    @TableField("remarks")
    @ExcelProperty("特殊工作量基准备注")
    private String remarks;
}
