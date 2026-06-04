package com.xl.copyright.common.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.xl.copyright.security.LoginUser;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * MyBatis-Plus 自动填充处理器
 */
@Slf4j
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, now);
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, now);
        this.strictInsertFill(metaObject, "deleted", Integer.class, 0);
        Long currentUserId = getCurrentUserId();
        if (currentUserId != null) {
            // 兼容 Long 类型字段（BaseEntity）和 String 类型字段（如 biz_drama.create_by varchar）
            this.strictInsertFill(metaObject, "createBy", Long.class, currentUserId);
            this.strictInsertFill(metaObject, "updateBy", Long.class, currentUserId);
            this.strictInsertFill(metaObject, "createBy", String.class, String.valueOf(currentUserId));
            this.strictInsertFill(metaObject, "updateBy", String.class, String.valueOf(currentUserId));
        }
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
        Long currentUserId = getCurrentUserId();
        if (currentUserId != null) {
            this.strictUpdateFill(metaObject, "updateBy", Long.class, currentUserId);
            this.strictUpdateFill(metaObject, "updateBy", String.class, String.valueOf(currentUserId));
        }
    }

    /**
     * 从 SecurityContext 中获取当前登录用户 ID（memberId）
     */
    private Long getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()
                    && authentication.getPrincipal() instanceof LoginUser) {
                return ((LoginUser) authentication.getPrincipal()).getMemberId();
            }
        } catch (Exception e) {
            log.warn("获取当前用户ID失败: {}", e.getMessage());
        }
        return null;
    }
}
