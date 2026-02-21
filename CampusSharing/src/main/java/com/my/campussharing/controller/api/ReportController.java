package com.my.campussharing.controller.api;


import com.my.campussharing.domain.Report;
import com.my.campussharing.service.impl.ReportServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 小程序举报管理控制器
 *
 * @author 20225080902007
 * @since 2025-12-16
 */
@RestController("apiReportController")
@RequestMapping("/api/report")
public class ReportController {

    @Autowired
    private ReportServiceImpl reportServiceImpl;

        /**
         * 举报违规用户
         * 100-恶意骚扰，101-违规推广，102-不良行为，103-其他违规行为
         * @param report 举报实体
         * @return 是否举报成功
         */
    @PostMapping("/user")
    public boolean reportUser(@RequestBody Report report) {
        return reportServiceImpl.save(report);
    }

    /**
     * 举报违规资料
     * 200-侵权盗版，201-低俗含色情暴力等，202-内容虚假信息，203-其他违规内容
     * @param report 举报实体
     * @return 是否举报成功
     */
    @PostMapping("/material")
    public boolean reportMaterial(@RequestBody Report report) {
        return reportServiceImpl.save(report);
    }

        /**
         * 举报违规评论
         * 300-人身攻击，301-违规推广，302-不良信息，303-无关评论，304-其他违规内容
         * @param report 举报实体
         * @return 是否举报成功
         */
    @PostMapping("/comment")
    public boolean reportComment(@RequestBody Report report) {
        return reportServiceImpl.save(report);
    }

}
