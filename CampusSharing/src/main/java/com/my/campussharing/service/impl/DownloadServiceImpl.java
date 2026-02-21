package com.my.campussharing.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.my.campussharing.domain.Download;
import com.my.campussharing.service.DownloadService;
import com.my.campussharing.service.MaterialService;
import com.my.campussharing.mapper.DownloadMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Calendar;

/**
* @author 20225080902007
* @description 针对表【download(下载记录表)】的数据库操作Service实现
* @createDate 2025-11-11 20:23:34
*/
@Service
public class DownloadServiceImpl extends ServiceImpl<DownloadMapper, Download>
    implements DownloadService{

    @Autowired
    private MaterialService materialService;

    /**
     * 用户下载资料
     * @param userId 用户ID
     * @param materialId 资料ID
     * @param ipAddress IP地址
     * @param deviceInfo 设备信息
     * @return 是否下载成功
     */
    @Override
    public boolean downloadMaterial(Integer userId, Integer materialId, String ipAddress, String deviceInfo) {
        // 1. 检查用户每小时下载同一资料的次数是否超过3次
        if (checkDownloadLimit(userId, materialId)) {
            return false;
        }

        // 2. 记录用户下载行为
        Download download = new Download();
        download.setUserId(userId);
        download.setMaterialId(materialId);
        download.setDownloadTime(new Date());
        download.setIpAddress(ipAddress);
        download.setDeviceInfo(deviceInfo);
        boolean saveResult = save(download);

        if (saveResult) {
            // 3. 更新资料的下载次数
            materialService.incrementDownloadCount(materialId);
            return true;
        }

        return false;
    }

    /**
     * 根据用户ID查询下载记录
     * @param userId 用户ID
     * @param page 页码
     * @param pageSize 每页大小
     * @return 下载记录分页列表
     */
    @Override
    public IPage<Download> getDownloadRecordsByUserId(Integer userId, Integer page, Integer pageSize) {
        Page<Download> downloadPage = new Page<>(page, pageSize);
        QueryWrapper<Download> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                   .orderByDesc("download_time");
        return page(downloadPage, queryWrapper);
    }

    /**
     * 检查用户每小时下载同一资料的次数是否超过3次
     * @param userId 用户ID
     * @param materialId 资料ID
     * @return 是否超过限制
     */
    private boolean checkDownloadLimit(Integer userId, Integer materialId) {
        Date now = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(now);
        calendar.add(Calendar.HOUR_OF_DAY, -1);
        Date oneHourAgo = calendar.getTime();

        QueryWrapper<Download> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                   .eq("material_id", materialId)
                   .ge("download_time", oneHourAgo);

        long count = count(queryWrapper);
        return count >= 3;
    }
}