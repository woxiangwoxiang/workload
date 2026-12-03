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
 * @ClassName:Teacher
 * @description: 教师目录 实体类
 * @author:dyy
 * @Version 3.0
 **/

@Data
    @Builder(toBuilder = true)
    @AllArgsConstructor
    @NoArgsConstructor
@TableName("sys_teacher")
@Schema(title = "Teacher对象", description = "教师目录")
    public class Teacher implements Serializable{

    private static final long serialVersionUID = 1L;
        @Schema(title = "序列号")
                @TableId(value = "id", type = IdType.AUTO)
        @ExcelProperty("序列号")
private Long id;
        @Schema(title = "姓名")
    @TableField("nameid")
@ExcelProperty("姓名")
private String nameid;
        @Schema(title = "工号")
    @TableField("employeeid")
@ExcelProperty("工号")
private String employeeid;
        @Schema(title = "归属部门")
    @TableField("department")
@ExcelProperty("归属部门")
private String department;
        @Schema(title = "统计年份")
    @TableField("yearid")
@ExcelProperty("统计年份")
private String yearid;
}
