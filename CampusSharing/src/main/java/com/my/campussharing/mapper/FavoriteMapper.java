package com.my.campussharing.mapper;

import com.my.campussharing.domain.Favorite;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author 20225080902007
* @description 针对表【favorite(收藏表)】的数据库操作Mapper
* @createDate 2025-11-11 20:23:34
* @Entity com.my.campussharing.domain.Favorite
*/
public interface FavoriteMapper extends BaseMapper<Favorite> {

    /**
     * 根据用户ID获取收藏的资料ID列表
     * @param userId 用户ID
     * @return 资料ID列表
     */
    List<Integer> getMaterialIdsByUserId(@Param("userId") Integer userId);

}




