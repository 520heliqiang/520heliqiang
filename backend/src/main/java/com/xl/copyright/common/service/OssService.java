package com.xl.copyright.common.service;

import com.aliyun.oss.ClientBuilderConfiguration;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PutObjectRequest;
import com.xl.copyright.common.exception.BusinessException;
import com.xl.copyright.config.OssProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * 阿里云 OSS 文件上传服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OssService {

    private final OssProperties ossProperties;

    /** bucket 名称，与 hr-cms 共用 */
    private static final String BUCKET_NAME = "short-theatre-hr";

    /** 文件访问域名 */
    private static final String DOWNLOAD_DOMAIN = "https://oss.artlinkworld.cn/";

    /** 本项目文件存储根目录 */
    private static final String BASE_DIR = "copyright/";

    private static final long DEFAULT_MAX_FILE_SIZE = 20 * 1024 * 1024L; // 20 MB
    private static final long SCRIPT_MAX_FILE_SIZE = 20 * 1024 * 1024L; // 20 MB
    private static final Set<String> ALLOWED_EXTENSIONS = new HashSet<>(Arrays.asList(
            ".jpg", ".jpeg", ".png", ".pdf", ".doc", ".docx", ".xls", ".xlsx", ".txt"
    ));
    private static final Set<String> SCRIPT_ALLOWED_EXTENSIONS = new HashSet<>(Arrays.asList(
            ".pdf", ".doc", ".docx", ".txt"
    ));
    private static final Set<String> ALLOWED_CONTENT_TYPES = new HashSet<>(Arrays.asList(
            "image/jpeg",
            "image/png",
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "text/plain"
    ));

    /**
     * 上传文件到 OSS
     *
     * @param file      MultipartFile
     * @param directory 业务子目录，如 "license"、"avatar"
     * @return 文件公网访问 URL
     */
    public String upload(MultipartFile file, String directory) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }
        long maxFileSize = resolveMaxFileSize(directory);
        if (file.getSize() > maxFileSize) {
            throw new BusinessException("文件大小不能超过 " + (maxFileSize / 1024 / 1024) + "MB");
        }

        String contentType = file.getContentType();
        String suffix = suffixOf(file.getOriginalFilename());
        if (isScriptDirectory(directory)) {
            if (!SCRIPT_ALLOWED_EXTENSIONS.contains(suffix)) {
                throw new BusinessException("剧本文件仅支持 PDF、Word 或 TXT 格式");
            }
        } else if (!ALLOWED_EXTENSIONS.contains(suffix)
                && (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase(Locale.ROOT)))) {
            throw new BusinessException("仅支持图片、PDF、Word、Excel 或 TXT 文件");
        }

        String objectKey = buildObjectKey(directory, file.getOriginalFilename(), contentType);

        ClientBuilderConfiguration conf = new ClientBuilderConfiguration();
        conf.setCrcCheckEnabled(false);
        OSS ossClient = new OSSClientBuilder().build(
                ossProperties.getEndpoint(),
                ossProperties.getAccessKey(),
                ossProperties.getAccessSecret(),
                conf
        );
        try {
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(contentType);
            metadata.setContentLength(file.getSize());
            PutObjectRequest request = new PutObjectRequest(BUCKET_NAME, objectKey,
                    file.getInputStream(), metadata);
            ossClient.putObject(request);
            return DOWNLOAD_DOMAIN + objectKey;
        } catch (Exception e) {
            log.error("OSS 上传失败, objectKey={}: {}", objectKey, e.getMessage(), e);
            throw new BusinessException("文件上传失败，请稍后重试");
        } finally {
            ossClient.shutdown();
        }
    }

    private String buildObjectKey(String directory, String originalFilename, String contentType) {
        String suffix = suffixOf(originalFilename);
        if (!suffix.isEmpty()) {
            return buildDatePath(directory, suffix);
        } else {
            if ("image/jpeg".equals(contentType)) suffix = ".jpg";
            else if ("image/png".equals(contentType)) suffix = ".png";
            else if ("application/pdf".equals(contentType)) suffix = ".pdf";
            else if ("application/msword".equals(contentType)) suffix = ".doc";
            else if ("application/vnd.openxmlformats-officedocument.wordprocessingml.document".equals(contentType)) suffix = ".docx";
            else if ("application/vnd.ms-excel".equals(contentType)) suffix = ".xls";
            else if ("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet".equals(contentType)) suffix = ".xlsx";
            else if ("text/plain".equals(contentType)) suffix = ".txt";
        }
        return buildDatePath(directory, suffix);
    }

    private String buildDatePath(String directory, String suffix) {
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        String uuid = UUID.randomUUID().toString().replace("-", "");
        return BASE_DIR + directory + "/" + datePath + "/" + uuid + suffix;
    }

    private long resolveMaxFileSize(String directory) {
        return isScriptDirectory(directory) ? SCRIPT_MAX_FILE_SIZE : DEFAULT_MAX_FILE_SIZE;
    }

    private boolean isScriptDirectory(String directory) {
        if (directory == null) {
            return false;
        }
        String normalized = directory.toLowerCase(Locale.ROOT);
        return "script".equals(normalized) || "script-submission".equals(normalized);
    }

    private String suffixOf(String originalFilename) {
        if (originalFilename == null || !originalFilename.contains(".")) {
            return "";
        }
        return originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase(Locale.ROOT);
    }
}
