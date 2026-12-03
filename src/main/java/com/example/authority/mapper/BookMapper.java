package com.example.authority.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.authority.entity.Book;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 著作及教材 Mapper 接口
 * </p>
 *
 * @author baomidou
 * @since 2025-11-21
 */
@Mapper
public interface BookMapper extends BaseMapper<Book> {

}
