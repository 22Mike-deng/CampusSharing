package com.my.campussharing.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.my.campussharing.domain.Category;
import com.my.campussharing.domain.Download;
import com.my.campussharing.domain.Feedback;
import com.my.campussharing.domain.Material;
import com.my.campussharing.domain.Report;
import com.my.campussharing.domain.Tag;
import com.my.campussharing.domain.User;
import com.my.campussharing.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计管理控制器
 *
 * @author 20225080902007
 * @since 2025-12-10
 */

@RestController
@RequestMapping("/admin/count")
public class CountController {

    @Autowired
    private UserService userService;

    @Autowired
    private MaterialService materialService;

    @Autowired
    private TagService tagService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ReportService reportService;

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private DownloadService downloadService;

    /**
     * 获取基础统计数据
     * @return 包含用户总数、资料总数、标签总数、分类总数的Map
     */
    @GetMapping("/total")
        public Map<String, Object> getTotalCount() {
        Map<String, Object> result = new HashMap<>();
        
        // 1. 统计用户总数（排除已删除用户）
        QueryWrapper<User> userWrapper = new QueryWrapper<>();
        userWrapper.eq("status", 0); // 假设0表示正常状态，非删除
        long userCount = userService.count(userWrapper);
        
        // 2. 统计资料总数（排除已删除资料）
        QueryWrapper<Material> materialWrapper = new QueryWrapper<>();
        materialWrapper.eq("status", 0); // 假设0表示正常状态，非删除
        long materialCount = materialService.count(materialWrapper);
        
        // 3. 统计标签总数（排除已删除标签）
        QueryWrapper<Tag> tagWrapper = new QueryWrapper<>();
        tagWrapper.eq("status", 0); // 假设0表示正常状态，非删除
        long tagCount = tagService.count(tagWrapper);
        
        // 4. 统计分类总数（排除已删除分类）
        QueryWrapper<Category> categoryWrapper = new QueryWrapper<>();
        categoryWrapper.eq("status", 0); // 假设0表示正常状态，非删除
        long categoryCount = categoryService.count(categoryWrapper);
        
        // 5. 统计下载次数（所有资料的下载次数总和）
        QueryWrapper<Download> downloadWrapper = new QueryWrapper<>();
        long downloadCount = downloadService.count(downloadWrapper);

        // 封装结果
        result.put("userCount", userCount);
        result.put("materialCount", materialCount);
        result.put("tagCount", tagCount);
        result.put("categoryCount", categoryCount);
        result.put("downloadCount", downloadCount);
        
        return result;
    }

    /**
     * 获取未处理反馈数量
     * @return 未处理反馈数量
     */
    @GetMapping("/feedback/unprocessed")
    public Map<String, Object> getUnprocessedFeedbackCount() {
        Map<String, Object> result = new HashMap<>();
        
        QueryWrapper<Feedback> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 0); // 假设0表示未处理状态
        long count = feedbackService.count(wrapper);
        
