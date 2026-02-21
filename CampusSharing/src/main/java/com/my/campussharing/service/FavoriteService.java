package com.my.campussharing.service;

import com.my.campussharing.domain.Favorite;
import com.baomidou.mybatisplus.extension.service.IService;
import com.my.campussharing.domain.Material;

import java.util.List;

/**
* @author 20225080902007
* @description 针对表【favorite(收藏表)】的数据库操作Service
* @createDate 2025-11-11 20:23:34
*/
public interface FavoriteService extends IService<Favorite> {

    /**
     * 更新收藏状态
     * @param userId 用户ID
     * @param materialId 资料ID
     * @param status 收藏状态：0-收藏，1-取消收藏
     * @return 是否操作成功
     */
    boolean updateFavoriteStatus(Integer userId, Integer materialId, Integer status);

    /**
     * 根据资料ID查询收藏状态
     * @param userId 用户ID
     * @param materialId 资料ID
     * @return 收藏状态：0-收藏，1-取消收藏，null-未收藏
     */
//    Integer getFavoriteStatusByMaterialId(Integer userId, Integer materialId);

    /**
     * 根据用户ID查询收藏的资料列表
     * @param userId 用户ID
     * @return 收藏的资料列表
     */
    List<Material> getFavoriteMaterialsByUserId(Integer userId);

}
