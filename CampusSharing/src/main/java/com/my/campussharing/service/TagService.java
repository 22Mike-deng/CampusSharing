package com.my.campussharing.service;

import com.my.campussharing.domain.Tag;
import com.my.campussharing.dto.TagDTO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;

/**
* @author 20225080902007
* @description 针对表【tag(标签表)】的数据库操作Service
* @createDate 2025-11-11 20:23:36
* @updateDate 2025-11-14 实现标签管理相关方法
*/
public interface TagService extends IService<Tag> {
    
    /**
     * 分页查询标签列表
     * @param pageNum 当前页码
     * @param pageSize 每页记录数
     * @param name 标签名称（模糊查询）
     * @param status 状态
     * @return 分页结果
     */
    IPage<Tag> getTagPage(Integer pageNum, Integer pageSize, String name, Integer status);
    
    /**
     * 分页查询标签DTO列表（包含创建者信息）
     * @param pageNum 当前页码
     * @param pageSize 每页记录数
     * @param name 标签名称（模糊查询）
     * @param status 状态
     * @return 分页结果
     */
    IPage<TagDTO> getTagDTOPage(Integer pageNum, Integer pageSize, String name, Integer status);
    
    /**
     * 获取所有启用的标签列表
     * @param status 状态（可选，0-启用，1-禁用）
     * @return 标签列表
     */
    List<Tag> getTagList(Integer status);
    
    /**
     * 获取所有启用的标签DTO列表（包含创建者信息）
     * @param status 状态（可选，0-启用，1-禁用）
     * @return 标签DTO列表
     */
    List<TagDTO> getTagDTOList(Integer status);
    
    /**
     * 根据ID查询标签详情
     * @param id 标签ID
     * @return 标签详情
     */
    Tag getTagById(Integer id);
    
    /**
     * 根据ID查询标签DTO详情（包含创建者信息）
     * @param id 标签ID
     * @return 标签DTO详情
     */
    TagDTO getTagDTOById(Integer id);
    
    /**
     * 添加标签
     * @param tag 标签信息
     * @return 是否成功
     */
    boolean addTag(Tag tag);
    
    /**
     * 更新标签信息
     * @param tag 标签信息
     * @return 是否成功
     */
    boolean updateTag(Tag tag);
    
    /**
     * 删除标签
     * @param id 标签ID
     * @return 是否成功
     */
    boolean deleteTag(Integer id);
    
    /**
     * 批量删除标签
     * @param ids 标签ID列表
     * @return 是否成功
     */
    boolean batchDeleteTags(List<Integer> ids);
    
    /**
     * 更新标签状态
     * @param id 标签ID
     * @param status 状态
     * @return 是否成功
     */
    boolean updateTagStatus(Integer id, Integer status);
    
    /**
     * 检查标签名称是否已存在
     * @param name 标签名称
     * @param excludeId 排除的标签ID（用于更新时检查）
     * @return 是否存在
     */
    boolean checkTagNameExists(String name, Integer excludeId);
    
    /**
     * 获取热门标签列表（根据使用次数排序）
     * @param limit 限制数量
     * @return 热门标签列表
     */
    List<Tag> getHotTags(Integer limit);
    
    /**
     * 根据分类ID获取标签列表
     * @param categoryId 分类ID
     * @return 标签列表
     */
    List<Tag> getTagsByCategoryId(Integer categoryId);
    
    /**
     * 根据用户ID获取标签列表
     * @param userId 用户ID
     * @return 标签列表
     */
    List<Tag> getTagsByUserId(Integer userId);
}
