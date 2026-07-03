package com.stack.api.controller;


import cn.hutool.core.io.FileUtil;
import com.stack.api.config.properties.FileConfigProperties;
import com.stack.api.pojo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;


@Slf4j
@Api(tags = "上传相关")
@RestController
@RequestMapping("/res")
public class UploadController {


    @Autowired
    private FileConfigProperties fileConfigProperties;


    private final String[] IMAGE_EXTENSIONS = {"jpg", "jpeg", "png", "gif", "bmp", "webp", "svg"};


    // 判断是否为图片文件
    private boolean isImageFile(String filename) {
        String ext = getFileExtension(filename).toLowerCase();
        for (String allowed : IMAGE_EXTENSIONS) {
            if (ext.equals(allowed)) {
                return true;
            }
        }
        return false;
    }

    // 获取文件扩展名
    private String getFileExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        return lastDot == -1 ? "" : filename.substring(lastDot + 1);
    }

    // 推断 Content-Type
    private String guessContentType(String filename) {
        String ext = getFileExtension(filename).toLowerCase();
        switch (ext) {
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "png":
                return "image/png";
            case "gif":
                return "image/gif";
            case "bmp":
                return "image/bmp";
            case "webp":
                return "image/webp";
            case "svg":
                return "image/svg+xml";
            default:
                return null;
        }
    }


    @ApiOperation(value = "上传文档")
    @PostMapping("/upload")
    public Result uploadFile(@RequestParam(value = "file", required = false) MultipartFile file) {

        // 1. 检查文件是否为空
        if (file == null || file.isEmpty()) {
            return Result.error("文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.trim().isEmpty()) {
            return Result.error("文件名无效");
        }

        // 2. 获取文件后缀（统一转小写）
        String suffix = FileUtil.getSuffix(originalFilename).toLowerCase();

        // 3. 白名单校验：只允许 .doc, .docx, .wps
        if (!"xlsx".equals(suffix) && !"doc".equals(suffix) && !"docx".equals(suffix) && !"wps".equals(suffix)) {
            return Result.error("不支持的文件类型，仅允许、.xlsx .doc、.docx、.wps 文件");
        }

        // 4. 生成唯一文件名
        String uuidName = UUID.randomUUID().toString().replace("-", "");
        String newFileName = uuidName + "." + suffix;
        log.info("重命名文件：===>{}", newFileName);

        // 5. 设置文件存储路径
        String uploadPath = fileConfigProperties.getUploadPath();
        String filePath = uploadPath + File.separator + newFileName;
        File newFile = new File(filePath);

        // 6. 确保父目录存在
        if (!newFile.getParentFile().exists()) {
            boolean mkdirs = newFile.getParentFile().mkdirs();
            if (!mkdirs) {
                log.error("无法创建上传目录：{}", newFile.getParentFile().getAbsolutePath());
                return Result.error("文件上传失败：目录创建失败");
            }
        }

        // 7. 写入磁盘
        try {
            file.transferTo(newFile);
            log.info("文件上传完毕 ===> {}", newFile.getAbsolutePath());

//            String fileUrl = fileConfigProperties.getDomain() +
//                    fileConfigProperties.getReturnPath() + newFileName;

            String fileUrl = fileConfigProperties.getReturnPath() + newFileName;

            return Result.data(fileUrl);
        } catch (IOException e) {
            log.error("文件上传失败", e);
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 预览图片或下载其他类型文件
     */
    @ApiIgnore
    @GetMapping("/preview/{filename:.+}")
    public ResponseEntity<Resource> previewOrDownloadFile(@PathVariable String filename) throws IOException {
        // 1. 构建安全文件路径（防止路径穿越）
        Path uploadDir = Paths.get(fileConfigProperties.getUploadPath()).toAbsolutePath().normalize();
        Path filePath = uploadDir.resolve(filename).normalize();

        // 2. 安全检查：确保文件在上传目录内
        if (!filePath.startsWith(uploadDir)) {
            return ResponseEntity.badRequest().build();
        }

        // 3. 检查文件是否存在且可读
        if (!Files.exists(filePath) || !Files.isReadable(filePath)) {
            return ResponseEntity.notFound().build();
        }

        // 4. 创建 Resource
        Resource resource;
        try {
            resource = new org.springframework.core.io.FileSystemResource(filePath.toFile());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }

        // 5. 推断 Content-Type
        String contentType = guessContentType(filename);
        if (contentType == null) {
            contentType = "application/octet-stream";
        }

        // 6. 判断是否为图片文件
        boolean isImage = isImageFile(filename);

        // 7. 返回响应
        if (isImage) {
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
        } else {
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
        }
    }


//    @GetMapping("/preview/{filename}")
//    public ResponseEntity<Resource> previewFile(@PathVariable String filename) throws IOException {
//        Path filePath = Paths.get(fileConfigProperties.getUploadPath() + "/", filename);
//        Resource resource = new org.springframework.core.io.FileSystemResource(filePath);
//        if (resource.exists() && resource.isReadable()) {
//            return ResponseEntity.ok()
//                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
//                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
//                    .body(resource);
//        } else {
//            return ResponseEntity.notFound().build();
//        }
//    }


//    @GetMapping("/preview/{filename:.+}")
//    public ResponseEntity<Resource> previewImage(@PathVariable String filename) throws IOException {
//
//        // 1. 校验文件扩展名
//        if (!isImageFile(filename)) {
//            return ResponseEntity.badRequest().build();
//        }
//
//        // 2. 构建安全文件路径（防止路径穿越）
//        Path uploadDir = Paths.get(fileConfigProperties.getUploadPath()).toAbsolutePath().normalize();
//        Path filePath = uploadDir.resolve(filename).normalize();
//
//        // 3. 安全检查：确保文件在上传目录内
//        if (!filePath.startsWith(uploadDir)) {
//            return ResponseEntity.badRequest().build();
//        }
//
//        // 4. 创建 Resource
//        Resource resource;
//        try {
//            resource = new UrlResource(filePath.toUri());
//        } catch (MalformedURLException e) {
//            return ResponseEntity.internalServerError().build();
//        }
//
//        // 5. 检查文件是否存在且可读
//        if (!resource.exists() || !resource.isReadable()) {
//            return ResponseEntity.notFound().build();
//        }
//
//        // 6. 推断 Content-Type
//        String contentType = guessContentType(filename);
//        if (contentType == null) {
//            contentType = "application/octet-stream";
//        }
//
//        // 7. 返回响应（inline 表示预览）
//        return ResponseEntity.ok()
//                .contentType(MediaType.parseMediaType(contentType))
//                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
//                .body(resource);
//    }
//

}
