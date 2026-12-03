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
 * @ClassName:Jypaper
 * @description: 教学论文 实体类
 * @author:dyy
 * @Version 3.0
 **/

@Data
    @Builder(toBuilder = true)
    @AllArgsConstructor
    @NoArgsConstructor
@TableName("sys_jypaper")
@Schema(title = "Jypaper对象", description = "教学论文")
    public class Jypaper implements Serializable{

    private static final long serialVersionUID = 1L;
        @Schema(title = "序列号")
                @TableId(value = "id", type = IdType.AUTO)
        @ExcelProperty("序列号")
private Long id;
        @Schema(title = "作者（署名情况）")
    @TableField("author")
@ExcelProperty("作者（署名情况）")
private String author;
        @Schema(title = "论文题目")
    @TableField("title")
@ExcelProperty("论文题目")
private String title;
        @Schema(title = "发表时间、ISSN")
    @TableField("time")
@ExcelProperty("发表时间、ISSN")
private String time;
        @Schema(title = "发表刊物/卷期页")
    @TableField("journal")
@ExcelProperty("发表刊物/卷期页")
private String journal;
        @Schema(title = "第一作者及其署名单位")
    @TableField("firstauthor")
@ExcelProperty("第一作者及其署名单位")
private String firstauthor;
        @Schema(title = "通讯作者及其署名单位")
    @TableField("cfirstauthor")
@ExcelProperty("通讯作者及其署名单位")
private String cfirstauthor;
        @Schema(title = "刊物级别")
    @TableField("level")
@ExcelProperty("刊物级别")
private String level;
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
        @Schema(title = "文件上传")
    @TableField("fileupload")
@ExcelProperty("文件上传")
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
