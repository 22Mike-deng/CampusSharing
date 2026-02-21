package com.my.campussharing.service;

import com.my.campussharing.domain.Comment;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author 20225080902007
* @description 针对表【comment(评论表)】的数据库操作Service
* @createDate 2025-11-11 20:23:34
*/
public interface CommentService extends IService<Comment> {

    /**
     * 新增评论和回复评论
     * @param comment 评论信息
     * @return 是否成功
     */
    boolean addComment(Comment comment);

}
