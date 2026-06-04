package com.xl.copyright.portal.controller;

import com.xl.copyright.common.result.Result;
import com.xl.copyright.portal.service.DashboardService;
import com.xl.copyright.portal.vo.DashboardVO;
import com.xl.copyright.security.LoginUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 工作台接口（需要登录）
 */
@Api(tags = "工作台")
@RestController
@RequestMapping("/portal/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @ApiOperation("工作台概览数据")
    @GetMapping("/overview")
    public Result<DashboardVO> overview(@AuthenticationPrincipal LoginUser loginUser) {
        return Result.success(dashboardService.getOverview(loginUser.getMemberId(), loginUser.getMemberType()));
    }
}
