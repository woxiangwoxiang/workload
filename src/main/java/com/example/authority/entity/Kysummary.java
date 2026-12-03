package com.example.authority.entity;
import com.alibaba.excel.annotation.ExcelIgnore;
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
 * @ClassName:Kysummary
 * @description: 科研工作量汇总 实体类
 * @author:dyy
 * @Version 3.0
 **/

@Data
    @Builder(toBuilder = true)
    @AllArgsConstructor
    @NoArgsConstructor
@TableName("sys_kysummary")
@Schema(title = "Kysummary对象", description = "科研工作量汇总")
    public class Kysummary implements Serializable{

    private static final long serialVersionUID = 1L;
        @Schema(title = "序列号")
                @TableId(value = "id", type = IdType.AUTO)
        @ExcelProperty("序列号")
private Long id;
        @Schema(title = "归属部门")
    @TableField("department")
@ExcelProperty("归属部门")
private String department;
        @Schema(title = "姓名")
    @TableField("name")
@ExcelProperty("姓名")
private String name;
    @Schema(title = "工号")
    @TableField("employeeid")
    @ExcelProperty("工号")
    private String employeeid;
        @Schema(title = "纵向项目")
    @TableField("point1")
@ExcelProperty("纵向项目")
private Double point1;
        @Schema(title = "横向项目")
    @TableField("point2")
@ExcelProperty("横向项目")
private Double point2;
        @Schema(title = "科研论文")
    @TableField("point3")
@ExcelProperty("科研论文")
private Double point3;
        @Schema(title = "科研成果")
    @TableField("point4")
@ExcelProperty("科研成果")
private Double point4;
        @Schema(title = "高被引/热点论文")
    @TableField("point5")
@ExcelProperty("高被引/热点论文")
private Double point5;
        @Schema(title = "科研平台")
    @TableField("point6")
@ExcelProperty("科研平台")
private Double point6;
        @Schema(title = "科研工作量")
    @TableField("summary")
@ExcelProperty("科研工作量")
private Double summary;
        @Schema(title = "备注")
    @TableField("remarks")
@ExcelProperty("备注")
private String remarks;
        @Schema(title = "统计年份")
    @TableField("nowyear")
@ExcelProperty("统计年份")
private String nowyear;
    @TableField(exist = false)
    @ExcelIgnore
    private Teacherinfo teacherinfo = new Teacherinfo ();
}
