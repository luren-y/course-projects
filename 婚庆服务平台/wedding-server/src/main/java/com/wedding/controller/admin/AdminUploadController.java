package com.wedding.controller.admin;

import com.wedding.common.BusinessException;
import com.wedding.common.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 后台-文件上传
 */
@Api(tags = "后台-文件上传")
@RestController
@RequestMapping("/api/admin/upload")
public class AdminUploadController {

    private static final List<String> ALLOWED_EXT = Arrays.asList("jpg", "jpeg", "png");
    private static final long MAX_SIZE = 2 * 1024 * 1024L;
    private static final DateTimeFormatter DIR_FORMATTER = DateTimeFormatter.ofPattern("yyyy/MM");

    @Value("${upload.path:./upload}")
    private String uploadPath;

    @ApiOperation("图片上传(≤2MB,jpg/jpeg/png)")
    @PostMapping("/image")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择文件");
        }
        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.contains(".")) {
            throw new BusinessException("文件格式不合法");
        }
        String ext = originalName.substring(originalName.lastIndexOf('.') + 1).toLowerCase();
        if (!ALLOWED_EXT.contains(ext)) {
            throw new BusinessException("仅支持 jpg/jpeg/png 格式");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BusinessException("图片大小不能超过2MB");
        }
        // 内容类型双重校验
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException("仅支持图片文件");
        }

        try {
            String subDir = LocalDate.now().format(DIR_FORMATTER);
            File dir = new File(uploadPath, subDir);
            if (!dir.exists() && !dir.mkdirs()) {
                throw new BusinessException("上传目录创建失败");
            }
            String filename = UUID.randomUUID().toString().replace("-", "") + "." + ext;
            file.transferTo(new File(dir, filename));
            return Result.ok("/upload/" + subDir + "/" + filename);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("上传失败: " + e.getMessage());
        }
    }
}
