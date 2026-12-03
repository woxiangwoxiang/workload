package com.example.authority.entity;
import com.alibaba.excel.annotation.ExcelIgnore;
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
 * @ClassName:Feedback
 * @description: 反馈修改 实体类
 * @author:dyy
 * @Version 3.0
 **/

@Data
    @Builder(toBuilder = true)
    @AllArgsConstructor
    @NoArgsConstructor
@TableName("sys_feedback")
@Schema(title = "Feedback对象", description = "反馈修改")
    public class Feedback implements Serializable{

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
        @Schema(title = "内容描述")
    @TableField("feedbackinfo")
@ExcelProperty("内容描述")
private String feedbackinfo;
        @Schema(title = "问题截图")
    @TableField("content")
@ExcelProperty("问题截图")
private String content;
        @Schema(title = "处理状态")
    @TableField("status")
@ExcelProperty("处理状态")
private String status;
        @Schema(title = "处理结果")
    @TableField("result")
@ExcelProperty("处理结果")
private String result;
        @Schema(title = "创建时间")
                @TableField(value = "create_time", fill = FieldFill.INSERT)
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
@ExcelProperty("创建时间")
private LocalDateTime createTime;
        @Schema(title = "修改时间")
                @TableField(value = "update_time", fill = FieldFill.UPDATE)
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
@ExcelProperty("修改时间")
private LocalDateTime updateTime;
        @Schema(title = "备注")
    @TableField("reason")
@ExcelProperty("备注")
private String reason;
    @ExcelIgnore
        @Schema(title = "文件名称")
    @TableField("fileid")
@ExcelProperty("文件名称")
private String fileid;
    @ExcelIgnore
        @Schema(title = "文件下载")
    @TableField("fileupload")
@ExcelProperty("文件下载")
private String fileupload;
    @Schema(title = "归属部门")
    @TableField("department")
    @ExcelProperty("归属部门")
    private String department;
}
