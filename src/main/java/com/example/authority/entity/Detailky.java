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
 * @ClassName:Detailky
 * @description: 科研绩点划拨记录 实体类
 * @author:dyy
 * @Version 3.0
 **/

@Data
    @Builder(toBuilder = true)
    @AllArgsConstructor
    @NoArgsConstructor
@TableName("sys_detailky")
@Schema(title = "Detailky对象", description = "科研绩点划拨记录")
    public class Detailky implements Serializable{

    private static final long serialVersionUID = 1L;
        @Schema(title = "序列号")
                @TableId(value = "id", type = IdType.AUTO)
        @ExcelProperty("序列号")
private Long id;
        @Schema(title = "所属目录")
    @TableField("directory")
@ExcelProperty("所属目录")
private String directory;
        @Schema(title = "所属名称")
    @TableField("belongingname")
@ExcelProperty("所属名称")
private String belongingname;
        @Schema(title = "划拨人")
    @TableField("allocator")
@ExcelProperty("划拨人")
private String allocator;
        @Schema(title = "划拨时间")
    @TableField("allocationtime")
@ExcelProperty("划拨时间")
private String allocationtime;
        @Schema(title = "划拨绩点数量")
    @TableField("workload")
@ExcelProperty("划拨绩点数量")
private Double workload;
        @Schema(title = "接收人")
    @TableField("recipient")
@ExcelProperty("接收人")
private String recipient;
        @Schema(title = "审核状态")
    @TableField("status")
@ExcelProperty("审核状态")
private String status;
    @ExcelIgnore
        @Schema(title = "文件名称")
    @TableField("fileid")
@ExcelProperty("文件名称")
private String fileid;
    @ExcelIgnore
        @Schema(title = "文件上传")
    @TableField("fileupload")
@ExcelProperty("文件上传")
private String fileupload;
        @Schema(title = "备注")
    @TableField("remarks")
@ExcelProperty("备注")
private String remarks;
        @Schema(title = "核算年份")
    @TableField("yearid")
@ExcelProperty("核算年份")
private String yearid;
    @ExcelIgnore
        @Schema(title = "佐证材料图片")
    @TableField("pictureid")
@ExcelProperty("佐证材料图片")
private String pictureid;
        @Schema(title = "审核意见")
    @TableField("opinion")
@ExcelProperty("审核意见")
private String opinion;
    @Schema(title = "归属部门")
    @TableField("department")
    @ExcelProperty("归属部门")
    private String department;
    @Schema(title = "审核时间")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ExcelProperty("审核时间")
    private LocalDateTime updateTime;
    @Schema(title = "接收人工号")
    @TableField("employeeid")
    @ExcelProperty("接收人工号")
    private String employeeid;
    @Schema(title = "划拨人工号")
    @TableField("allocatorid")
    @ExcelProperty("划拨人工号")
    private String allocatorid;
}
