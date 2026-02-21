package com.my.campussharing.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.my.campussharing.domain.Favorite;
import com.my.campussharing.domain.Material;
import com.my.campussharing.mapper.FavoriteMapper;
import com.my.campussharing.mapper.MaterialMapper;
import com.my.campussharing.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
* @author 20225080902007
* @description 针对表【favorite(收藏表)】的数据库操作Service实现
* @createDate 2025-11-11 20:23:34
*/
@Service
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite>
    implements FavoriteService{

    @Autowired
    private MaterialMapper materialMapper;

    @Autowired
    private FavoriteMapper favoriteMapper;


    @Override
    public boolean updateFavoriteStatus(Integer userId, Integer materialId, Integer status) {
        // 先查询是否存在收藏记录
        QueryWrapper<Favorite> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                    .eq("material_id", materialId);
        Favorite favorite = this.getOne(queryWrapper);

        if (favorite != null) {
            // 存在记录，更新状态
            favorite.setFavoriteStatus(status);
            favorite.setUpdateTime(new Date());
            return this.updateById(favorite);
        } else {
            // 不存在记录，新增收藏
            if (status == 0) {
                // 只有收藏状态才新增记录
                favorite = new Favorite();
                favorite.setUserId(userId);
                favorite.setMaterialId(materialId);
                favorite.setFavoriteStatus(0);
                favorite.setCreateTime(new Date());
                favorite.setUpdateTime(new Date());
                return this.save(favorite);
            }
            return true; // 取消收藏状态但无记录，视为操作成功
        }
    }

//    @Override
//    public Integer getFavoriteStatusByMaterialId(Integer userId, Integer materialId) {
//        QueryWrapper<Favorite> queryWrapper = new QueryWrapper<>();
//        queryWrapper.eq("user_id", userId)
//                    .eq("material_id", materialId);
//        Favorite favorite = this.getOne(queryWrapper);
//        System.out.println(favorite.getFavorite_status());
//        return favorite.getFavorite_status();
//    }

    @Override
    public List<Material> getFavoriteMaterialsByUserId(Integer userId) {
        // 1. 根据用户ID获取收藏的资料ID列表
        List<Integer> materialIds = favoriteMapper.getMaterialIdsByUserId(userId);
        
        if (materialIds.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 2. 根据资料ID列表获取完整资料信息
        return materialMapper.getMaterialsByIds(materialIds);
    }
}




