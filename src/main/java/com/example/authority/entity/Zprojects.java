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
 * @ClassName:Zprojects
 * @description: 纵向项目 实体类
 * @author:dyy
 * @Version 3.0
 **/

@Data
    @Builder(toBuilder = true)
    @AllArgsConstructor
    @NoArgsConstructor
@TableName("sys_zprojects")
@Schema(title = "Zprojects对象", description = "纵向项目")
    public class Zprojects implements Serializable{

    private static final long serialVersionUID = 1L;
        @Schema(title = "序列号")
                @TableId(value = "id", type = IdType.AUTO)
        @ExcelProperty("序列号")
private Long id;
        @Schema(title = "申报年份")
    @TableField("reportyear")
@ExcelProperty("申报年份")
private String reportyear;
        @Schema(title = "项目/课题名称")
    @TableField("projectname")
@ExcelProperty("项目/课题名称")
private String projectname;
        @Schema(title = "项目来源")
    @TableField("projectsource")
@ExcelProperty("项目来源")
private String projectsource;
        @Schema(title = "负责人")
    @TableField("principal")
@ExcelProperty("负责人")
private String principal;
        @Schema(title = "参与人")
    @TableField("participants")
@ExcelProperty("参与人")
private String participants;
    @Schema(title = "项目起讫时间")
    @TableField("time")
    @ExcelProperty("项目起讫时间")
    private String time;
        @Schema(title = "绩点分配时间")
    @TableField("startendtime")
@ExcelProperty("绩点分配时间")
private String startendtime;
        @Schema(title = "合同经费(万元)")
    @TableField("contractcost")
@ExcelProperty("合同经费(万元)")
private Double contractcost;
        @Schema(title = "到款经费(万元)")
    @TableField("receivedcost")
@ExcelProperty("到款经费(万元)")
private Double receivedcost;
        @Schema(title = "项目级别")
    @TableField("projectlevel")
@ExcelProperty("项目级别")
private String projectlevel;
        @Schema(title = "第一年核算")
    @TableField("firstyear")
@ExcelProperty("第一年核算")
private String firstyear;
        @Schema(title = "第二年核算")
    @TableField("secondyear")
@ExcelProperty("第二年核算")
private String secondyear;
        @Schema(title = "第三年核算")
    @TableField("thirdyear")
@ExcelProperty("第三年核算")
private String thirdyear;
        @Schema(title = "第四年核算")
    @TableField("fourthyear")
@ExcelProperty("第四年核算")
private String fourthyear;
        @Schema(title = "第五年核算")
    @TableField("fifthyear")
@ExcelProperty("第五年核算")
private String fifthyear;
        @Schema(title = "当前年度核算")
    @TableField("currentyear")
@ExcelProperty("当前年度核算")
private String currentyear;
        @Schema(title = "备注")
    @TableField("comment")
@ExcelProperty("备注")
private String comment;
        @Schema(title = "总绩点")
    @TableField("alljidian")
@ExcelProperty("总绩点")
private String alljidian;
        @Schema(title = "文件名称")
    @TableField("fileid")
@ExcelProperty("文件名称")
private String fileid;
        @Schema(title = "文件上传")
    @TableField("fileupload")
@ExcelProperty("文件上传")
private String fileupload;
        @Schema(title = "核算年份")
    @TableField("yearid")
@ExcelProperty("核算年份")
private String yearid;
        @Schema(title = "佐证材料图片")
    @TableField("pictureid")
@ExcelProperty("佐证材料图片")
private String pictureid;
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
