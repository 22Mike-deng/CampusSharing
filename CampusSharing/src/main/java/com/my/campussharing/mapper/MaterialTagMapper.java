package com.my.campussharing.mapper;

import com.my.campussharing.domain.MaterialTag;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.my.campussharing.domain.Tag;

import java.util.List;

/**
* @author 20225080902007
* @description 针对表【material_tag(资料标签关联表)】的数据库操作Mapper
* @createDate 2025-05-12 16:28:159
* @Entity com.my.campussharing.domain.MaterialTag
*/
public interface MaterialTagMapper extends BaseMapper<MaterialTag> {

    /**
     * 根据资料ID获取所关联标签
     * @param materialId 资料ID
     * @return 标签列表
     * */
    List<Tag> getTagByMaterialId(Integer materialId);
}




