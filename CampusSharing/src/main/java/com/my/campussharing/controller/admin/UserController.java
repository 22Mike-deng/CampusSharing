package com.my.campussharing.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.my.campussharing.common.AjaxResult;
import com.my.campussharing.config.FileUploadConfig;
import com.my.campussharing.dto.UserAddUpdateDTO;
import com.my.campussharing.dto.UserQueryDTO;
import com.my.campussharing.dto.UserResponseDTO;
import com.my.campussharing.service.RedisService;
import com.my.campussharing.service.UserService;
import com.my.campussharing.domain.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * @author 20225080902007
 * @description 管理员用户管理控制器
 * @createDate 2025-11-06 16:39:35
 */
@RestController
@RequestMapping("/admin/user")
public class UserController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private FileUploadConfig fileUploadConfig;
    
    @Autowired
    private RedisService redisService;

    /**
     * 分页查询用户列表
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    @GetMapping("/page")
    public AjaxResult getUserPage(UserQueryDTO queryDTO) {
        try {
            IPage<UserResponseDTO> page = userService.getUserPage(queryDTO);
            return AjaxResult.success(page);
        } catch (Exception e) {
            return AjaxResult.error("查询用户列表失败：" + e.getMessage());
        }
    }

    /**
     * 根据ID查询用户详情
     * @param id 用户ID
     * @return 用户详情
     */
    @GetMapping("/{id}")
    public AjaxResult getUserById(@PathVariable Long id) {
        try {
            UserResponseDTO user = userService.getUserById(id);
            return AjaxResult.success(user);
        } catch (Exception e) {
            return AjaxResult.error("查询用户详情失败：" + e.getMessage());
        }
    }

    /**
     * 添加用户
     * @param userDTO 用户信息
     * @return 是否成功
     */
    @PostMapping
    public AjaxResult addUser(@RequestBody UserAddUpdateDTO userDTO) {
        try {
            // 参数验证
            if (userDTO.getUsername() == null || userDTO.getUsername().trim().isEmpty()) {
                return AjaxResult.error("用户名不能为空");
            }
            if (userDTO.getPassword() == null || userDTO.getPassword().trim().isEmpty()) {
                return AjaxResult.error("密码不能为空");
            }
            if (userDTO.getPassword().length() < 6) {
                return AjaxResult.error("密码长度不能少于6位");
            }
            
            // 验证邮箱格式（如果提供了邮箱）
            if (userDTO.getEmail() != null && !userDTO.getEmail().trim().isEmpty()) {
                String email = userDTO.getEmail().trim();
                // 简单的邮箱格式验证
                if (!email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) {
                    return AjaxResult.error("邮箱格式不正确");
                }
            }
            
            boolean result = userService.addUser(userDTO);
            if (result) {
                return AjaxResult.success("添加用户成功");
            } else {
                return AjaxResult.error("添加用户失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("添加用户失败：" + e.getMessage());
        }
    }

    /**
     * 更新用户信息
     * @param userDTO 用户信息
     * @return 是否成功
     */
    @PutMapping
    public AjaxResult updateUser(@RequestBody UserAddUpdateDTO userDTO) {
        try {
            // 参数验证
            if (userDTO.getId() == null) {
                return AjaxResult.error("用户ID不能为空");
            }
            if (userDTO.getUsername() == null || userDTO.getUsername().trim().isEmpty()) {
                return AjaxResult.error("用户名不能为空");
            }
            // 如果提供了密码，则验证密码长度
            if (userDTO.getPassword() != null && !userDTO.getPassword().trim().isEmpty() && userDTO.getPassword().length() < 6) {
                return AjaxResult.error("密码长度不能少于6位");
            }
            
            // 验证邮箱格式（如果提供了邮箱）
            if (userDTO.getEmail() != null && !userDTO.getEmail().trim().isEmpty()) {
                String email = userDTO.getEmail().trim();
                // 简单的邮箱格式验证
                if (!email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) {
                    return AjaxResult.error("邮箱格式不正确");
                }
            }
            
            boolean result = userService.updateUser(userDTO);
            if (result) {
                return AjaxResult.success("更新用户信息成功");
            } else {
                return AjaxResult.error("更新用户信息失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("更新用户信息失败：" + e.getMessage());
        }
    }

    /**
     * 删除用户
     * @param id 用户ID
     * @return 是否成功
     */
    @DeleteMapping("/{id}")
    public AjaxResult deleteUser(@PathVariable Long id) {
        try {
            boolean result = userService.deleteUser(id);
            if (result) {
                return AjaxResult.success("删除用户成功");
            } else {
                return AjaxResult.error("删除用户失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("删除用户失败：" + e.getMessage());
        }
    }

    /**
     * 批量删除用户
     * @param ids 用户ID列表
     * @return 是否成功
     */
    @DeleteMapping("/batch")
    public AjaxResult batchDeleteUsers(@RequestBody List<Long> ids) {
        try {
            boolean result = userService.batchDeleteUsers(ids);
            if (result) {
                return AjaxResult.success("批量删除用户成功");
            } else {
                return AjaxResult.error("批量删除用户失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("批量删除用户失败：" + e.getMessage());
        }
    }

    /**
     * 更新用户状态
     * @param id 用户ID
     * @param status 状态
     * @return 是否成功
     */
    @PutMapping("/{id}/status/{status}")
    public AjaxResult updateUserStatus(@PathVariable Long id, @PathVariable Integer status) {
        try {
            // 参数验证
            if (status == null || (status != 0 && status != 1)) {
                return AjaxResult.error("状态值不正确，只能为0（启用）或1（禁用）");
            }
            
            boolean result = userService.updateUserStatus(id, status);
            if (result) {
                // 获取最新用户信息
                User updatedUser = userService.getById(id);
                if (updatedUser != null) {
                    // 更新Redis中的用户登录缓存
                    String loginCacheKey = "wechat:user:" + id;
                    redisService.setCache(loginCacheKey, updatedUser, 1800); // 30分钟过期时间
                    
                    // 更新或清除用户详情缓存
                    String detailCacheKey = "user:detail:" + id;
                    redisService.deleteCache(detailCacheKey);
                }
                return AjaxResult.success("更新用户状态成功");
            } else {
                return AjaxResult.error("更新用户状态失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("更新用户状态失败：" + e.getMessage());
        }
    }

    /**
     * 重置用户密码
     * @param id 用户ID
     * @param password 新密码
     * @return 是否成功
     */
    @PutMapping("/{id}/password")
    public AjaxResult resetUserPassword(@PathVariable Long id, @RequestParam String password) {
        try {
            // 参数验证
            if (password == null || password.trim().isEmpty()) {
                return AjaxResult.error("密码不能为空");
            }
            if (password.length() < 6) {
                return AjaxResult.error("密码长度不能少于6位");
            }
            
            UserAddUpdateDTO userDTO = new UserAddUpdateDTO();
            userDTO.setId(id);
            userDTO.setPassword(password);
            
            boolean result = userService.updateUser(userDTO);
            if (result) {
                return AjaxResult.success("重置用户密码成功");
            } else {
                return AjaxResult.error("重置用户密码失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("重置用户密码失败：" + e.getMessage());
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
     * @param avatar 头像URL
     * @return 是否成功
     */
    @PutMapping("/{id}/avatar")
    public AjaxResult updateUserAvatar(@PathVariable Long id, @RequestParam String avatar) {
        try {
            // 参数验证
            if (avatar == null || avatar.trim().isEmpty()) {
                return AjaxResult.error("头像URL不能为空");
            }
            
            boolean result = userService.updateUserAvatar(id, avatar);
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
     * 获取系统默认头像列表
     * @return 默认头像列表
     */
    @GetMapping("/default-avatars")
    public AjaxResult getDefaultAvatars() {
        try {
            // 获取默认头像目录
            String defaultAvatarPath = "classpath:/image/img/";
            
            // 获取所有默认头像文件
            String[] avatarFiles = {
                "08a5de1c-4ad6-4d94-8c98-414b838fea90_2025_0014.png",
                "277050bc-7cbc-4cd5-93a9-d68e049764d4_2025_0007.png",
                "396dead7-1d5a-4553-9040-7da1d3918c57_2025_0004.png",
                "3b065287-82d3-46e3-871c-5dcc7d3de155_2025_0009.png",
                "3d108992-e03e-4f76-8b6c-a353ae2ba4d4_2025_0013.png",
                "44a63a3f-5ed9-4fa9-9ffb-be28c2c7c43c_2025_0005.png",
                "476cdd61-05d9-41c4-8f4c-376874dc2e8b_2025_0018.png",
                "4a2e1a6c-2669-4870-a190-da8275a183e2_2025_0002.png",
                "59a2bfb5-5148-472b-b4c2-1a520b09eec8_2025_0003.png",
                "6478ec7d-0266-4f08-a9c0-0deb088a2f84_2025_0015.png",
                "730f6d68-43fd-499c-bc5b-84600953bbda_2025_0012.png",
                "7a468c96-b2e7-4639-b521-813e55295d21_2025_0006.png",
                "92674a02-375a-414c-af09-ca8601b8068b_2025_0001.png",
                "a0c97493-b319-443b-a85e-d714a5e0db0b_2025_0020.png",
                "a2ba90bf-237d-4390-9fa9-7aa46ca3f6ae_2025_0011.png",
                "c0d7700b-6dff-49c8-8898-52898fe8b8f3_2025_0008.png",
                "cc8c79d2-c893-4e33-857b-fa8dc2c74202_2025_0016.png",
                "ce2468e1-f259-4bbb-b8e7-85f5c89c8aba_2025_0019.png",
                "ec230e12-1102-4947-bdee-04749737b592_2025_0017.png",
                "f67d66c7-6c8e-466c-808b-e67cb028d3c4_2025_0010.png"
            };
            
            // 构建头像URL列表
            List<String> avatarUrls = new ArrayList<>();
            for (String fileName : avatarFiles) {
                avatarUrls.add("/default-avatar/" + fileName);
            }
            
            return AjaxResult.success("获取默认头像列表成功", avatarUrls);
        } catch (Exception e) {
            return AjaxResult.error("获取默认头像列表失败：" + e.getMessage());
        }
    }
}