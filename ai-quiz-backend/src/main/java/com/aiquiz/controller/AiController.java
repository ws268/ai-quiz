package com.aiquiz.controller;

import com.aiquiz.common.PageResult;
import com.aiquiz.common.Result;
import com.aiquiz.dto.AiGenerateDTO;
import com.aiquiz.dto.AiGradeDTO;
import com.aiquiz.dto.AiImageGradeDTO;
import com.aiquiz.dto.AiSearchDTO;
import com.aiquiz.entity.Question;
import com.aiquiz.entity.SearchRecord;
import com.aiquiz.mapper.SearchRecordMapper;
import com.aiquiz.security.UserPrincipal;
import com.aiquiz.service.AiService;
import com.aiquiz.service.QuestionService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;
    private final QuestionService questionService;
    private final SearchRecordMapper searchRecordMapper;

    public AiController(AiService aiService, QuestionService questionService, SearchRecordMapper searchRecordMapper) {
        this.aiService = aiService;
        this.questionService = questionService;
        this.searchRecordMapper = searchRecordMapper;
    }

    @PostMapping("/generate")
    public Result<List<Question>> generateQuestions(@AuthenticationPrincipal UserPrincipal principal,
                                                     @Valid @RequestBody AiGenerateDTO dto) {
        List<Question> questions = aiService.generateQuestions(dto, principal.getUserId());
        return Result.success(questions);
    }

    @PostMapping("/generate-and-save")
    public Result<List<Question>> generateAndSave(@AuthenticationPrincipal UserPrincipal principal,
                                                    @Valid @RequestBody AiGenerateDTO dto) {
        List<Question> questions = aiService.generateQuestions(dto, principal.getUserId());
        List<Question> saved = questionService.batchAddQuestions(
                questions.stream().map(q -> {
                    com.aiquiz.dto.QuestionDTO qdto = new com.aiquiz.dto.QuestionDTO();
                    qdto.setType(q.getType());
                    qdto.setSubject(q.getSubject());
                    qdto.setDifficulty(q.getDifficulty());
                    qdto.setContent(q.getContent());
                    qdto.setOptionsJson(q.getOptionsJson());
                    qdto.setAnswer(q.getAnswer());
                    qdto.setAnalysis(q.getAnalysis());
                    return qdto;
                }).collect(Collectors.toList()),
                principal.getUserId()
        );
        return Result.success(saved);
    }

    @PostMapping("/grade")
    public Result<Map<String, Object>> gradeQuestion(@Valid @RequestBody AiGradeDTO dto) {
        Map<String, Object> result = aiService.gradeQuestion(dto);
        return Result.success(result);
    }

    @PostMapping("/grade-image")
    public Result<Map<String, Object>> gradeFromImage(@Valid @RequestBody AiImageGradeDTO dto) {
        Map<String, Object> result = aiService.gradeFromImage(dto);
        return Result.success(result);
    }

    @PostMapping("/search")
    public Result<Object> searchQuestions(@AuthenticationPrincipal UserPrincipal principal,
                                          @RequestParam(required = false) String text,
                                          @RequestParam(required = false) String imageBase64) {
        if ((text == null || text.trim().isEmpty())
                && (imageBase64 == null || imageBase64.trim().isEmpty())) {
            return Result.error("请输入题目文字或上传图片");
        }
        Map<String, Object> searchResult = aiService.searchQuestions(text, imageBase64);
        String aiResult = (String) searchResult.get("results");

        // Count questions in result
        int questionCount = 0;
        try {
            String jsonStr = aiResult.trim();
            if (jsonStr.startsWith("```")) {
                jsonStr = jsonStr.replaceAll("```json?", "").replaceAll("```", "").trim();
            }
            int start = jsonStr.indexOf('[');
            int end = jsonStr.lastIndexOf(']');
            if (start >= 0 && end > start) {
                jsonStr = jsonStr.substring(start, end + 1);
            }
            com.alibaba.fastjson.JSONArray arr = com.alibaba.fastjson.JSON.parseArray(jsonStr);
            questionCount = arr.size();
        } catch (Exception ignored) {}

        // Save search record (don't store full Base64 image to avoid DB bloat)
        SearchRecord record = new SearchRecord();
        record.setUserId(principal.getUserId());
        record.setInputText(text);
        if (imageBase64 != null) {
            record.setImageBase64("[image]");
        }
        record.setResultJson(aiResult);
        record.setQuestionCount(questionCount);
        searchRecordMapper.insert(record);

        return Result.success(searchResult);
    }

    @GetMapping("/search-records")
    public Result<PageResult<SearchRecord>> getSearchRecords(@AuthenticationPrincipal UserPrincipal principal,
                                                              @RequestParam(defaultValue = "1") int page,
                                                              @RequestParam(defaultValue = "10") int size) {
        int offset = (page - 1) * size;
        List<SearchRecord> records = searchRecordMapper.findByUserId(principal.getUserId(), offset, size);
        int total = searchRecordMapper.countByUserId(principal.getUserId());
        return Result.success(PageResult.of(records, total, size, page));
    }

    @GetMapping("/search-records/{id}")
    public Result<SearchRecord> getSearchRecord(@AuthenticationPrincipal UserPrincipal principal,
                                                 @PathVariable Long id) {
        SearchRecord record = searchRecordMapper.findById(id);
        if (record == null) {
            return Result.error("记录不存在");
        }
        if (!record.getUserId().equals(principal.getUserId())) {
            return Result.error("无权查看该记录");
        }
        return Result.success(record);
    }

    @PostMapping("/validate-generated")
    public Result<List<Map<String, Object>>> validateGenerated(@RequestBody Map<String, Object> request) {
        String subject = (String) request.get("subject");
        String type = (String) request.get("type");
        Integer count = request.get("count") != null ? (Integer) request.get("count") : 1;
        Integer difficulty = request.get("difficulty") != null ? (Integer) request.get("difficulty") : 2;
        String knowledgePoint = (String) request.get("knowledgePoint");
        String generatedQuestions = (String) request.get("generatedQuestions");

        AiGenerateDTO dto = new AiGenerateDTO();
        dto.setSubject(subject);
        dto.setType(type);
        dto.setCount(count);
        dto.setDifficulty(difficulty);
        dto.setKnowledgePoint(knowledgePoint);

        List<Map<String, Object>> result = aiService.validateGeneratedQuestions(
                generatedQuestions != null ? generatedQuestions : "[]", dto);
        return Result.success(result);
    }
}
