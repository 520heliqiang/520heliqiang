package com.xl.copyright.portal.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xl.copyright.common.result.PageResult;
import com.xl.copyright.common.result.Result;
import com.xl.copyright.portal.entity.BizNotification;
import com.xl.copyright.portal.mapper.BizNotificationMapper;
import com.xl.copyright.portal.vo.NotificationVO;
import com.xl.copyright.security.LoginUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Api(tags = "消息中心")
@RestController
@RequestMapping("/portal/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final BizNotificationMapper notificationMapper;

    @ApiOperation("消息分页列表")
    @GetMapping
    public Result<PageResult<NotificationVO>> page(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String notifyType,
            @RequestParam(required = false) String isRead,
            @AuthenticationPrincipal LoginUser loginUser) {

        LambdaQueryWrapper<BizNotification> wrapper = baseMemberWrapper(loginUser.getMemberId())
                .eq(notifyType != null && !notifyType.isEmpty(), BizNotification::getNotifyType, notifyType)
                .eq(isRead != null && !isRead.isEmpty(), BizNotification::getIsRead, isRead)
                .orderByDesc(BizNotification::getCreateTime);

        Page<BizNotification> pageResult = notificationMapper.selectPage(new Page<>(page, size), wrapper);
        List<NotificationVO> records = pageResult.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        return Result.success(new PageResult<>(pageResult.getTotal(), records));
    }

    @ApiOperation("最近消息")
    @GetMapping("/recent")
    public Result<List<NotificationVO>> recent(
            @RequestParam(defaultValue = "5") int limit,
            @AuthenticationPrincipal LoginUser loginUser) {
        int safeLimit = Math.max(1, Math.min(limit, 20));
        List<NotificationVO> records = notificationMapper.selectList(
                        baseMemberWrapper(loginUser.getMemberId())
                                .orderByDesc(BizNotification::getCreateTime)
                                .last("LIMIT " + safeLimit))
                .stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        return Result.success(records);
    }

    @ApiOperation("未读消息数")
    @GetMapping("/unread-count")
    public Result<Long> unreadCount(@AuthenticationPrincipal LoginUser loginUser) {
        Long count = notificationMapper.selectCount(
                baseMemberWrapper(loginUser.getMemberId())
                        .eq(BizNotification::getIsRead, "0"));
        return Result.success(count);
    }

    @ApiOperation("标记单条消息已读")
    @PutMapping("/{notifyId}/read")
    public Result<Void> markRead(
            @PathVariable Long notifyId,
            @AuthenticationPrincipal LoginUser loginUser) {
        BizNotification update = new BizNotification();
        update.setNotifyId(notifyId);
        update.setIsRead("1");
        update.setReadTime(LocalDateTime.now());
        update.setUpdateTime(LocalDateTime.now());

        notificationMapper.update(update,
                baseMemberWrapper(loginUser.getMemberId())
                        .eq(BizNotification::getNotifyId, notifyId));
        return Result.success();
    }

    @ApiOperation("全部标记已读")
    @PutMapping("/read-all")
    public Result<Void> markAllRead(
            @RequestParam(required = false) String notifyType,
            @AuthenticationPrincipal LoginUser loginUser) {
        BizNotification update = new BizNotification();
        update.setIsRead("1");
        update.setReadTime(LocalDateTime.now());
        update.setUpdateTime(LocalDateTime.now());

        notificationMapper.update(update,
                baseMemberWrapper(loginUser.getMemberId())
                        .eq(BizNotification::getIsRead, "0")
                        .eq(notifyType != null && !notifyType.isEmpty(), BizNotification::getNotifyType, notifyType));
        return Result.success();
    }

    private LambdaQueryWrapper<BizNotification> baseMemberWrapper(Long memberId) {
        return new LambdaQueryWrapper<BizNotification>()
                .eq(BizNotification::getMemberId, memberId);
    }

    private NotificationVO toVO(BizNotification n) {
        return NotificationVO.builder()
                .notifyId(n.getNotifyId())
                .notifyType(n.getNotifyType())
                .notifySubType(n.getNotifySubType())
                .title(n.getTitle())
                .content(n.getContent())
                .bizType(n.getBizType())
                .bizId(n.getBizId())
                .bizExtra(n.getBizExtra())
                .jumpType(n.getJumpType())
                .jumpUrl(n.getJumpUrl())
                .jumpParams(n.getJumpParams())
                .isRead(n.getIsRead())
                .readTime(n.getReadTime())
                .publishTime(n.getPublishTime())
                .createTime(n.getCreateTime())
                .build();
    }
}
