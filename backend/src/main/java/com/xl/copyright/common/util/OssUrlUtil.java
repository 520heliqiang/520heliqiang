package com.xl.copyright.common.util;

/**
 * OSS URL 工具：统一处理存储路径与完整访问 URL 的互转
 * <p>
 * 规则：数据库只存相对路径（如 copyright/cover/202603/xxx.png），
 * 查询返回时拼接域名前缀，修改 OSS 域名只需改 DOMAIN 常量。
 */
public class OssUrlUtil {

    public static final String DOMAIN = "https://oss.artlinkworld.cn/";

    private OssUrlUtil() {}

    /**
     * 保存入库前调用：将完整 URL 转为相对路径。
     * 兼容以下输入：
     *   https://oss.artlinkworld.cn/copyright/...  → copyright/...
     *   /copyright/...                              → copyright/...
     *   copyright/...                               → copyright/...（原样）
     *   null / 空串                                 → 原样
     */
    public static String toRelativePath(String url) {
        if (url == null || url.isEmpty()) return url;
        // 去掉完整域名前缀
        if (url.startsWith(DOMAIN)) {
            return url.substring(DOMAIN.length());
        }
        // 兼容其他 http(s) 开头：取第一个路径段之后的部分
        if (url.startsWith("http://") || url.startsWith("https://")) {
            int idx = url.indexOf('/', url.indexOf("://") + 3);
            return idx >= 0 ? url.substring(idx + 1) : url;
        }
        // 去掉前导斜杠
        if (url.startsWith("/")) {
            return url.substring(1);
        }
        return url;
    }

    /**
     * 查询返回前调用：将相对路径补全为完整访问 URL。
     * 兼容以下输入：
     *   copyright/...        → https://oss.artlinkworld.cn/copyright/...
     *   /copyright/...       → https://oss.artlinkworld.cn/copyright/...（去除前导斜杠）
     *   https://... 开头     → 原样返回（已是完整 URL）
     *   null / 空串          → 原样
     */
    public static String toFullUrl(String path) {
        if (path == null || path.isEmpty()) return path;
        if (path.startsWith("http://") || path.startsWith("https://")) return path;
        // 去掉前导斜杠，避免与 DOMAIN 末尾斜杠产生双斜杠
        String cleanPath = path.startsWith("/") ? path.substring(1) : path;
        return DOMAIN + cleanPath;
    }
}
