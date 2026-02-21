package com.my.campussharing.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.my.campussharing.domain.MaterialTag;
import com.my.campussharing.domain.Tag;
import com.my.campussharing.service.MaterialTagService;
import com.my.campussharing.mapper.MaterialTagMapper;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
* @author 20225080902007
* @description 针对表【material_tag(资料标签关联表)】的数据库操作Service实现
* @createDate 2025-11-11 20:23:35
*/
@Service
public class MaterialTagServiceImpl extends ServiceImpl<MaterialTagMapper, MaterialTag>
    implements MaterialTagService{

    /**
     * 根据资料ID获取所关联标签
     * @param materialId 资料ID
     * @return 标签列表
     * */
    @Override
    public List<Tag> getTagByMaterialId(Integer materialId) {
        return this.baseMapper.getTagByMaterialId(materialId);
    }


    /**
     * 获取标签ID和资料ID新增关联记录
     * insertMaterialTag
     * @param materialTag 资料
     * @return 新增影响行数
     */
    @Override
    public boolean insertMaterialTag(MaterialTag materialTag) {
        // 1.创建时间
        materialTag.setCreate_time(new Date());
        // 2.调用mapper层新增关联记录
        return this.baseMapper.insert(materialTag) > 0;
    }

    /**
     * 根据资料ID删除所有关联关系
     * deleteByMaterialId
     * @param materialId 资料ID
     * @return 删除影响行数
     */
    @Override
    public boolean deleteByMaterialId(Integer materialId) {
        return this.baseMapper.delete(new LambdaQueryWrapper<MaterialTag>().eq(MaterialTag::getMaterial_id, materialId)) > 0;
    }

    /**
     * 根据资料ID和标签ID删除关联关系
     * deleteByMaterialIdAndTagId
     * @param materialId 资料ID
     * @param tagId 标签ID
     * @return 删除影响行数
     */
    @Override
    public boolean deleteByMaterialIdAndTagId(Integer materialId, Integer tagId) {
        return this.baseMapper.delete(new LambdaQueryWrapper<MaterialTag>().eq(MaterialTag::getMaterial_id, materialId).eq(MaterialTag::getTag_id, tagId)) > 0;
    }

}




