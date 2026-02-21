package com.my.campussharing.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.my.campussharing.domain.Material;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author 20225080902007
 * @description 针对表【material(资料表)】的数据库操作Mapper
 * @createDate 2025-11-06 16:39:33
 * @Entity com.my.campussharing.domain.Material
 */
@Mapper
public interface MaterialMapper extends BaseMapper<Material> {

    /**
     * 根据分类ID获取资料列表
     * @param categoryId 分类ID
     * @return 资料列表
     */
    List<Material> getMaterialsByCategoryId(@Param("categoryId") Integer categoryId);

    /**
     * 根据用户ID获取资料列表
     * @param userId 用户ID
     * @return 资料列表
     */
//    List<Material> getMaterialsByUserId(@Param("userId") Integer userId);

    /**
     * 增加资料下载次数
     * @param id 资料ID
     * @return 影响行数
     */
    int increaseDownloadCount(@Param("id") Integer id);

    /**
     * 增加资料浏览次数
     * @param id 资料ID
     * @return 影响行数
     */
    int increaseViewCount(@Param("id") Integer id);

    /**
     * 批量更新资料状态
     * @param ids 资料ID列表
     * @param status 状态
     * @return 影响行数
     */
    int batchUpdateStatus(@Param("ids") List<Integer> ids, @Param("status") Integer status);

    /**
     * 批量更新资料审核状态
     * @param ids 资料ID列表
     * @param reviewStatus 审核状态
     * @param reviewerId 审核人ID
     * @return 影响行数
     */
    int batchUpdateReviewStatus(@Param("ids") List<Integer> ids, @Param("reviewStatus") Integer reviewStatus, @Param("reviewerId") Integer reviewerId);

    /**
     * 获取热门资料列表（按下载次数排序）
     * @param limit 限制数量
     * @return 资料列表
     */
    List<Material> getHotMaterials(@Param("limit") Integer limit);

    /**
     * 获取最新资料列表（按上传时间排序）
     * @param limit 限制数量
     * @return 资料列表
     */
    List<Material> getLatestMaterials(@Param("limit") Integer limit);


     /**
     * 获取用户上传的资料列表
     * @param userId 用户ID
     * @return 资料列表
     */
    List<Material> getUserUploadedMaterials(@Param("userId") Integer userId);

    /**
     * 根据资料ID获取资料详情
     * @param id 资料ID
     * @return 资料详情
     */
    Material getMaterialById(@Param("id") Integer id);


    /**
     * 根据标题、内容、标签搜索资料
     * @param keyword 关键词
     * @return 资料列表
     */
    List<Material> searchMaterials(@Param("keyword") String keyword);

    /**
     * 根据资料ID列表获取资料列表
     * @param ids 资料ID列表
     * @return 资料列表
     */
    List<Material> getMaterialsByIds(@Param("ids") List<Integer> ids);
}




