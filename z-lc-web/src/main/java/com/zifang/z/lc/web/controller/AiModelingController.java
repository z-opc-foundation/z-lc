package com.zifang.z.lc.web.controller;

import com.zifang.util.core.meta.Result;
import com.zifang.z.lc.core.ai.AiModelingService;
import com.zifang.z.meta.api.annotation.BizApi;
import com.zifang.z.meta.api.annotation.BizField;
import com.zifang.z.meta.api.annotation.BizParam;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * AI 对话式产品制造 API (F035 T9-T13)
 */
@RestController
@RequestMapping("/api/lc/ai")
public class AiModelingController {

    @Resource
    private AiModelingService aiModelingService;

    @PostMapping("/model-suggestion")
    @BizApi(summary = "generateModelSuggestion", description = "", tags = { "z-lc" })
    public Result<Map<String, Object>> generateModelSuggestion(@RequestBody @BizParam(name = "request", type = BizField.FieldType.JSON, description = "", position = BizParam.Position.BODY) Map<String, String> request) {
        String appCode = request.get("appCode");
        String description = request.get("description");
        return Result.success(aiModelingService.generateModelSuggestion(appCode, description));
    }

    @PostMapping("/apply-suggestion")
    @BizApi(summary = "applyModelSuggestion", description = "", tags = { "z-lc" })
    public Result<Map<String, Object>> applyModelSuggestion(@RequestBody @BizParam(name = "suggestion", type = BizField.FieldType.JSON, description = "", position = BizParam.Position.BODY) Map<String, Object> suggestion) {
        String appCode = (String) suggestion.get("appCode");
        return Result.success(aiModelingService.applyModelSuggestion(appCode, suggestion));
    }

    @PostMapping("/generate-form")
    @BizApi(summary = "generateFormLayout", description = "", tags = { "z-lc" })
    public Result<Map<String, Object>> generateFormLayout(@RequestBody @BizParam(name = "request", type = BizField.FieldType.JSON, description = "", position = BizParam.Position.BODY) Map<String, String> request) {
        return Result.success(aiModelingService.generateFormLayout(request.get("appCode"), request.get("entityCode")));
    }

    @PostMapping("/analyze-data")
    @BizApi(summary = "analyzeData", description = "", tags = { "z-lc" })
    public Result<Map<String, Object>> analyzeData(@RequestBody @BizParam(name = "request", type = BizField.FieldType.JSON, description = "", position = BizParam.Position.BODY) Map<String, String> request) {
        return Result.success(aiModelingService.analyzeData(request.get("appCode"), request.get("entityCode")));
    }

    @PostMapping("/productize")
    @BizApi(summary = "oneClickProductize", description = "", tags = { "z-lc" })
    public Result<Map<String, Object>> oneClickProductize(@RequestBody @BizParam(name = "request", type = BizField.FieldType.JSON, description = "", position = BizParam.Position.BODY) Map<String, String> request) {
        return Result.success(aiModelingService.oneClickProductize(request.get("appCode")));
    }

    @GetMapping("/mcp-tools")
    @BizApi(summary = "getMcpToolDefinitions", description = "", tags = { "z-lc" })
    public Result<List<Map<String, Object>>> getMcpToolDefinitions() {
        return Result.success(aiModelingService.getMcpToolDefinitions());
    }
}



