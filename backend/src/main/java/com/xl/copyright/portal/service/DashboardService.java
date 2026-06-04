package com.xl.copyright.portal.service;

import com.xl.copyright.portal.vo.DashboardVO;

public interface DashboardService {

    /**
     * 获取工作台概览数据
     *
     * @param memberId 当前登录会员ID
     * @param memberType 当前登录会员类型
     * @return 概览 VO
     */
    DashboardVO getOverview(Long memberId, String memberType);
}
