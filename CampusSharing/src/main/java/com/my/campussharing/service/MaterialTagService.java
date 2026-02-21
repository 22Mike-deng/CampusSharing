package com.my.campussharing.service;

import com.my.campussharing.domain.MaterialTag;
import com.baomidou.mybatisplus.extension.service.IService;
import com.my.campussharing.domain.Tag;

import java.util.List;

/**
* @author 20225080902007
* @description 针对表【material_tag(资料标签关联表)】的数据库操作Service
* @createDate 2025-11-11 20:23:35
*/
public interface MaterialTagService extends IService<MaterialTag> {

    /**
     * 根据资料ID获取所关联标签
     * @param materialId 资料ID
     * @return 标签列表
     * */
    List<Tag> getTagByMaterialId(Integer materialId);

    /**
     * 获取标签ID和资料ID新增关联记录
     * insertMaterialTag
     * @param materialTag 资料
     * @return 新增影响行数
     */
    boolean insertMaterialTag(MaterialTag materialTag);

    /**
     * 根据资料ID删除所有关联关系
     * deleteByMaterialId
     * @param materialId 资料ID
     * @return 删除影响行数
     */
    boolean deleteByMaterialId(Integer materialId);

    /**
     * 根据资料ID和标签ID删除关联关系
     * deleteByMaterialIdAndTagId
     * @param materialId 资料ID
     * @param tagId 标签ID
     * @return 删除影响行数
     */
    boolean deleteByMaterialIdAndTagId(Integer materialId, Integer tagId);
}
