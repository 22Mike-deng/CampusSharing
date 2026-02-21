package com.my.campussharing.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.my.campussharing.domain.Notification;
import com.my.campussharing.service.NotificationService;
import com.my.campussharing.mapper.NotificationMapper;
import org.springframework.stereotype.Service;

/**
* @author 20225080902007
* @description 针对表【notification(通知表)】的数据库操作Service实现
* @createDate 2025-11-11 20:23:35
*/
@Service
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification>
    implements NotificationService{

}




