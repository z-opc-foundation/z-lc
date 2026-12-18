package com.zifang.z.lc.web.controller;

import com.zifang.util.core.meta.Result;
import com.zifang.util.core.meta.page.PageResult;
import com.zifang.z.lc.common.dto.AppCreateReq;
import com.zifang.z.lc.common.dto.AppDTO;
import com.zifang.z.lc.common.dto.AppUpdateReq;
import com.zifang.z.lc.core.app.AppAdminService;
import com.zifang.z.meta.api.annotation.BizApi;
import com.zifang.z.meta.api.annotation.BizField;
import com.zifang.z.meta.api.annotation.BizParam;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * App 管理中心 Controller - F035 T1
 * <p>
 * API: /api/lc/app
 */
@RestController
@RequestMapping("/api/lc/app")
public class AppAdminController {

    private static final String DEFAULT_TENANT = "default";

    @Resource
    private AppAdminService appAdminService;

    @PostMapping("/create")
    @BizApi(summary = "create", description = "", tags = { "z-lc" })
    public Result<AppDTO> create(@RequestBody @BizParam(name = "request", type = BizField.FieldType.STRING, description = "", position = BizParam.Position.BODY) AppCreateReq request) {
        if (request.getTenantCode() == null) {
            request.setTenantCode(DEFAULT_TENANT);
        }
        AppDTO result = appAdminService.createApp(request);
        return Result.success(result);
    }

    @PostMapping("/update")
    @BizApi(summary = "update", description = "", tags = { "z-lc" })
    public Result<AppDTO> update(@RequestBody @BizParam(name = "request", type = BizField.FieldType.STRING, description = "", position = BizParam.Position.BODY) AppUpdateReq request) {
        AppDTO result = appAdminService.updateApp(request);
        return Result.success(result);
    }

    @PostMapping("/delete")
    @BizApi(summary = "delete", description = "", tags = { "z-lc" })
    public Result<Boolean> delete(@RequestBody @BizParam(name = "request", type = BizField.FieldType.STRING, description = "", position = BizParam.Position.BODY) AppDTO request) {
        // 按 appCode 查找再删除
        AppDTO app = appAdminService.getAppByCode(DEFAULT_TENANT, request.getAppCode());
        if (app != null && app.getId() != null) {
            appAdminService.deleteApp(app.getId());
        }
        return Result.success(true);
    }

    @GetMapping("/list")
    @BizApi(summary = "list", description = "", tags = { "z-lc" })
    public Result<List<AppDTO>> list() {
        PageResult<AppDTO> page = appAdminService.listApps(DEFAULT_TENANT, 1, 200);
        return Result.success(page.getRecords());
    }

    @GetMapping("/detail")
    @BizApi(summary = "getByCode", description = "", tags = { "z-lc" })
    public Result<AppDTO> getByCode(@RequestParam @BizParam(name = "appCode", type = BizField.FieldType.STRING, description = "", position = BizParam.Position.QUERY) String appCode) {
        AppDTO result = appAdminService.getAppByCode(DEFAULT_TENANT, appCode);
        return Result.success(result);
    }

    @PostMapping("/publish")
    @BizApi(summary = "publish", description = "", tags = { "z-lc" })
    public Result<Boolean> publish(@RequestBody @BizParam(name = "request", type = BizField.FieldType.STRING, description = "", position = BizParam.Position.BODY) AppDTO request) {
        appAdminService.publishApp(DEFAULT_TENANT, request.getAppCode());
        return Result.success(true);
    }

    @PostMapping("/archive")
    @BizApi(summary = "archive", description = "", tags = { "z-lc" })
    public Result<Boolean> archive(@RequestBody @BizParam(name = "request", type = BizField.FieldType.STRING, description = "", position = BizParam.Position.BODY) AppDTO request) {
        appAdminService.archiveApp(DEFAULT_TENANT, request.getAppCode());
        return Result.success(true);
    }
}



