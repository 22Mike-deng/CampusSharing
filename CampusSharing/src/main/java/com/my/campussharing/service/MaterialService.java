package com.my.campussharing.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.my.campussharing.domain.Material;

import java.util.List;

/**
 * @author 20225080902007
 * @description 针对表【material(资料表)】的数据库操作Service
 * @createDate 2025-11-06 16:39:33
 * @Entity com.my.campussharing.domain.Material
 */
public interface MaterialService extends IService<Material> {

    /**
     * 分页查询资料列表
     * @param page 分页参数
     * @param title 标题
     * @param categoryId 分类ID
     * @param uploaderId 上传者ID
     * @param reviewStatus 审核状态
     * @param status 状态
     * @param isPublic 是否公开
     * @return 分页结果
     */
    IPage<Material> getMaterialPage(Page<Material> page, String title, Integer categoryId, Integer uploaderId, Integer reviewStatus, Integer status, Integer isPublic);

    /**
     * 根据ID获取资料详情
     * @param id 资料ID
     * @return 资料详情
     */
     Material getMaterialById(Integer id);

    /**
     * 添加资料
     * @param material 资料信息
     * @return 是否成功
     */
    boolean addMaterial(Material material);

    /**
     * 更新资料
     * @param material 资料信息
     * @return 是否成功
     */
    boolean updateMaterial(Material material);

    /**
     * 删除资料
     * @param id 资料ID
     * @return 是否成功
     */
    boolean deleteMaterial(Integer id);

    /**
     * 批量删除资料
     * @param ids 资料ID列表
     * @return 是否成功
     */
    boolean batchDeleteMaterials(List<Integer> ids);

    /**
     * 更新资料状态
     * @param id 资料ID
     * @param status 状态
     * @return 是否成功
     */
    boolean updateMaterialStatus(Integer id, Integer status);

    /**
     * 批量更新资料状态
     * @param ids 资料ID列表
     * @param status 状态
     * @return 是否成功
     */
    boolean batchUpdateMaterialStatus(List<Integer> ids, Integer status);

    /**
     * 更新资料审核状态
     * @param id 资料ID
     * @param reviewStatus 审核状态
     * @param reviewerId 审核人ID
     * @return 是否成功
     */
    boolean updateMaterialReviewStatus(Integer id, Integer reviewStatus, Integer reviewerId);

    /**
     * 批量更新资料审核状态
     * @param ids 资料ID列表
     * @param reviewStatus 审核状态
     * @param reviewerId 审核人ID
     * @return 是否成功
     */
    boolean batchUpdateMaterialReviewStatus(List<Integer> ids, Integer reviewStatus, Integer reviewerId);

    /**
     * 更新资料公开状态
     * @param id 资料ID
     * @param publicStatus 公开状态
     * @return 是否成功
     */
    boolean updateMaterialPublicStatus(Integer id, Boolean publicStatus);

    /**
     * 增加资料下载次数
     *
     * @param id 资料ID
     * @return 是否成功
     */
    int increaseDownloadCount(Integer id);

    /**
     * 增加资料浏览次数
     *
     * @param id 资料ID
     * @return 是否成功
     */
    int increaseViewCount(Integer id);

    boolean incrementDownloadCount(Integer id);

    boolean incrementViewCount(Integer id);

    /**
     * 获取热门资料列表
     * @param limit 限制数量
     * @return 资料列表
     */
    List<Material> getHotMaterials(Integer limit);

    /**
     * 获取最新资料列表
     * @param limit 限制数量
     * @return 资料列表
     */
    List<Material> getLatestMaterials(Integer limit);

    /**
     * 根据分类ID获取资料列表
     * @param categoryId 分类ID
     * @return 资料列表
     */
    List<Material> getMaterialsByCategoryId(Integer categoryId);

     /**
     * 获取用户上传的资料列表
     * @param userId 用户ID
     * @return 资料列表
     */
    List<Material> getUserUploadedMaterials(Integer userId);

    /**
     * 根据标题、内容、标签搜索资料
     * @param keyword 关键词
     * @return 资料列表
     */
    List<Material> searchMaterials(String keyword);
    
    /**
     * 获取所有已引用的文件URL
     * @return 文件URL列表
     */
    java.util.Set<String> getAllFileUrls();
    
    /**
     * 获取所有已引用的封面URL
     * @return 封面URL列表
     */
    java.util.Set<String> getAllCoverUrls();

}
