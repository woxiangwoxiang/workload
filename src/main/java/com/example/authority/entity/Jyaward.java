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
 * @ClassName:Jyaward
 * @description: 教学成果 实体类
 * @author:dyy
 * @Version 3.0
 **/

@Data
    @Builder(toBuilder = true)
    @AllArgsConstructor
    @NoArgsConstructor
@TableName("sys_jyaward")
@Schema(title = "Jyaward对象", description = "教学成果")
    public class Jyaward implements Serializable{

    private static final long serialVersionUID = 1L;
        @Schema(title = "序列号")
                @TableId(value = "id", type = IdType.AUTO)
        @ExcelProperty("序列号")
private Long id;
        @Schema(title = "成果奖名称")
    @TableField("name")
@ExcelProperty("成果奖名称")
private String name;
        @Schema(title = "获奖人（署名情况）")
    @TableField("author")
@ExcelProperty("获奖人（署名情况）")
private String author;
        @Schema(title = "获奖等级")
    @TableField("level")
@ExcelProperty("获奖等级")
private String level;
        @Schema(title = "获奖时间")
    @TableField("time")
@ExcelProperty("获奖时间")
private String time;
        @Schema(title = "获奖单位")
    @TableField("granting")
@ExcelProperty("获奖单位")
private String granting;
        @Schema(title = "授予奖项单位")
    @TableField("organization")
@ExcelProperty("授予奖项单位")
private String organization;
        @Schema(title = "单位排名")
    @TableField("ranking")
@ExcelProperty("单位排名")
private String ranking;
        @Schema(title = "绩点")
    @TableField("workload")
@ExcelProperty("绩点")
private Double workload;
        @Schema(title = "备注")
    @TableField("remarks")
@ExcelProperty("备注")
private String remarks;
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
    @ExcelIgnore
        @Schema(title = "佐证材料图片")
    @TableField("pictureid")
@ExcelProperty("佐证材料图片")
private String pictureid;
        @Schema(title = "核算年份")
    @TableField("yearid")
@ExcelProperty("核算年份")
private String yearid;
        @Schema(title = "审核状态")
    @TableField("status")
@ExcelProperty("审核状态")
private String status;
        @Schema(title = "审核意见")
    @TableField("opinion")
@ExcelProperty("审核意见")
private String opinion;
    @Schema(title = "审核时间")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ExcelProperty("审核时间")
    private LocalDateTime updateTime;
    @ExcelIgnore
    @Schema(title = "是否划拨绩点")
    @TableField("statusid")
    @ExcelProperty("是否划拨绩点")
    private Long statusid;
    @Schema(title = "填报人")
    @TableField("nameid")
    @ExcelProperty("填报人")
    private String nameid;
    @Schema(title = "填报人工号")
    @TableField("employeeid")
    @ExcelProperty("填报人工号")
    private String employeeid;
}
