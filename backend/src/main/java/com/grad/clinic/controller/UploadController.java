package com.grad.clinic.controller;

import cn.hutool.core.util.IdUtil;
import com.grad.clinic.common.AuthUtils;
import com.grad.clinic.common.BusinessException;
import com.grad.clinic.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    @Value("${upload.path}")
    private String uploadPath;

    @PostMapping("/avatar")
    public Result<Map<String, String>> avatar(@RequestParam("file") MultipartFile file) {
        AuthUtils.requireRole("ADMIN", "DOCTOR");
        if (file.isEmpty()) {
            throw new BusinessException("文件为空");
        }
        String original = file.getOriginalFilename();
        String ext = "";
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf("."));
        }
        String filename = IdUtil.fastSimpleUUID() + ext;
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        try {
            file.transferTo(new File(dir, filename));
        } catch (Exception e) {
            throw new BusinessException("上传失败：" + e.getMessage());
        }
        Map<String, String> map = new HashMap<>();
        map.put("url", "/uploads/" + filename);
        return Result.ok(map);
    }
}
