package com.my.campussharing.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.my.campussharing.domain.User;
import com.my.campussharing.service.UserService;
import com.my.campussharing.mapper.UserMapper;
import com.my.campussharing.dto.LoginRequestDTO;
import com.my.campussharing.dto.LoginResponseDTO;
import com.my.campussharing.dto.UserAddUpdateDTO;
import com.my.campussharing.dto.UserQueryDTO;
import com.my.campussharing.dto.UserRegisterRequestDTO;
import com.my.campussharing.dto.UserResponseDTO;
import com.my.campussharing.service.VerificationCodeService;
import com.my.campussharing.utils.Md5Util;
import com.my.campussharing.utils.JwtUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
* @author 20225080902007
* @description 针对表【user(用户表)】的数据库操作Service实现
* @createDate 2025-11-11 20:23:36
* @updateDate 2025-11-12 实现用户管理相关方法
*/
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User>
    implements UserService{
    
    @Autowired
    private VerificationCodeService verificationCodeService;

    /**
     * 用户登录方法实现
     * @param loginRequest 登录请求参数
     * @return 登录响应结果
     * @throws Exception 登录失败时抛出异常
     */
    @Override
    public LoginResponseDTO login(LoginRequestDTO loginRequest) throws Exception {
        // 1. 参数校验
        if (loginRequest == null || loginRequest.getUsername() == null || loginRequest.getPassword() == null) {
            throw new IllegalArgumentException("用户名或密码不能为空");
        }
        
        // 2. 根据用户名查询用户
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", loginRequest.getUsername());
        
        // 如果是管理员登录，还需要检查角色
        if (loginRequest.getLoginType() == 1) {
            queryWrapper.eq("role", 1); // 1表示管理员角色
        }
        
        User user = baseMapper.selectOne(queryWrapper);
        
        // 3. 验证用户是否存在
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 4. 验证用户状态
        if (user.getStatus() != 0) {
            if (user.getStatus() == 1) {
                throw new RuntimeException("账号已被禁言");
            } else if (user.getStatus() == 2) {
                throw new RuntimeException("您的账号已被封禁！");
            }
        }
        
        // 5. 使用MD5验证密码
        if (!Md5Util.verify(loginRequest.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 6. 更新最后登录时间
        user.setLastLoginTime(new Date());
        baseMapper.updateById(user);
        
        // 7. 生成JWT token
        String token;
        try {
            token = JwtUtil.createToken(Long.valueOf(user.getId()), user.getUsername(), user.getRole());
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException("生成token失败", e);
        }
        
        // 8. 构建并返回登录响应
        LoginResponseDTO loginResponse = new LoginResponseDTO();
        loginResponse.setToken(token);
        loginResponse.setUserId(Long.valueOf(user.getId()));
        loginResponse.setUsername(user.getUsername());
        loginResponse.setNickname(user.getNickname());
        loginResponse.setAvatar(user.getAvatar());
        loginResponse.setRole(user.getRole());
        loginResponse.setStatus(user.getStatus());
        loginResponse.setEmail(user.getEmail());
        loginResponse.setPhone(user.getPhone());
        
        return loginResponse;
    }
    
    /**
     * 用户注册方法实现
     * @param registerRequest 注册请求参数
     * @return 是否注册成功
     * @throws Exception 注册失败时抛出异常
     */
    @Override
    public boolean register(UserRegisterRequestDTO registerRequest) throws Exception {
        // 1. 参数校验
        if (registerRequest == null || registerRequest.getUsername() == null || registerRequest.getPassword() == null) {
            throw new IllegalArgumentException("用户名或密码不能为空");
        }
        if (registerRequest.getEmail() == null || registerRequest.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("邮箱不能为空");
        }
        if (registerRequest.getCode() == null || registerRequest.getCode().trim().isEmpty()) {
            throw new IllegalArgumentException("验证码不能为空");
        }
        
        // 2. 检查用户名是否已存在
        QueryWrapper<User> usernameQueryWrapper = new QueryWrapper<>();
        usernameQueryWrapper.eq("username", registerRequest.getUsername().trim());
        if (baseMapper.selectCount(usernameQueryWrapper) > 0) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 3. 检查邮箱是否已存在
        String email = registerRequest.getEmail().trim();
        QueryWrapper<User> emailQueryWrapper = new QueryWrapper<>();
        emailQueryWrapper.eq("email", email);
        if (baseMapper.selectCount(emailQueryWrapper) > 0) {
            throw new RuntimeException("邮箱已存在");
        }
        
        // 4. 验证验证码
        boolean isCodeValid = verificationCodeService.verifyEmailCode(email, registerRequest.getCode().trim());
        if (!isCodeValid) {
            throw new RuntimeException("验证码错误或已过期");
        }
        
        // 5. 删除验证码（防止重复使用）
        verificationCodeService.deleteCode(email);
        
        // 4. 检查手机号是否已存在（如果提供了手机号）
        if (registerRequest.getPhone() != null && !registerRequest.getPhone().trim().isEmpty()) {
            String phone = registerRequest.getPhone().trim();
            QueryWrapper<User> phoneQueryWrapper = new QueryWrapper<>();
            phoneQueryWrapper.eq("phone", phone);
            if (baseMapper.selectCount(phoneQueryWrapper) > 0) {
                throw new RuntimeException("手机号已存在");
            }
        }
        
        // 5. 创建用户实体
        User user = new User();
        UUID uuid = UUID.randomUUID();
        user.setId(uuid.hashCode());
        user.setUsername(registerRequest.getUsername().trim());
        // 使用MD5加密密码
        user.setPassword(Md5Util.encrypt(registerRequest.getPassword()));
        // 如果没有提供昵称，使用用户名作为昵称
        user.setNickname(registerRequest.getNickname() != null && !registerRequest.getNickname().trim().isEmpty() 
                ? registerRequest.getNickname().trim() : registerRequest.getUsername().trim());
        
        // 设置其他字段
        user.setEmail(registerRequest.getEmail() != null && !registerRequest.getEmail().trim().isEmpty() 
                ? registerRequest.getEmail().trim() : null);
        user.setPhone(registerRequest.getPhone() != null && !registerRequest.getPhone().trim().isEmpty() 
                ? registerRequest.getPhone().trim() : null);
        user.setGender(registerRequest.getGender() != null ? registerRequest.getGender() : 2); // 默认未知
        user.setRole(0); // 普通用户
        user.setStatus(0); // 正常状态
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());
        
        // 6. 保存用户
        return baseMapper.insert(user) > 0;
    }
    
    /**
     * 分页查询用户列表
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    @Override
    public IPage<UserResponseDTO> getUserPage(UserQueryDTO queryDTO) {
        // 创建分页对象
        Page<User> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        // 构建查询条件
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        
        // 根据用户名模糊查询
        if (queryDTO.getUsername() != null && !queryDTO.getUsername().trim().isEmpty()) {
            queryWrapper.like("username", queryDTO.getUsername().trim());
        }
        
        // 根据昵称模糊查询
        if (queryDTO.getNickname() != null && !queryDTO.getNickname().trim().isEmpty()) {
            queryWrapper.like("nickname", queryDTO.getNickname().trim());
        }
        
        // 根据邮箱模糊查询
        if (queryDTO.getEmail() != null && !queryDTO.getEmail().trim().isEmpty()) {
            queryWrapper.like("email", queryDTO.getEmail().trim());
        }
        
        // 根据手机号模糊查询
        if (queryDTO.getPhone() != null && !queryDTO.getPhone().trim().isEmpty()) {
            queryWrapper.like("phone", queryDTO.getPhone().trim());
        }
        
        // 根据角色查询
        if (queryDTO.getRole() != null) {
            queryWrapper.eq("role", queryDTO.getRole());
        }
        
        // 根据状态查询
        if (queryDTO.getStatus() != null) {
            queryWrapper.eq("status", queryDTO.getStatus());
        }
        
        // 按创建时间降序排序
        queryWrapper.orderByDesc("create_time");
        
        // 执行分页查询
        IPage<User> userPage = baseMapper.selectPage(page, queryWrapper);
        
        // 转换为响应DTO
        return userPage.convert(this::convertToResponseDTO);
    }
    
    /**
     * 根据ID查询用户详情
     * @param id 用户ID
     * @return 用户详情
     */
    @Override
    public UserResponseDTO getUserById(Long id) {
        User user = baseMapper.selectById(id);
        if (user == null) {
            return null;
        }
        return convertToResponseDTO(user);
    }
    
    /**
     * 添加用户
     * @param userDTO 用户信息
     * @return 是否成功
     */
    @Override
    public boolean addUser(UserAddUpdateDTO userDTO) {
        // 检查用户名是否已存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", userDTO.getUsername().trim());
        if (baseMapper.selectCount(queryWrapper) > 0) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 检查邮箱是否已存在（如果提供了邮箱）
        if (userDTO.getEmail() != null && !userDTO.getEmail().trim().isEmpty()) {
            String email = userDTO.getEmail().trim();
            QueryWrapper<User> emailQueryWrapper = new QueryWrapper<>();
            emailQueryWrapper.eq("email", email);
            if (baseMapper.selectCount(emailQueryWrapper) > 0) {
                throw new RuntimeException("邮箱已存在");
            }
        }
        
        // 创建用户实体
        User user = new User();
        UUID uuid = UUID.randomUUID();
        user.setId(uuid.hashCode());
        user.setUsername(userDTO.getUsername().trim());
        // 使用MD5加密密码
        user.setPassword(Md5Util.encrypt(userDTO.getPassword()));
        user.setNickname(userDTO.getNickname());
        user.setAvatar(userDTO.getAvatar());
        // 处理邮箱字段：如果为空或空字符串，则设置为null
        if (userDTO.getEmail() != null && !userDTO.getEmail().trim().isEmpty()) {
            user.setEmail(userDTO.getEmail().trim());
        } else {
            user.setEmail(null);
        }
        // 处理手机号字段：如果为空或空字符串，则设置为null
        if (userDTO.getPhone() != null && !userDTO.getPhone().trim().isEmpty()) {
            user.setPhone(userDTO.getPhone().trim());
        } else {
            user.setPhone(null);
        }
        user.setGender(userDTO.getGender());
        user.setRole(userDTO.getRole() != null ? userDTO.getRole() : 0); // 默认普通用户
        user.setBirthDate(userDTO.getBirthDate());
        user.setStatus(userDTO.getStatus() != null ? userDTO.getStatus() : 0); // 默认正常状态
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());
        
        return baseMapper.insert(user) > 0;
    }
    
    /**
     * 更新用户信息
     * @param userDTO 用户信息
     * @return 是否成功
     */
    @Override
    public boolean updateUser(UserAddUpdateDTO userDTO) {
        // 检查用户是否存在
        User existingUser = baseMapper.selectById(userDTO.getId());
        if (existingUser == null) {
            return false;
        }
        
        // 如果修改了用户名，检查新用户名是否已存在
        if (!existingUser.getUsername().equals(userDTO.getUsername().trim())) {
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("username", userDTO.getUsername().trim());
            queryWrapper.ne("id", userDTO.getId());
            if (baseMapper.selectCount(queryWrapper) > 0) {
                throw new RuntimeException("用户名已存在");
            }
        }
        
        // 如果修改了邮箱，检查新邮箱是否已存在（如果提供了邮箱）
        String newEmail = userDTO.getEmail() != null ? userDTO.getEmail().trim() : null;
        String oldEmail = existingUser.getEmail();
        if (newEmail != null && !newEmail.isEmpty()) {
            // 如果提供了新邮箱，检查是否与其他用户重复
            if (!newEmail.equals(oldEmail)) {
                QueryWrapper<User> emailQueryWrapper = new QueryWrapper<>();
                emailQueryWrapper.eq("email", newEmail);
                emailQueryWrapper.ne("id", userDTO.getId());
                if (baseMapper.selectCount(emailQueryWrapper) > 0) {
                    throw new RuntimeException("邮箱已存在");
                }
            }
        }
        
        // 更新用户信息
        User user = new User();
        user.setId(userDTO.getId());
        user.setUsername(userDTO.getUsername().trim());
        
        // 如果提供了密码，则更新密码
        if (userDTO.getPassword() != null && !userDTO.getPassword().trim().isEmpty()) {
            user.setPassword(Md5Util.encrypt(userDTO.getPassword()));
        }
        
        user.setNickname(userDTO.getNickname());
        user.setAvatar(userDTO.getAvatar());
        // 处理邮箱字段：如果为空或空字符串，则设置为null
        if (newEmail != null && !newEmail.isEmpty()) {
            user.setEmail(newEmail);
        } else {
            user.setEmail(null);
        }
        // 处理手机号字段：如果为空或空字符串，则设置为null
        if (userDTO.getPhone() != null && !userDTO.getPhone().trim().isEmpty()) {
            user.setPhone(userDTO.getPhone().trim());
        } else {
            user.setPhone(null);
        }
        user.setGender(userDTO.getGender());
        user.setRole(userDTO.getRole());
        user.setBirthDate(userDTO.getBirthDate());
        user.setStatus(userDTO.getStatus());
        user.setUpdateTime(new Date());
        
        return baseMapper.updateById(user) > 0;
    }
    
    /**
     * 删除用户
     * @param id 用户ID
     * @return 是否成功
     */
    @Override
    public boolean deleteUser(Long id) {
        return baseMapper.deleteById(id) > 0;
    }
    
    /**
     * 批量删除用户
     * @param ids 用户ID列表
     * @return 是否成功
     */
    @Override
    public boolean batchDeleteUsers(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
    
    /**
     * 更新用户状态
     * @param id 用户ID
     * @param status 状态
     * @return 是否成功
     */
    @Override
    public boolean updateUserStatus(Long id, Integer status) {
        UpdateWrapper<User> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id);
        updateWrapper.set("status", status);
        updateWrapper.set("update_time", new Date());
        
        return baseMapper.update(null, updateWrapper) > 0;
    }
    
    /**
     * 更新用户头像
     * @param id 用户ID
     * @param avatarUrl 头像URL
     * @return 是否成功
     */
    @Override
    public boolean updateUserAvatar(Long id, String avatarUrl) {
        UpdateWrapper<User> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id);
        updateWrapper.set("avatar", avatarUrl);
        updateWrapper.set("update_time", new Date());
        
        return baseMapper.update(null, updateWrapper) > 0;
    }
    
    /**
     * 获取所有已引用的头像URL
     * @return 头像URL列表
     */
    @Override
    public java.util.Set<String> getAllAvatarUrls() {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("avatar");
        
        return this.list(queryWrapper)
                .stream()
                .map(User::getAvatar)
                .filter(java.util.Objects::nonNull)
                .filter(url -> !url.isEmpty())
                .collect(java.util.stream.Collectors.toSet());
    }
    
    /**
     * 将User实体转换为UserResponseDTO
     * @param user 用户实体
     * @return 响应DTO
     */
    private UserResponseDTO convertToResponseDTO(User user) {
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(Long.valueOf(user.getId()));
        dto.setUsername(user.getUsername());
        dto.setNickname(user.getNickname());
        dto.setAvatar(user.getAvatar());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setGender(user.getGender());
        dto.setRole(user.getRole());
        
        // 设置角色名称
        if (user.getRole() == 0) {
            dto.setRoleName("普通用户");
        } else if (user.getRole() == 1) {
            dto.setRoleName("管理员");
        }
        
        // 确保日期字段不为null，如果为null则设置为当前时间
        dto.setBirthDate(user.getBirthDate() != null ? user.getBirthDate() : new Date());
        dto.setCreateTime(user.getCreateTime() != null ? user.getCreateTime() : new Date());
        dto.setUpdateTime(user.getUpdateTime() != null ? user.getUpdateTime() : new Date());
        dto.setStatus(user.getStatus());
        
        // 设置状态名称
        if (user.getStatus() == 0) {
            dto.setStatusName("正常");
        } else if (user.getStatus() == 1) {
            dto.setStatusName("禁言");
        } else if (user.getStatus() == 2) {
            dto.setStatusName("封禁");
        }
        
        // 确保最后登录时间不为null，如果为null则设置为当前时间
        dto.setLastLoginTime(user.getLastLoginTime() != null ? user.getLastLoginTime() : new Date());
        
        return dto;
    }
}




