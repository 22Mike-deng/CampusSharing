package com.my.campussharing.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.my.campussharing.domain.Material;
import com.my.campussharing.domain.Tag;
import com.my.campussharing.dto.TagDTO;
import com.my.campussharing.domain.User;
import com.my.campussharing.mapper.MaterialMapper;
import com.my.campussharing.mapper.MaterialTagMapper;
import com.my.campussharing.service.TagService;
import com.my.campussharing.service.UserService;
import com.my.campussharing.mapper.TagMapper;
import com.my.campussharing.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
* @author 20225080902007
* @description 针对表【tag(标签表)】的数据库操作Service实现
* @createDate 2025-11-11 20:23:36
* @updateDate 2025-11-14 实现标签管理相关方法
*/
@Service
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag>
    implements TagService{
    
    @Autowired
    private MaterialTagMapper materialTagMapper;

    @Autowired
    private MaterialMapper materialMapper;

    @Autowired
    private UserMapper userMapper;
    
    /**
     * 分页查询标签列表
     * @param pageNum 当前页码
     * @param pageSize 每页记录数
     * @param name 标签名称（模糊查询）
     * @param status 状态
     * @return 分页结果
     */
    @Override
    public IPage<Tag> getTagPage(Integer pageNum, Integer pageSize, String name, Integer status) {
        // 创建分页对象
        Page<Tag> page = new Page<>(pageNum, pageSize);
        
        // 构建查询条件
        QueryWrapper<Tag> queryWrapper = new QueryWrapper<>();
        
        // 根据标签名称模糊查询
        if (name != null && !name.trim().isEmpty()) {
            queryWrapper.like("name", name.trim());
        }
        
        // 根据状态查询
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        
        // 按创建时间降序排序
        queryWrapper.orderByDesc("create_time");
        
        // 执行分页查询
        return baseMapper.selectPage(page, queryWrapper);
    }
    
    /**
     * 获取所有启用的标签列表
     * @param status 状态（可选，0-启用，1-禁用）
     * @return 标签列表
     */
    @Override
    public List<Tag> getTagList(Integer status) {
        // 构建查询条件
        QueryWrapper<Tag> queryWrapper = new QueryWrapper<>();
        
        // 根据状态查询
        if (status != null) {
            queryWrapper.eq("status", status);
        } else {
            queryWrapper.eq("status", 0); // 默认只查询启用状态
        }
        
        // 按创建时间降序排序
        queryWrapper.orderByDesc("create_time");
        
        // 执行查询
        return baseMapper.selectList(queryWrapper);
    }
    
    /**
     * 根据ID查询标签详情
     * @param id 标签ID
     * @return 标签详情
     */
    @Override
    public Tag getTagById(Integer id) {
        return baseMapper.selectById(id);
    }
    
    /**
     * 添加标签
     * @param tag 标签信息
     * @return 是否成功
     */
    @Override
    @Transactional
    public boolean addTag(Tag tag) {
        // 设置创建时间
        tag.setCreateTime(new Date());
        
        // 默认状态为启用
        if (tag.getStatus() == null) {
            tag.setStatus(0);
        }
        
        // 如果没有提供创建者ID，设置为1（管理员）
        if (tag.getCreateUserId() == null) {
            tag.setCreateUserId(1);
        }
        
        return baseMapper.insert(tag) > 0;
    }
    
    /**
     * 更新标签信息
     * @param tag 标签信息
     * @return 是否成功
     */
    @Override
    @Transactional
    public boolean updateTag(Tag tag) {
        return baseMapper.updateById(tag) > 0;
    }
    
    /**
     * 删除标签
     * @param id 标签ID
     * @return 是否成功
     */
    @Override
    @Transactional
    public boolean deleteTag(Integer id) {
        // 先删除标签与资料的关联关系
        QueryWrapper<com.my.campussharing.domain.MaterialTag> deleteWrapper = new QueryWrapper<>();
        deleteWrapper.eq("tag_id", id);
        materialTagMapper.delete(deleteWrapper);
        
        // 再删除标签
        return baseMapper.deleteById(id) > 0;
    }
    
    /**
     * 批量删除标签
     * @param ids 标签ID列表
     * @return 是否成功
     */
    @Override
    @Transactional
    public boolean batchDeleteTags(List<Integer> ids) {
        // 先删除标签与资料的关联关系
        QueryWrapper<com.my.campussharing.domain.MaterialTag> deleteWrapper = new QueryWrapper<>();
        deleteWrapper.in("tag_id", ids);
        materialTagMapper.delete(deleteWrapper);
        
        // 再批量删除标签
        return baseMapper.deleteBatchIds(ids) > 0;
    }
    
    /**
     * 更新标签状态
     * @param id 标签ID
     * @param status 状态
     * @return 是否成功
     */
    @Override
    @Transactional
    public boolean updateTagStatus(Integer id, Integer status) {
        UpdateWrapper<Tag> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id).set("status", status);
        
        return baseMapper.update(null, updateWrapper) > 0;
    }
    
    /**
     * 检查标签名称是否已存在
     * @param name 标签名称
     * @param excludeId 排除的标签ID（用于更新时检查）
     * @return 是否存在
     */
    @Override
    public boolean checkTagNameExists(String name, Integer excludeId) {
        QueryWrapper<Tag> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("name", name);
        
        // 如果是更新操作，排除当前标签
        if (excludeId != null) {
            queryWrapper.ne("id", excludeId);
        }
        
        Integer count = baseMapper.selectCount(queryWrapper);
        return count > 0;
    }
    
    /**
     * 分页查询标签DTO列表（包含创建者信息）
     * @param pageNum 当前页码
     * @param pageSize 每页记录数
     * @param name 标签名称（模糊查询）
     * @param status 状态
     * @return 分页结果
     */
    @Override
    public IPage<TagDTO> getTagDTOPage(Integer pageNum, Integer pageSize, String name, Integer status) {
        // 先查询Tag分页数据
        IPage<Tag> tagPage = this.getTagPage(pageNum, pageSize, name, status);
        
        // 转换为TagDTO
        return tagPage.convert(this::convertToTagDTO);
    }
    
    /**
     * 获取所有启用的标签DTO列表（包含创建者信息）
     * @param status 状态（可选，0-启用，1-禁用）
     * @return 标签DTO列表
     */
    @Override
    public List<TagDTO> getTagDTOList(Integer status) {
        // 先查询Tag列表
        List<Tag> tagList = this.getTagList(status);
        
        // 转换为TagDTO列表
        return tagList.stream().map(this::convertToTagDTO).collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * 根据ID查询标签DTO详情（包含创建者信息）
     * @param id 标签ID
     * @return 标签DTO详情
     */
    @Override
    public TagDTO getTagDTOById(Integer id) {
        // 先查询Tag详情
        Tag tag = this.getTagById(id);
        if (tag == null) {
            return null;
        }
        
        // 转换为TagDTO
        return convertToTagDTO(tag);
    }
    
    /**
     * 将Tag实体转换为TagDTO
     * @param tag 标签实体
     * @return 标签DTO
     */
    private TagDTO convertToTagDTO(Tag tag) {
        TagDTO dto = new TagDTO();
        dto.setId(tag.getId());
        dto.setName(tag.getName());
        dto.setCreate_time(tag.getCreateTime());
        dto.setCreate_user_id(tag.getCreateUserId());
        dto.setStatus(tag.getStatus());
        
        // 获取创建者昵称
        if (tag.getCreateUserId() != null) {
            User user = userMapper.selectById(tag.getCreateUserId());
            if (user != null) {
                dto.setCreator_nickname(user.getNickname());
            } else {
                dto.setCreator_nickname("用户不存在");
            }
        } else {
            dto.setCreator_nickname("系统创建");
        }
        
        return dto;
    }
    
    /**
     * 获取热门标签列表（根据使用次数排序）
     * @param limit 限制数量
     * @return 热门标签列表
     */
    @Override
    public List<Tag> getHotTags(Integer limit) {
        // 构建查询条件
        QueryWrapper<Tag> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 0); // 只查询启用状态
        
        // 按使用次数排序（通过MaterialTag关联表统计使用次数）
        queryWrapper.last("ORDER BY (SELECT COUNT(*) FROM material_tag WHERE tag_id = tag.id) DESC");
        
        // 限制数量
        Page<Tag> page = new Page<>(1, limit != null ? limit : 10);
        
        return baseMapper.selectPage(page, queryWrapper).getRecords();
    }
    
    /**
     * 根据分类ID获取标签列表
     * @param categoryId 分类ID
     * @return 标签列表
     */
    @Override
    public List<Tag> getTagsByCategoryId(Integer categoryId) {
        // 通过MaterialTag关联表查询该分类下使用的标签
        QueryWrapper<com.my.campussharing.domain.MaterialTag> materialTagQueryWrapper = new QueryWrapper<>();
        materialTagQueryWrapper.in("material_id", 
            // 查询该分类下的所有资料ID
            materialMapper.selectList(
                new QueryWrapper<Material>()
                    .eq("category_id", categoryId)
                    .eq("is_deleted", 0)
                    .eq("review_status", 1)
                    .select("id")
            ).stream().map(Material::getId).toArray()
        );
        
        // 获取标签ID列表
        List<Integer> tagIds = materialTagMapper.selectList(materialTagQueryWrapper)
            .stream()
            .map(com.my.campussharing.domain.MaterialTag::getTag_id)
            .distinct()
            .collect(java.util.stream.Collectors.toList());
        
        if (tagIds.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 查询标签详情
        QueryWrapper<Tag> tagQueryWrapper = new QueryWrapper<>();
        tagQueryWrapper.in("id", tagIds);
        tagQueryWrapper.eq("status", 0); // 只查询启用状态
        
        // 按使用次数排序（通过MaterialTag关联表统计使用次数）
        tagQueryWrapper.last("ORDER BY (SELECT COUNT(*) FROM material_tag WHERE tag_id = tag.id) DESC");
        
        return baseMapper.selectList(tagQueryWrapper);
    }
    
    /**
     * 根据用户ID获取标签列表
     * @param userId 用户ID
     * @return 标签列表
     */
    @Override
    public List<Tag> getTagsByUserId(Integer userId) {
        // 构建查询条件
        QueryWrapper<Tag> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("create_user_id", userId);
        queryWrapper.eq("status", 0); // 只查询启用状态
        queryWrapper.orderByDesc("create_time"); // 按创建时间降序排序
        
        // 执行查询
        return baseMapper.selectList(queryWrapper);
    }
}