        result.put("count", count);
        return result;
    }

    /**
     * 获取未处理举报数量
     * @return 未处理举报数量
     */
    @GetMapping("/report/unprocessed")
    public Map<String, Object> getUnprocessedReportCount() {
        Map<String, Object> result = new HashMap<>();
        
        QueryWrapper<Report> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 0); // 假设0表示未处理状态
        long count = reportService.count(wrapper);
        
        result.put("count", count);
        return result;
    }

    /**
     * 获取用户总数趋势数据
     * @param type 统计类型：login-登录状态，disable-禁用状态，gender-性别
     * @param value 统计值：
     *              login: 0-未登录，1-已登录
     *              disable: 0-正常，1-禁言，2-封禁
     *              gender: 0-男，1-女，2-未知
     * @return 用户总数趋势数据
     */
    @GetMapping("/user/trend")
    public Map<String, Object> getUserTrend(String type, Integer value) {
        Map<String, Object> result = new HashMap<>();
        
        // 1. 如果指定了具体值，返回单组数据
        if (value != null) {
            QueryWrapper<User> wrapper = new QueryWrapper<>();
            
            // 根据类型和值添加筛选条件
            if ("login".equals(type)) {
                if (value == 0) {
                    wrapper.isNull("last_login_time"); // 未登录用户
                } else {
                    wrapper.isNotNull("last_login_time"); // 已登录用户
                }
            } else if ("disable".equals(type)) {
                wrapper.eq("status", value); // 0-正常，1-禁言，2-封禁
            } else if ("gender".equals(type)) {
                wrapper.eq("gender", value); // 0-男，1-女，2-未知
            }
            
            // 按创建时间分组统计，获取趋势数据
            wrapper.select("DATE_FORMAT(create_time, '%Y-%m-%d') as date, COUNT(*) as count");
            wrapper.groupBy("DATE_FORMAT(create_time, '%Y-%m-%d')");
            wrapper.orderByAsc("date");
            
            List<Map<String, Object>> trendData = userService.listMaps(wrapper);
            result.put("trendData", trendData);
            result.put("chartType", "single");
        } 
        // 2. 如果未指定具体值，返回该类型下所有子类型的数据
        else if (type != null && !type.isEmpty()) {
            List<Map<String, Object>> multiTrendData = new ArrayList<>();
            
            if ("login".equals(type)) {
                // 未登录用户数据
                QueryWrapper<User> wrapper1 = new QueryWrapper<>();
                wrapper1.isNull("last_login_time");
                wrapper1.select("DATE_FORMAT(create_time, '%Y-%m-%d') as date, COUNT(*) as count");
                wrapper1.groupBy("DATE_FORMAT(create_time, '%Y-%m-%d')");
                wrapper1.orderByAsc("date");
                List<Map<String, Object>> login0Data = userService.listMaps(wrapper1);
                
                // 已登录用户数据
                QueryWrapper<User> wrapper2 = new QueryWrapper<>();
                wrapper2.isNotNull("last_login_time");
                wrapper2.select("DATE_FORMAT(create_time, '%Y-%m-%d') as date, COUNT(*) as count");
                wrapper2.groupBy("DATE_FORMAT(create_time, '%Y-%m-%d')");
                wrapper2.orderByAsc("date");
                List<Map<String, Object>> login1Data = userService.listMaps(wrapper2);
                
                // 组装双趋势数据
                Map<String, Object> login0Item = new HashMap<>();
                login0Item.put("name", "未登录");
                login0Item.put("data", login0Data);
                multiTrendData.add(login0Item);
                
                Map<String, Object> login1Item = new HashMap<>();
                login1Item.put("name", "已登录");
                login1Item.put("data", login1Data);
                multiTrendData.add(login1Item);
            } else if ("disable".equals(type)) {
                // 正常用户数据
                QueryWrapper<User> wrapper0 = new QueryWrapper<>();
                wrapper0.eq("status", 0);
                wrapper0.select("DATE_FORMAT(create_time, '%Y-%m-%d') as date, COUNT(*) as count");
                wrapper0.groupBy("DATE_FORMAT(create_time, '%Y-%m-%d')");
                wrapper0.orderByAsc("date");
                List<Map<String, Object>> normalData = userService.listMaps(wrapper0);
                
                // 禁言用户数据
                QueryWrapper<User> wrapper1 = new QueryWrapper<>();
                wrapper1.eq("status", 1);
                wrapper1.select("DATE_FORMAT(create_time, '%Y-%m-%d') as date, COUNT(*) as count");
                wrapper1.groupBy("DATE_FORMAT(create_time, '%Y-%m-%d')");
                wrapper1.orderByAsc("date");
                List<Map<String, Object>> mutedData = userService.listMaps(wrapper1);
                
                // 封禁用户数据
                QueryWrapper<User> wrapper2 = new QueryWrapper<>();
                wrapper2.eq("status", 2);
                wrapper2.select("DATE_FORMAT(create_time, '%Y-%m-%d') as date, COUNT(*) as count");
                wrapper2.groupBy("DATE_FORMAT(create_time, '%Y-%m-%d')");
                wrapper2.orderByAsc("date");
                List<Map<String, Object>> bannedData = userService.listMaps(wrapper2);
                
                // 组装三趋势数据
                Map<String, Object> normalItem = new HashMap<>();
                normalItem.put("name", "正常");
                normalItem.put("data", normalData);
                multiTrendData.add(normalItem);
                
                Map<String, Object> mutedItem = new HashMap<>();
                mutedItem.put("name", "禁言");
                mutedItem.put("data", mutedData);
                multiTrendData.add(mutedItem);
                
                Map<String, Object> bannedItem = new HashMap<>();
                bannedItem.put("name", "封禁");
                bannedItem.put("data", bannedData);
                multiTrendData.add(bannedItem);
            } else if ("gender".equals(type)) {
                // 男性用户数据
                QueryWrapper<User> wrapper0 = new QueryWrapper<>();
                wrapper0.eq("gender", 0);
                wrapper0.select("DATE_FORMAT(create_time, '%Y-%m-%d') as date, COUNT(*) as count");
                wrapper0.groupBy("DATE_FORMAT(create_time, '%Y-%m-%d')");
                wrapper0.orderByAsc("date");
                List<Map<String, Object>> maleData = userService.listMaps(wrapper0);
                
                // 女性用户数据
                QueryWrapper<User> wrapper1 = new QueryWrapper<>();
                wrapper1.eq("gender", 1);
                wrapper1.select("DATE_FORMAT(create_time, '%Y-%m-%d') as date, COUNT(*) as count");
                wrapper1.groupBy("DATE_FORMAT(create_time, '%Y-%m-%d')");
                wrapper1.orderByAsc("date");
                List<Map<String, Object>> femaleData = userService.listMaps(wrapper1);
                
                // 未知性别用户数据
                QueryWrapper<User> wrapper2 = new QueryWrapper<>();
                wrapper2.eq("gender", 2);
                wrapper2.select("DATE_FORMAT(create_time, '%Y-%m-%d') as date, COUNT(*) as count");
                wrapper2.groupBy("DATE_FORMAT(create_time, '%Y-%m-%d')");
                wrapper2.orderByAsc("date");
                List<Map<String, Object>> unknownData = userService.listMaps(wrapper2);
                
                // 组装三趋势数据
                Map<String, Object> maleItem = new HashMap<>();
                maleItem.put("name", "男");
                maleItem.put("data", maleData);
                multiTrendData.add(maleItem);
                
                Map<String, Object> femaleItem = new HashMap<>();
                femaleItem.put("name", "女");
                femaleItem.put("data", femaleData);
                multiTrendData.add(femaleItem);
                
                Map<String, Object> unknownItem = new HashMap<>();
                unknownItem.put("name", "未知");
                unknownItem.put("data", unknownData);
                multiTrendData.add(unknownItem);
            }
            
            result.put("trendData", multiTrendData);
            result.put("chartType", "multiple");
        } else {
            // 未指定类型，返回总用户数据
            QueryWrapper<User> wrapper = new QueryWrapper<>();
            wrapper.select("DATE_FORMAT(create_time, '%Y-%m-%d') as date, COUNT(*) as count");
            wrapper.groupBy("DATE_FORMAT(create_time, '%Y-%m-%d')");
            wrapper.orderByAsc("date");
            List<Map<String, Object>> totalData = userService.listMaps(wrapper);
            result.put("trendData", totalData);
            result.put("chartType", "single");
        }
        
        return result;
    }

    /**
     * 获取资料总数趋势数据
     * @param isPublic 是否公开：0-不公开，1-公开
     * @return 资料总数趋势数据
     */
    @GetMapping("/material/trend")
    public Map<String, Object> getMaterialTrend(Integer isPublic) {
        Map<String, Object> result = new HashMap<>();
        
        // 1. 如果指定了具体值，返回单组数据
        if (isPublic != null) {
            QueryWrapper<Material> wrapper = new QueryWrapper<>();
            wrapper.eq("is_deleted", 0); // 排除已删除资料
            wrapper.eq("status", 0); // 已发布状态
            wrapper.eq("is_public", isPublic);
            
            // 按创建时间分组统计，获取趋势数据
            wrapper.select("DATE_FORMAT(create_time, '%Y-%m-%d') as date, COUNT(*) as count");
            wrapper.groupBy("DATE_FORMAT(create_time, '%Y-%m-%d')");
            wrapper.orderByAsc("date");
            
            List<Map<String, Object>> trendData = materialService.listMaps(wrapper);
            result.put("trendData", trendData);
            result.put("chartType", "single");
        } 
        // 2. 如果未指定具体值，返回公开和不公开两组数据
        else {
            List<Map<String, Object>> multiTrendData = new ArrayList<>();
            
            // 不公开资料数据
            QueryWrapper<Material> wrapper0 = new QueryWrapper<>();
            wrapper0.eq("is_deleted", 0);
            wrapper0.eq("status", 0);
            wrapper0.eq("is_public", 0);
            wrapper0.select("DATE_FORMAT(create_time, '%Y-%m-%d') as date, COUNT(*) as count");
            wrapper0.groupBy("DATE_FORMAT(create_time, '%Y-%m-%d')");
            wrapper0.orderByAsc("date");
            List<Map<String, Object>> privateData = materialService.listMaps(wrapper0);
            
            // 公开资料数据
            QueryWrapper<Material> wrapper1 = new QueryWrapper<>();
            wrapper1.eq("is_deleted", 0);
            wrapper1.eq("status", 0);
            wrapper1.eq("is_public", 1);
            wrapper1.select("DATE_FORMAT(create_time, '%Y-%m-%d') as date, COUNT(*) as count");
            wrapper1.groupBy("DATE_FORMAT(create_time, '%Y-%m-%d')");
            wrapper1.orderByAsc("date");
            List<Map<String, Object>> publicData = materialService.listMaps(wrapper1);
            
            // 组装双趋势数据
            Map<String, Object> privateItem = new HashMap<>();
            privateItem.put("name", "不公开");
            privateItem.put("data", privateData);
            multiTrendData.add(privateItem);
            
            Map<String, Object> publicItem = new HashMap<>();
            publicItem.put("name", "公开");
            publicItem.put("data", publicData);
            multiTrendData.add(publicItem);
            
            result.put("trendData", multiTrendData);
            result.put("chartType", "multiple");
        }
        
        return result;
    }

    /**
     * 获取标签总数趋势数据
     * @return 标签总数趋势数据
     */
    @GetMapping("/tag/trend")
    public Map<String, Object> getTagTrend() {
        Map<String, Object> result = new HashMap<>();
        QueryWrapper<Tag> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 0); // 正常状态标签
        
        // 按创建时间分组统计，获取趋势数据
        wrapper.select("DATE_FORMAT(create_time, '%Y-%m-%d') as date, COUNT(*) as count");
        wrapper.groupBy("DATE_FORMAT(create_time, '%Y-%m-%d')");
        wrapper.orderByAsc("date");
        
        List<Map<String, Object>> trendData = tagService.listMaps(wrapper);
        result.put("trendData", trendData);
        result.put("chartType", "single");
        return result;
    }

    /**
     * 获取分类总数趋势数据
     * @return 分类总数趋势数据
     */
    @GetMapping("/category/trend")
    public Map<String, Object> getCategoryTrend() {
        Map<String, Object> result = new HashMap<>();
        QueryWrapper<Category> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 0); // 正常状态分类
        
        // 按创建时间分组统计，获取趋势数据
        wrapper.select("DATE_FORMAT(create_time, '%Y-%m-%d') as date, COUNT(*) as count");
        wrapper.groupBy("DATE_FORMAT(create_time, '%Y-%m-%d')");
        wrapper.orderByAsc("date");
        
        List<Map<String, Object>> trendData = categoryService.listMaps(wrapper);
        result.put("trendData", trendData);
        result.put("chartType", "single");
        return result;
    }

    /**
     * 获取所有资料的下载次数趋势数据
     * @return 所有资料的下载次数趋势数据
     */
    @GetMapping("/download/trend")
    public Map<String, Object> getDownloadTrend() {
        Map<String, Object> result = new HashMap<>();
        QueryWrapper<Download> wrapper = new QueryWrapper<>();
        
        // 按创建时间分组统计，获取趋势数据
        wrapper.select("DATE_FORMAT(download_time, '%Y-%m-%d') as date, SUM(1) as count");
        wrapper.groupBy("DATE_FORMAT(download_time, '%Y-%m-%d')");
        wrapper.orderByAsc("date");
        
        List<Map<String, Object>> trendData = downloadService.listMaps(wrapper);
        result.put("trendData", trendData);
        result.put("chartType", "single");
        return result;
    }
}
