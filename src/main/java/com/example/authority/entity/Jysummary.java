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
 * @ClassName:Jysummary
 * @description: 教研工作量汇总 实体类
 * @author:dyy
 * @Version 3.0
 **/

@Data
    @Builder(toBuilder = true)
    @AllArgsConstructor
    @NoArgsConstructor
@TableName("sys_jysummary")
@Schema(title = "Jysummary对象", description = "教研工作量汇总")
    public class Jysummary implements Serializable{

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
        @Schema(title = "教学类项目")
    @TableField("point1")
@ExcelProperty("教学类项目")
private Double point1;
        @Schema(title = "教学论文")
    @TableField("point2")
@ExcelProperty("教学论文")
private Double point2;
        @Schema(title = "著作及教材")
    @TableField("point3")
@ExcelProperty("著作及教材")
private Double point3;
        @Schema(title = "教学成果")
    @TableField("point4")
@ExcelProperty("教学成果")
private Double point4;
        @Schema(title = "教学平台")
    @TableField("point5")
@ExcelProperty("教学平台")
private Double point5;
        @Schema(title = "教研工作量")
    @TableField("summary")
@ExcelProperty("教研工作量")
private Double summary;
        @Schema(title = "备注")
    @TableField("remarks")
@ExcelProperty("备注")
private String remarks;
        @Schema(title = "统计年份")
    @TableField("nowyear")
@ExcelProperty("统计年份")
private String nowyear;
}
