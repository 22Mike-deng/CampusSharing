package com.my.campussharing.service;

/**
 * 邮箱服务接口
 * @author 20225080902007
 * @description 用于发送邮件的服务接口
 * @createDate 2025-12-18
 */
public interface EmailService {
    
    /**
     * 发送简单文本邮件
     * @param to 收件人邮箱地址
     * @param subject 邮件主题
     * @param content 邮件内容
     * @return 是否发送成功
     */
    boolean sendSimpleEmail(String to, String subject, String content);
    
    /**
     * 发送HTML邮件
     * @param to 收件人邮箱地址
     * @param subject 邮件主题
     * @param htmlContent HTML格式的邮件内容
     * @return 是否发送成功
     */
    boolean sendHtmlEmail(String to, String subject, String htmlContent);
    
    /**
     * 发送带附件的邮件
     * @param to 收件人邮箱地址
     * @param subject 邮件主题
     * @param content 邮件内容
     * @param filePath 附件文件路径
     * @return 是否发送成功
     */
    boolean sendEmailWithAttachment(String to, String subject, String content, String filePath);
}
