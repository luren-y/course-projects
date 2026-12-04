package com.wedding.controller.admin;

import com.wedding.common.Result;
import com.wedding.service.DashboardService;
import com.wedding.vo.DashboardVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台-数据看板
 */
@Api(tags = "后台-数据看板")
@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {

    @Autowired
    private DashboardService dashboardService;

    @ApiOperation("看板统计(数字卡片+近7天趋势)")
    @GetMapping("/stats")
    public Result<DashboardVO> stats() {
        return Result.ok(dashboardService.stats());
    }
}
