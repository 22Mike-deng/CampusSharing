package com.my.campussharing.controller.api;

import com.my.campussharing.common.AjaxResult;
import com.my.campussharing.config.FileUploadConfig;
import com.my.campussharing.domain.User;
import com.my.campussharing.dto.EmailVerificationCodeDTO;
import com.my.campussharing.dto.PasswordUpdateRequestDTO;
import com.my.campussharing.service.EmailService;
import com.my.campussharing.service.RedisService;
import com.my.campussharing.service.UserService;
import com.my.campussharing.utils.Md5Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import java.util.HashMap;


import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Date;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * @author 20225080902007
 * @description 用户个人信息管理控制器
 * @createDate 2025-12-15
 */
@RestController
@RequestMapping("/api/user")
public class UserInfoController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private FileUploadConfig fileUploadConfig;
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private RedisService redisService;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 根据ID获取用户详情
     * @param id 用户ID
     * @return 用户详情
     */
    @GetMapping("/info/{id}")
    public AjaxResult getUserInfoById(@PathVariable Long id) {
        try {
            return AjaxResult.success("获取用户详情成功", userService.getUserById(id));
        } catch (Exception e) {
            return AjaxResult.error("获取用户详情失败：" + e.getMessage());
        }
    }

    /**
     * 更新用户信息
     * @param id 用户ID
     * @param user 用户信息
     * @return 更新结果
     */
    @PutMapping("/info/{id}")
    public AjaxResult updateUserInfo(@PathVariable Long id, @RequestBody User user) {
        try {
            // 检查用户是否存在
            User existingUser = userService.getById(id);
            if (existingUser == null) {
                return AjaxResult.error("用户不存在");
            }

            // 如果前端传递了username字段，则检查
            if (user.getUsername() != null) {
                // 如果修改了用户名，检查新用户名是否已存在于数据库中（排除当前用户）
                if (!user.getUsername().equals(existingUser.getUsername())) {
                    // 检查数据库中是否已有其他用户使用该用户名
                    QueryWrapper<User> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("username", user.getUsername());
                    queryWrapper.ne("id", id); // 排除当前用户
                    if (userService.count(queryWrapper) > 0) {
                        return AjaxResult.error("用户名已存在！");
                    }
                    // 更新用户名
                    existingUser.setUsername(user.getUsername());
                }
            }

            // 更新允许修改的字段，只更新前端传递的非空字段
            if (user.getNickname() != null) {
                existingUser.setNickname(user.getNickname());
            }
            if (user.getGender() != null) {
                existingUser.setGender(user.getGender());
            }
            if (user.getBirthDate() != null) {
                existingUser.setBirthDate(user.getBirthDate());
            }
            // 移除直接修改邮箱的逻辑，邮箱只能通过专门的绑定/换绑接口修改
            if (user.getPhone() != null) {
                existingUser.setPhone(user.getPhone());
            }
            existingUser.setUpdateTime(new Date());
            
            boolean result = userService.updateById(existingUser);
            if (result) {
                // 删除相关的Redis缓存，确保下次获取时从数据库读取最新数据
                try {
                    // 1. 删除基于用户ID的缓存
                    String userIdCacheKey = "wechat:user:" + id;
                    redisTemplate.delete(userIdCacheKey);
                    
                    // 2. 获取用户的openid，用于删除基于openid的缓存
                    String openid = existingUser.getWechat_openid();
                    if (openid != null && !openid.trim().isEmpty()) {
                        String openidCacheKey = "wechat:openid:" + openid;
                        redisTemplate.delete(openidCacheKey);
                    }
                    
                    System.out.println("成功删除用户ID为" + id + "的Redis缓存");
                } catch (Exception e) {
                    System.err.println("删除Redis缓存失败：" + e.getMessage());
                    // 不影响主流程，继续返回成功
                }
                return AjaxResult.success("更新用户信息成功");
            } else {
                return AjaxResult.error("更新用户信息失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("更新用户信息失败：" + e.getMessage());
        }
    }

    /**
   * 修改用户密码
   * @param id 用户ID
   * @param passwordUpdateRequestDTO 密码修改请求
   * @return 修改结果
   */
  @PutMapping("/password/{id}")
  public AjaxResult updateUserPassword(@PathVariable Long id, @RequestBody PasswordUpdateRequestDTO passwordUpdateRequestDTO) {
    try {
      // 检查用户是否存在
      User user = userService.getById(id);
      if (user == null) {
        return AjaxResult.error("用户不存在");
      }
      
      // 验证旧密码
      if (!Md5Util.verify(passwordUpdateRequestDTO.getOldPassword(), user.getPassword())) {
        return AjaxResult.error("旧密码错误");
      }
      
      // 验证新密码长度
      if (passwordUpdateRequestDTO.getNewPassword() == null || passwordUpdateRequestDTO.getNewPassword().trim().isEmpty() || passwordUpdateRequestDTO.getNewPassword().length() < 6) {
        return AjaxResult.error("新密码长度不能少于6位");
      }
      
      // 更新密码
      user.setPassword(Md5Util.encrypt(passwordUpdateRequestDTO.getNewPassword()));
      user.setUpdateTime(new Date());
      
      boolean result = userService.updateById(user);
      if (result) {
        return AjaxResult.success("修改密码成功");
      } else {
        return AjaxResult.error("修改密码失败");
      }
    } catch (Exception e) {
      return AjaxResult.error("修改密码失败：" + e.getMessage());
    }
  }

    /**
     * 上传用户头像
     * @param file 头像文件
     * @return 文件访问路径
     */
    @PostMapping("/avatar/upload")
    public AjaxResult uploadAvatar(@RequestParam("file") MultipartFile file) {
        try {
            // 参数验证
            if (file == null || file.isEmpty()) {
                return AjaxResult.error("上传文件不能为空");
            }
            
            // 验证文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return AjaxResult.error("只能上传图片文件");
            }
            
            // 验证文件大小（限制为5MB）
            if (file.getSize() > 5 * 1024 * 1024) {
                return AjaxResult.error("图片大小不能超过5MB");
            }
            
            // 获取原始文件名和扩展名
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null) {
                return AjaxResult.error("文件名不能为空");
            }
            
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            if (fileExtension == null || fileExtension.isEmpty()) {
                return AjaxResult.error("文件必须包含扩展名");
            }
            
            // 生成唯一文件名
            String newFileName = UUID.randomUUID().toString() + fileExtension;
            
            // 使用配置文件中定义的头像上传路径
            String uploadDir = fileUploadConfig.getAvatarPath();
            
            // 处理相对路径，确保路径是绝对路径
            if (uploadDir.startsWith("./")) {
                // 如果是相对路径，转换为绝对路径
                String projectRoot = System.getProperty("user.dir");
                uploadDir = projectRoot + uploadDir.substring(1);
            }
            
            Path uploadPath = Paths.get(uploadDir);
            if (!uploadPath.toFile().exists()) {
                uploadPath.toFile().mkdirs();
            }
            
            // 保存文件
            String filePath = uploadDir + File.separator + newFileName;
            File dest = new File(filePath);
            file.transferTo(dest);
            
            // 构建文件访问URL - 使用配置的静态资源映射路径
            String fileAccessUrl = "/avatar/" + newFileName;
            
            // 返回文件访问路径
            return AjaxResult.success("上传成功", fileAccessUrl);
        } catch (IOException e) {
            return AjaxResult.error("文件上传失败：" + e.getMessage());
        } catch (Exception e) {
            return AjaxResult.error("上传头像失败：" + e.getMessage());
        }
    }

    /**
     * 更新用户头像
     * @param id 用户ID
     * @param request 请求体，包含头像URL
     * @return 更新结果
     */
    @PutMapping("/avatar/{id}")
    public AjaxResult updateUserAvatar(@PathVariable Long id, @RequestBody java.util.Map<String, String> request) {
        try {
            // 获取头像URL
            String avatarUrl = request.get("avatarUrl");
            
            // 参数验证
            if (avatarUrl == null || avatarUrl.trim().isEmpty()) {
                return AjaxResult.error("头像URL不能为空");
            }
            
            // 检查用户是否存在
            User user = userService.getById(id);
            if (user == null) {
                return AjaxResult.error("用户不存在");
            }
            
            // 更新用户头像
            user.setAvatar(avatarUrl);
            user.setUpdateTime(new Date());
            
            boolean result = userService.updateById(user);
            if (result) {
                return AjaxResult.success("更新用户头像成功");
            } else {
                return AjaxResult.error("更新用户头像失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("更新用户头像失败：" + e.getMessage());
        }
    }
    
    /**
     * 发送验证码
     * @param id 用户ID
     * @return 发送结果
     */
    @GetMapping("/send-verify-code/{id}")
    public AjaxResult sendVerificationCode(@PathVariable Long id) {
        try {
            // 检查用户是否存在
            User user = userService.getById(id);
            if (user == null) {
                return AjaxResult.error("用户不存在");
            }
            
            // 检查用户是否绑定邮箱
            if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
                return AjaxResult.error("用户未绑定邮箱");
            }
            
            // 生成6位随机验证码
            String verificationCode = String.format("%06d", new Random().nextInt(999999));
            
            // 发送验证码到用户邮箱
            String subject = "校园共享平台 - 密码修改验证码";
            String content = String.format("您的密码修改验证码为：%s，验证码有效期为5分钟，请及时使用。", verificationCode);
            boolean sendResult = emailService.sendSimpleEmail(user.getEmail(), subject, content);
            
            if (!sendResult) {
                return AjaxResult.error("发送验证码失败，请稍后重试");
            }
            
            // 将验证码存储到Redis中，设置5分钟过期时间
            String redisKey = "verify_code:user:" + id;
            redisService.setCache(redisKey, verificationCode, 300L);
            
            return AjaxResult.success("验证码发送成功，请查收邮箱");
        } catch (Exception e) {
            return AjaxResult.error("发送验证码失败：" + e.getMessage());
        }
    }
    
    /**
     * 通过验证码修改密码
     * @param id 用户ID
     * @param emailVerificationCodeDTO 验证码修改密码请求
     * @return 修改结果
     */
    @PutMapping("/password/verify-code/{id}")
    public AjaxResult updatePasswordByVerificationCode(@PathVariable Long id, @RequestBody EmailVerificationCodeDTO emailVerificationCodeDTO) {
        try {
            // 检查用户是否存在
            User user = userService.getById(id);
            if (user == null) {
                return AjaxResult.error("用户不存在");
            }
            
            // 验证新密码长度
            if (emailVerificationCodeDTO.getNewPassword() == null || emailVerificationCodeDTO.getNewPassword().trim().isEmpty() || emailVerificationCodeDTO.getNewPassword().length() < 6) {
                return AjaxResult.error("新密码长度不能少于6位");
            }
            
            // 从Redis中获取验证码
            String redisKey = "verify_code:user:" + id;
            String storedVerificationCode = (String) redisService.getCache(redisKey);
            
            // 验证验证码
            if (storedVerificationCode == null || !storedVerificationCode.equals(emailVerificationCodeDTO.getVerificationCode())) {
                return AjaxResult.error("验证码无效或已过期");
            }
            
            // 更新密码
            user.setPassword(Md5Util.encrypt(emailVerificationCodeDTO.getNewPassword()));
            user.setUpdateTime(new Date());
            
            boolean result = userService.updateById(user);
            if (result) {
                // 删除已使用的验证码
                redisService.deleteCache(redisKey);
                return AjaxResult.success("修改密码成功");
            } else {
                return AjaxResult.error("修改密码失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("修改密码失败：" + e.getMessage());
        }
    }
    
    /**
     * 发送邮箱绑定验证码
     * @param id 用户ID
     * @param request 包含邮箱地址的请求体
     * @return 发送结果
     */
    @PostMapping("/send-bind-email-code/{id}")
    public AjaxResult sendBindEmailCode(@PathVariable Long id, @RequestBody Map<String, String> request) {
        try {
            // 检查用户是否存在
            User user = userService.getById(id);
            if (user == null) {
                return AjaxResult.error("用户不存在");
            }
            
            // 获取原邮箱和新邮箱
            String email = request.get("email");
            String newEmail = request.get("newEmail");
            
            // 生成6位随机验证码
            String verificationCode = String.format("%06d", new Random().nextInt(999999));
            
            // 发送验证码的邮箱
            String emailToSend;
            // 最终要绑定的邮箱
            String finalEmail;
            
            // 区分邮箱绑定和换绑场景
            if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
                // 绑定场景：用户还没有绑定邮箱
                if (email == null || email.trim().isEmpty()) {
                    return AjaxResult.error("邮箱地址不能为空");
                }
                
                // 验证邮箱格式
                if (!email.matches("^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_-]+)+$")) {
                    return AjaxResult.error("邮箱格式不正确");
                }
                
                // 检查邮箱是否已被其他用户绑定
                QueryWrapper<User> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("email", email);
                if (userService.count(queryWrapper) > 0) {
                    return AjaxResult.error("该邮箱已被其他用户绑定");
                }
                
                // 发送验证码到要绑定的邮箱
                emailToSend = email;
                finalEmail = email;
            } else {
                // 换绑场景：用户已经绑定了邮箱
                if (email == null || email.trim().isEmpty()) {
                    return AjaxResult.error("原邮箱地址不能为空");
                }
                
                // 验证原邮箱是否属于当前用户
                if (!email.equals(user.getEmail())) {
                    return AjaxResult.error("原邮箱不正确，验证码发送失败");
                }
                
                // 验证新邮箱
                if (newEmail == null || newEmail.trim().isEmpty()) {
                    return AjaxResult.error("新邮箱地址不能为空");
                }
                
                // 验证新邮箱格式
                if (!newEmail.matches("^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_-]+)+$")) {
                    return AjaxResult.error("新邮箱格式不正确");
                }
                
                // 检查新邮箱是否已被其他用户绑定（排除当前用户）
                QueryWrapper<User> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("email", newEmail);
                queryWrapper.ne("id", id);
                if (userService.count(queryWrapper) > 0) {
                    return AjaxResult.error("该新邮箱已被其他用户绑定");
                }
                
                // 发送验证码到原邮箱
                emailToSend = email;
                finalEmail = newEmail;
            }
            
            // 发送验证码
            String subject = "校园共享平台 - 邮箱绑定验证码";
            String content = String.format("您的邮箱绑定验证码为：%s，验证码有效期为5分钟，请及时使用。", verificationCode);
            boolean sendResult = emailService.sendSimpleEmail(emailToSend, subject, content);
            
            if (!sendResult) {
                return AjaxResult.error("发送验证码失败，请稍后重试");
            }
            
            // 将验证码存储到Redis中，设置5分钟过期时间，同时存储最终要绑定的邮箱
            String redisKey = "bind_email_code:user:" + id;
            // 存储验证码和最终要绑定的邮箱
            Map<String, String> codeData = new HashMap<>();
            codeData.put("code", verificationCode);
            codeData.put("finalEmail", finalEmail);
            redisService.setCache(redisKey, codeData, 300L);
            
            return AjaxResult.success("验证码发送成功，请查收邮箱");
        } catch (Exception e) {
            return AjaxResult.error("发送验证码失败：" + e.getMessage());
        }
    }
    
    /**
     * 邮箱绑定/换绑
     * @param id 用户ID
     * @param request 邮箱绑定请求，包含邮箱地址和验证码
     * @return 绑定结果
     */
    @PostMapping("/bind-email/{id}")
    public AjaxResult bindEmail(@PathVariable Long id, @RequestBody Map<String, String> request) {
        try {
            // 检查用户是否存在
            User user = userService.getById(id);
            if (user == null) {
                return AjaxResult.error("用户不存在");
            }
            
            // 获取请求参数
            String verificationCode = request.get("verificationCode");
            
            // 参数验证
            if (verificationCode == null || verificationCode.trim().isEmpty()) {
                return AjaxResult.error("验证码不能为空");
            }
            
            // 从Redis中获取验证码和最终要绑定的邮箱
            String redisKey = "bind_email_code:user:" + id;
            Map<String, String> codeData = (Map<String, String>) redisService.getCache(redisKey);
            
            // 验证验证码
            if (codeData == null || !verificationCode.equals(codeData.get("code"))) {
                return AjaxResult.error("验证码无效或已过期");
            }
            
            // 获取最终要绑定的邮箱
            String finalEmail = codeData.get("finalEmail");
            
            // 验证最终邮箱格式
            if (!finalEmail.matches("^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_-]+)+$")) {
                return AjaxResult.error("邮箱格式不正确");
            }
            
            // 检查邮箱是否已被其他用户绑定（排除当前用户）
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("email", finalEmail);
            queryWrapper.ne("id", id);
            if (userService.count(queryWrapper) > 0) {
                return AjaxResult.error("该邮箱已被其他用户绑定");
            }
            
            // 更新用户邮箱信息
            user.setEmail(finalEmail);
            user.setUpdateTime(new Date());
            boolean result = userService.updateById(user);
            
            if (result) {
                // 删除已使用的验证码
                redisService.deleteCache(redisKey);
                return AjaxResult.success("邮箱绑定成功");
            } else {
                return AjaxResult.error("邮箱绑定失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("邮箱绑定失败：" + e.getMessage());
        }
    }
}