package com.example.authority.entity;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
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
 * @ClassName:Pgworkload
 * @description: 导师指导工作量 实体类
 * @author:dyy
 * @Version 3.0
 **/

@Data
    @Builder(toBuilder = true)
    @AllArgsConstructor
    @NoArgsConstructor
@TableName("sys_pgworkload")
@Schema(title = "Pgworkload对象", description = "导师指导工作量")
    public class Pgworkload implements Serializable{

    private static final long serialVersionUID = 1L;
        @Schema(title = "序列号")
                @TableId(value = "id", type = IdType.AUTO)
        @ExcelProperty("序列号")
private Long id;
    @Schema(title = "学期")
    @TableField("semester")
    @ExcelProperty("学期")
    private String semester;
        @Schema(title = "导师姓名")
    @TableField("advisorname")
@ExcelProperty("导师姓名")
private String advisorname;
    @Schema(title = "工号")
    @TableField("employeeid")
    @ExcelProperty("工号")
    private String employeeid;
        @Schema(title = "归属部门")
    @TableField("department")
@ExcelProperty("归属部门")
private String department;
        @Schema(title = "学生姓名")
    @TableField("studentname")
@ExcelProperty("学生姓名")
private String studentname;
        @Schema(title = "学生年级")
    @TableField("studentgrade")
@ExcelProperty("学生年级")
private String studentgrade;
        @Schema(title = "学生学号")
    @TableField("studentid")
@ExcelProperty("学生学号")
private String studentid;
        @Schema(title = "工作当量")
    @TableField("workload")
@ExcelProperty("工作当量")
private Double workload;
        @Schema(title = "核算年份")
    @TableField("yearid")
@ExcelProperty("核算年份")
private String yearid;
        @Schema(title = "备注")
    @TableField("remarks")
@ExcelProperty("备注")
private String remarks;
        @Schema(title = "审核状态")
    @TableField("status")
@ExcelProperty("审核状态")
private String status;
        @Schema(title = "审核时间")
                @TableField(value = "update_time", fill = FieldFill.UPDATE)
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
@ExcelProperty("审核时间")
private LocalDateTime updateTime;
}
