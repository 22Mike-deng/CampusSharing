package com.my.campussharing.service;

import com.my.campussharing.domain.Download;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
* @author 20225080902007
* @description 针对表【download(下载记录表)】的数据库操作Service
* @createDate 2025-11-11 20:23:34
*/
public interface DownloadService extends IService<Download> {

    /**
     * 用户下载资料
     * @param userId 用户ID
     * @param materialId 资料ID
     * @param ipAddress IP地址
     * @param deviceInfo 设备信息
     * @return 是否下载成功
     */
    boolean downloadMaterial(Integer userId, Integer materialId, String ipAddress, String deviceInfo);

    /**
     * 根据用户ID查询下载记录
     * @param userId 用户ID
     * @param page 页码
     * @param pageSize 每页大小
     * @return 下载记录分页列表
     */
    IPage<Download> getDownloadRecordsByUserId(Integer userId, Integer page, Integer pageSize);
}
