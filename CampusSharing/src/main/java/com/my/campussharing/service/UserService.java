package com.my.campussharing.service;

import com.my.campussharing.domain.User;
import com.baomidou.mybatisplus.extension.service.IService;
import com.my.campussharing.dto.LoginRequestDTO;
import com.my.campussharing.dto.LoginResponseDTO;
import com.my.campussharing.dto.UserAddUpdateDTO;
import com.my.campussharing.dto.UserQueryDTO;
import com.my.campussharing.dto.UserRegisterRequestDTO;
import com.my.campussharing.dto.UserResponseDTO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;

/**
* @author 20225080902007
* @description 针对表【user(用户表)】的数据库操作Service
* @createDate 2025-11-11 20:23:36
* @updateDate 2025-11-12 添加用户管理相关方法
*/
public interface UserService extends IService<User> {
    
    /**
     * 用户登录方法
     * @param loginRequest 登录请求参数
     * @return 登录响应结果，包含token和用户信息
     * @throws Exception 登录失败时抛出异常
     */
    LoginResponseDTO login(LoginRequestDTO loginRequest) throws Exception;
    
    /**
     * 用户注册方法
     * @param registerRequest 注册请求参数
     * @return 是否注册成功
     * @throws Exception 注册失败时抛出异常
     */
    boolean register(UserRegisterRequestDTO registerRequest) throws Exception;
    
    /**
     * 分页查询用户列表
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    IPage<UserResponseDTO> getUserPage(UserQueryDTO queryDTO);
    
    /**
     * 根据ID查询用户详情
     * @param id 用户ID
     * @return 用户详情
     */
    UserResponseDTO getUserById(Long id);
    
    /**
     * 添加用户
     * @param userDTO 用户信息
     * @return 是否成功
     */
    boolean addUser(UserAddUpdateDTO userDTO);
    
    /**
     * 更新用户信息
     * @param userDTO 用户信息
     * @return 是否成功
     */
    boolean updateUser(UserAddUpdateDTO userDTO);
    
    /**
     * 删除用户
     * @param id 用户ID
     * @return 是否成功
     */
    boolean deleteUser(Long id);
    
    /**
     * 批量删除用户
     * @param ids 用户ID列表
     * @return 是否成功
     */
    boolean batchDeleteUsers(List<Long> ids);
    
    /**
     * 更新用户状态
     * @param id 用户ID
     * @param status 状态
     * @return 是否成功
     */
    boolean updateUserStatus(Long id, Integer status);
    
    /**
     * 更新用户头像
     * @param id 用户ID
     * @param avatarUrl 头像URL
     * @return 是否成功
     */
    boolean updateUserAvatar(Long id, String avatarUrl);
    
    /**
     * 获取所有已引用的头像URL
     * @return 头像URL列表
     */
    java.util.Set<String> getAllAvatarUrls();
}
