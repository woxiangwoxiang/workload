package com.example.authority.service.impl;

import com.example.authority.entity.Book;
import com.example.authority.mapper.BookMapper;
import com.example.authority.service.BookService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;


/**
 * @program: authority-2026.0.3
 * @ClassName:BookServiceImpl
 * @description: 著作及教材 service实现类
 * @author:dyy
 * @Version 3.0
 **/
@Service
        public class BookServiceImpl extends ServiceImpl<BookMapper, Book>implements BookService {

        }
