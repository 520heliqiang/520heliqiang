package com.xl.copyright.common.constants;

/**
 * 系统常量
 */
public interface Constants {

    // ==================== JWT ====================
    String TOKEN_HEADER = "Authorization";
    String TOKEN_PREFIX = "Bearer ";

    // ==================== Redis Key ====================
    String REDIS_TOKEN_PREFIX = "user:token:";
    String REDIS_CAPTCHA_PREFIX = "captcha:";
    String REDIS_USER_INFO_PREFIX = "user:info:";

    // ==================== 分页 ====================
    int DEFAULT_PAGE_NUM = 1;
    int DEFAULT_PAGE_SIZE = 10;
    int MAX_PAGE_SIZE = 100;

    // ==================== 状态 ====================
    int STATUS_ENABLE = 1;
    int STATUS_DISABLE = 0;
    int DELETED = 1;
    int NOT_DELETED = 0;
}
