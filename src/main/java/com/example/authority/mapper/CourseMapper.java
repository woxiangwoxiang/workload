package com.example.authority.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.authority.entity.Course;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 课程目录 Mapper 接口
 * </p>
 *
 * @author baomidou
 * @since 2025-08-27
 */
@Mapper
public interface CourseMapper extends BaseMapper<Course> {

}
