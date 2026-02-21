package com.my.campussharing.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.my.campussharing.domain.Comment;
import com.my.campussharing.service.CommentService;
import com.my.campussharing.mapper.CommentMapper;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
* @author 20225080902007
* @description 针对表【comment(评论表)】的数据库操作Service实现
* @createDate 2025-11-11 20:23:34
*/
@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment>
    implements CommentService{

    @Override
    public boolean addComment(Comment comment) {
        //设置创建时间和更新时间
        comment.setCreateTime(new Date());
        comment.setUpdateTime(new Date());
        //设置是否删除为0
        comment.setIsDeleted(0);
        //新增评论
        return this.save(comment);
    }

}




