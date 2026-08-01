package com.aiquiz.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.aiquiz.dto.AiGenerateDTO;
import com.aiquiz.dto.AiGradeDTO;
import com.aiquiz.dto.AiImageGradeDTO;
import com.aiquiz.entity.Question;
import com.aiquiz.service.AiService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import javax.annotation.PostConstruct;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class AiServiceImpl implements AiService {

    @Value("${openai.api-key}")
    private String apiKey;

    @Value("${openai.base-url}")
    private String baseUrl;

    @Value("${openai.model}")
    private String model;

    @Value("${baidu-ocr.app-code}")


    private String ocrAppCode;

    private WebClient webClient;

    @PostConstruct
    public void init() {
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl + "/v1")
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    @Override
    public List<Question> generateQuestions(AiGenerateDTO dto, Long userId) {
        String typeName = getTypeName(dto.getType());
        String difficultyName = getDifficultyName(dto.getDifficulty());

        String knowledgePart = "";
        if (dto.getKnowledgePoint() != null && !dto.getKnowledgePoint().trim().isEmpty()) {
            knowledgePart = String.format("，重点考察【%s】相关知识点", dto.getKnowledgePoint());
        }

        String prompt = String.format(
                "请作为出题专家，为科目【%s】生成%d道%s，难度为%s%s。" +
                "请严格按照以下JSON数组格式返回，不要包含任何其他文字：\n" +
                "[{\"content\":\"题目内容\",\"optionsJson\":\"[{\\\"label\\\":\\\"A\\\",\\\"text\\\":\\\"选项A\\\"}]（选择题必须，判断题和简答题设为null）\",\"answer\":\"正确答案（选择题用字母如A或A,B，判断题用TRUE或FALSE）\",\"analysis\":\"题目解析\"}]",
                dto.getSubject(), dto.getCount(), typeName, difficultyName, knowledgePart
        );

        String response = callOpenAI(prompt);
        return parseQuestions(response, dto, userId);
    }

    @Override
    public Map<String, Object> searchQuestions(String inputText, String imageBase64) {
        // If image is provided, use Aliyun OCR to extract text with coordinates
        String ocrText = "";
        List<Map<String, Object>> ocrRegions = new ArrayList<>();
        if (imageBase64 != null && !imageBase64.isEmpty()) {
            try {
                Map<String, Object> ocrResult = recognizeImage(imageBase64);
                ocrText = (String) ocrResult.get("text");
                ocrRegions = (List<Map<String, Object>>) ocrResult.get("regions");
            } catch (Exception e) {
                throw new RuntimeException("图片识别失败: " + e.getMessage());
            }
        }

        // Combine user input text and OCR result
        StringBuilder contentBuilder = new StringBuilder();
        if (inputText != null && !inputText.trim().isEmpty()) {
            contentBuilder.append("学生提交的文字内容：\n").append(inputText).append("\n\n");
        }
        if (!ocrText.isEmpty()) {
            contentBuilder.append("从图片中识别出的文字内容：\n").append(ocrText).append("\n\n");
        }

        String prompt = "你是一位专业的教师和题目分析专家。请分析以下学生提交的练习题内容。\n\n" +
                contentBuilder.toString() +
                "请完成以下任务：\n" +
                "1. 识别并拆分出每一道独立的题目\n" +
                "2. 对每道题进行纠错（检查题目表述是否有误、选项是否有矛盾、是否存在笔误等）\n" +
                "3. 给出每道题的正确答案\n" +
                "4. 提供详细的解题解析\n" +
                "5. 归纳每道题涉及的知识点\n\n" +
                "请严格按照以下JSON数组格式返回，不要包含任何其他文字：\n" +
                "[{\"questionNumber\":1,\"originalText\":\"题目原文\",\"correctedText\":\"修正后的题目（如果无错误则与原文相同）\"," +
                "\"type\":\"题型（SINGLE_CHOICE/MULTI_CHOICE/TRUE_FALSE/SHORT_ANSWER）\"," +
                "\"hasError\":true或false,\"errorDescription\":\"错误描述（如果没有错误则为null）\"," +
                "\"answer\":\"正确答案\",\"analysis\":\"详细解析\",\"knowledgePoints\":[\"知识点1\",\"知识点2\"]}]";

        String aiResponse = callOpenAI(prompt);

        Map<String, Object> result = new HashMap<>();
        result.put("results", aiResponse);
        result.put("ocrRegions", ocrRegions);
        result.put("hasImage", imageBase64 != null && !imageBase64.isEmpty());
        return result;
    }

    @Override
    public String gradeShortAnswer(String question, String standardAnswer, String userAnswer) {
        String prompt = String.format(
                "你是一位严格的阅卷老师。请根据以下信息评分并逐步骤分析：\n" +
                "题目：%s\n" +
                "标准答案：%s\n" +
                "学生答案：%s\n\n" +
                "请严格按照以下JSON格式返回，不要包含任何其他文字：\n" +
                "{\"score\":85,\"steps\":[{\"step\":1,\"content\":\"学生回答的第一个要点\",\"isCorrect\":true,\"comment\":\"正确\"}," +
                "{\"step\":2,\"content\":\"学生回答的第二个要点\",\"isCorrect\":false,\"comment\":\"此处有误，正确应为...\"}],\"summary\":\"总体评价\"}",
                question, standardAnswer, userAnswer
        );

        return callOpenAI(prompt);
    }

    @Override
    public String analyzeWrongAnswer(String question, String options, String correctAnswer, String userAnswer) {
        String prompt = String.format(
                "你是一位专业的教师。一位学生在选择题中答错了，请分析错误原因。\n" +
                "题目：%s\n" +
                "选项：%s\n" +
                "正确答案：%s\n" +
                "学生选择的答案：%s\n\n" +
                "请分析学生可能的错误思路，并解释为什么正确答案是对的。" +
                "请严格按照以下JSON格式返回，不要包含任何其他文字：\n" +
                "{\"wrongOptions\":[{\"label\":\"B\",\"reason\":\"选择B的可能原因分析\"}]," +
                "\"correctExplanation\":\"正确答案的详细解释\"," +
                "\"knowledgePoint\":\"涉及的知识点\"}",
                question, options, correctAnswer, userAnswer
        );

        return callOpenAI(prompt);
    }

    @Override
    public Map<String, Object> gradeQuestion(AiGradeDTO dto) {
        Map<String, Object> result = new HashMap<>();
        String type = dto.getType();

        if ("SHORT_ANSWER".equals(type)) {
            // Short answer: AI step-by-step grading
            String aiResponse = gradeShortAnswer(dto.getQuestion(), dto.getStandardAnswer(), dto.getUserAnswer());
            try {
                String jsonStr = cleanJsonString(aiResponse);
                JSONObject aiResult = JSON.parseObject(jsonStr);
                int scorePct = aiResult.getIntValue("score");
                result.put("score", scorePct);
                result.put("isCorrect", scorePct >= 60);
                result.put("steps", aiResult.getJSONArray("steps"));
                result.put("summary", aiResult.getString("summary"));
            } catch (Exception e) {
                result.put("score", 0);
                result.put("isCorrect", false);
                result.put("summary", "AI评分解析失败: " + e.getMessage());
            }
        } else {
            // Choice / True-False: exact match + AI analysis
            boolean correct = isAnswerMatch(dto.getStandardAnswer(), dto.getUserAnswer(), type);
            result.put("isCorrect", correct);
            result.put("score", correct ? 100 : 0);

            // Always provide AI explanation
            try {
                String aiResponse;
                if (correct) {
                    aiResponse = analyzeCorrectAnswer(dto.getQuestion(), dto.getOptionsJson(), dto.getStandardAnswer());
                } else {
                    aiResponse = analyzeWrongAnswer(dto.getQuestion(), dto.getOptionsJson(), dto.getStandardAnswer(), dto.getUserAnswer());
                }
                String jsonStr = cleanJsonString(aiResponse);
                result.put("aiDetail", JSON.parseObject(jsonStr));
            } catch (Exception e) {
                result.put("aiDetail", null);
            }
        }
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> gradeFromImage(AiImageGradeDTO dto) {
        // Step 1: OCR recognize text from image
        Map<String, Object> ocrResult = recognizeImage(dto.getImageBase64());
        String ocrText = (String) ocrResult.get("text");
        List<Map<String, Object>> ocrRegions = (List<Map<String, Object>>) ocrResult.get("regions");

        if (ocrText == null || ocrText.trim().isEmpty()) {
            throw new RuntimeException("未能从图片中识别到文字内容");
        }

        // Step 2: AI parse questions + grade in one call
        String subject = dto.getSubject() != null ? dto.getSubject() : "通用";
        String prompt = String.format(
                "你是一位严格的阅卷老师。以下是从学生作业图片中通过OCR识别出的文字内容，可能包含多道题目。\n\n" +
                "科目：%s\n" +
                "OCR识别内容：\n%s\n\n" +
                "请完成以下任务：\n" +
                "1. 从OCR文字中识别并拆分出每一道独立的题目\n" +
                "2. 识别学生的作答内容\n" +
                "3. 判断每道题的题型（SINGLE_CHOICE/MULTI_CHOICE/TRUE_FALSE/SHORT_ANSWER）\n" +
                "4. 给出每道题的正确答案\n" +
                "5. 根据正确答案对学生的作答进行评分（0-100分）\n" +
                "6. 对简答题提供逐步骤分析\n\n" +
                "请严格按照以下JSON数组格式返回，不要包含任何其他文字：\n" +
                "[{\"questionNumber\":1,\"originalText\":\"该题在OCR原文中的对应文字（用于定位）\"," +
                "\"question\":\"题目内容\",\"type\":\"SINGLE_CHOICE或MULTI_CHOICE或TRUE_FALSE或SHORT_ANSWER\"," +
                "\"options\":\"选项内容（选择题）或null\",\"correctAnswer\":\"正确答案\"," +
                "\"studentAnswer\":\"学生作答内容\",\"score\":85,\"isCorrect\":true," +
                "\"steps\":[{\"step\":1,\"content\":\"要点\",\"isCorrect\":true,\"comment\":\"评语\"}]," +
                "\"analysis\":\"详细解析或点评\"}]",
                subject, ocrText
        );

        String aiResponse = callOpenAI(prompt);

        // Step 3: Parse AI response
        List<Map<String, Object>> results = new ArrayList<>();
        try {
            String jsonStr = aiResponse.trim();
            if (jsonStr.startsWith("```")) {
                jsonStr = jsonStr.replaceAll("```json?", "").replaceAll("```", "").trim();
            }
            int start = jsonStr.indexOf('[');
            int end = jsonStr.lastIndexOf(']');
            if (start >= 0 && end > start) {
                jsonStr = jsonStr.substring(start, end + 1);
            }
            JSONArray arr = JSON.parseArray(jsonStr);
            for (int i = 0; i < arr.size(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                Map<String, Object> item = new HashMap<>();
                item.put("questionNumber", obj.getIntValue("questionNumber"));
                item.put("originalText", obj.getString("originalText"));
                item.put("question", obj.getString("question"));
                item.put("type", obj.getString("type"));
                item.put("options", obj.getString("options"));
                item.put("correctAnswer", obj.getString("correctAnswer"));
                item.put("studentAnswer", obj.getString("studentAnswer"));
                item.put("score", obj.getIntValue("score"));
                item.put("isCorrect", obj.getBooleanValue("isCorrect"));
                item.put("steps", obj.getJSONArray("steps"));
                item.put("analysis", obj.getString("analysis"));
                results.add(item);
            }
        } catch (Exception e) {
            throw new RuntimeException("AI评分结果解析失败: " + e.getMessage());
        }

        // Return both grading results and OCR regions for image marking
        Map<String, Object> response = new HashMap<>();
        response.put("results", results);
        response.put("ocrRegions", ocrRegions);
        return response;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> validateGeneratedQuestions(String rawQuestionsJson, AiGenerateDTO dto) {
        String prompt = String.format(
                "你是一位严格的题目质量审查专家。请对以下AI生成的题目进行质量审查，检查正确性、完整性和质量。\n\n" +
                "科目：%s，题型：%s，难度：%s\n" +
                "生成的题目JSON：\n%s\n\n" +
                "请逐题检查以下内容：\n" +
                "1. 答案逻辑是否正确\n" +
                "2. 选择题选项是否互斥、正确选项是否准确匹配\n" +
                "3. 判断题表述是否没有歧义\n" +
                "4. 简答题答案是否完备\n" +
                "5. 题目解析是否准确、有帮助\n" +
                "6. 是否存在事实性错误\n\n" +
                "请严格按照以下JSON数组格式返回，不要包含任何其他文字：\n" +
                "[{\"questionIndex\":0,\"isValid\":true,\"qualityScore\":85,\"issues\":[]," +
                "\"correction\":null,\"correctedAnswer\":null," +
                "\"suggestion\":\"改进建议（如果有问题）\"}]",
                dto.getSubject(), getTypeName(dto.getType()),
                getDifficultyName(dto.getDifficulty()), rawQuestionsJson
        );

        String response = callOpenAI(prompt);
        List<Map<String, Object>> results = new ArrayList<>();

        try {
            String jsonStr = response.trim();
            if (jsonStr.startsWith("```")) {
                jsonStr = jsonStr.replaceAll("```json?", "").replaceAll("```", "").trim();
            }
            int start = jsonStr.indexOf('[');
            int end = jsonStr.lastIndexOf(']');
            if (start >= 0 && end > start) {
                jsonStr = jsonStr.substring(start, end + 1);
            }
            JSONArray arr = JSON.parseArray(jsonStr);
            for (int i = 0; i < arr.size(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                Map<String, Object> item = new HashMap<>();
                item.put("questionIndex", obj.getIntValue("questionIndex"));
                item.put("isValid", obj.getBooleanValue("isValid"));
                item.put("qualityScore", obj.getIntValue("qualityScore"));
                item.put("issues", obj.getJSONArray("issues"));
                item.put("correction", obj.getString("correction"));
                item.put("correctedAnswer", obj.getString("correctedAnswer"));
                item.put("suggestion", obj.getString("suggestion"));
                results.add(item);
            }
        } catch (Exception e) {
            Map<String, Object> fallback = new HashMap<>();
            fallback.put("isValid", true);
            fallback.put("qualityScore", 100);
            fallback.put("issues", new ArrayList<>());
            fallback.put("suggestion", "自检暂不可用，请人工审核题目");
            results.add(fallback);
        }
        return results;
    }

    private String cleanJsonString(String raw) {
        String jsonStr = raw.trim();
        if (jsonStr.startsWith("```")) {
            jsonStr = jsonStr.replaceAll("```json?", "").replaceAll("```", "").trim();
        }
        int start = jsonStr.indexOf('{');
        int end = jsonStr.lastIndexOf('}');
        if (start >= 0 && end > start) {
            jsonStr = jsonStr.substring(start, end + 1);
        }
        return jsonStr;
    }

    private boolean isAnswerMatch(String standardAnswer, String userAnswer, String type) {
        if (userAnswer == null || userAnswer.trim().isEmpty()) return false;
        String correct = standardAnswer.trim().replaceAll("\\s+", "").toUpperCase();
        String user = userAnswer.trim().replaceAll("\\s+", "").toUpperCase();
        if ("MULTI_CHOICE".equals(type)) {
            Set<String> correctSet = new java.util.TreeSet<>(java.util.Arrays.asList(correct.split(",")));
            Set<String> userSet = new java.util.TreeSet<>(java.util.Arrays.asList(user.split(",")));
            return correctSet.equals(userSet);
        }
        return correct.equals(user);
    }

    private String analyzeCorrectAnswer(String question, String options, String correctAnswer) {
        String prompt = String.format(
                "你是一位专业的教师。一位学生在选择题中答对了，请给出简要解析。\n" +
                "题目：%s\n" +
                "选项：%s\n" +
                "正确答案：%s\n\n" +
                "请解释为什么这个答案是正确的，并说明涉及的知识点。" +
                "请严格按照以下JSON格式返回，不要包含任何其他文字：\n" +
                "{\"correctExplanation\":\"正确答案的解释\",\"knowledgePoint\":\"涉及的知识点\"}",
                question, options, correctAnswer
        );
        return callOpenAI(prompt);
    }

    /**
     * Use Aliyun Market OCR to recognize text from image, returning both text and coordinates
     */
    private Map<String, Object> recognizeImage(String imageBase64) {
        // Remove data URI prefix if present
        String base64Data = imageBase64;
        if (base64Data.startsWith("data:")) {
            base64Data = base64Data.substring(base64Data.indexOf(",") + 1);
        }

        JSONObject reqBody = new JSONObject();
        reqBody.put("image", base64Data);

        WebClient ocrClient = WebClient.builder()
                .baseUrl("https://tysbgpu.market.alicloudapi.com")
                .defaultHeader("Authorization", "APPCODE " + ocrAppCode)
                .defaultHeader("Content-Type", "application/json; charset=UTF-8")
                .build();

        try {
            String responseBody = ocrClient.post()
                    .uri("/api/predict/ocr_general")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(reqBody.toJSONString())
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError(),
                            response -> response.bodyToMono(String.class)
                                    .flatMap(errBody -> Mono.error(new RuntimeException(
                                            "OCR API返回错误: " + errBody))))
                    .onStatus(status -> status.is5xxServerError(),
                            response -> response.bodyToMono(String.class)
                                    .flatMap(errBody -> Mono.error(new RuntimeException(
                                            "OCR服务器错误: " + errBody))))
                    .bodyToMono(String.class)
                    .block(Duration.ofSeconds(30));

            JSONObject json = JSON.parseObject(responseBody);

            // Check for error
            if (json.containsKey("error_code") || json.containsKey("code")) {
                throw new RuntimeException("OCR识别错误: " + responseBody);
            }

            Map<String, Object> result = new HashMap<>();
            List<Map<String, Object>> regions = new ArrayList<>();

            // Format 1: { "result": [{ "word": "...", "location": {...} }] }
            JSONArray resultArr = json.getJSONArray("result");
            if (resultArr != null && !resultArr.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < resultArr.size(); i++) {
                    if (i > 0) sb.append("\n");
                    Object item = resultArr.get(i);
                    if (item instanceof JSONObject) {
                        JSONObject obj = (JSONObject) item;
                        String word = obj.getString("word");
                        if (word != null) {
                            sb.append(word);
                            Map<String, Object> region = new HashMap<>();
                            region.put("word", word);
                            JSONObject loc = obj.getJSONObject("location");
                            if (loc != null) {
                                region.put("left", loc.getIntValue("left"));
                                region.put("top", loc.getIntValue("top"));
                                region.put("width", loc.getIntValue("width"));
                                region.put("height", loc.getIntValue("height"));
                            }
                            regions.add(region);
                        }
                    } else if (item instanceof String) {
                        sb.append(item);
                    }
                }
                result.put("text", sb.toString());
                result.put("regions", regions);
                return result;
            }

            // Format 2: { "result": { "text": "..." } }
            JSONObject resultObj = json.getJSONObject("result");
            if (resultObj != null && resultObj.containsKey("text")) {
                result.put("text", resultObj.getString("text"));
                result.put("regions", regions);
                return result;
            }

            // Format 3: { "content": "..." }
            if (json.containsKey("content")) {
                result.put("text", json.getString("content"));
                result.put("regions", regions);
                return result;
            }

            result.put("text", responseBody);
            result.put("regions", regions);
            return result;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("调用OCR服务失败: " + e.getMessage());
        }
    }

    private String callOpenAI(String prompt) {
        Map<String, Object> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);

        Map<String, Object> body = new HashMap<>();
        body.put("model", model);
        body.put("messages", new Object[]{message});
        body.put("temperature", 0.7);
        body.put("max_tokens", 4000);

        try {
            Mono<String> result = webClient.post()
                    .uri("/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(JSON.toJSONString(body))
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError(),
                            response -> response.bodyToMono(String.class)
                                    .flatMap(errBody -> Mono.error(new RuntimeException(
                                            "AI API返回4xx错误: " + errBody))))
                    .onStatus(status -> status.is5xxServerError(),
                            response -> response.bodyToMono(String.class)
                                    .flatMap(errBody -> Mono.error(new RuntimeException(
                                            "AI API返回5xx错误: " + errBody))))
                    .bodyToMono(String.class);

            String responseBody = result.block(Duration.ofSeconds(60));
            return extractContent(responseBody);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("调用AI服务失败: " + e.getMessage());
        }
    }

    private String extractContent(String responseBody) {
        JSONObject json = JSON.parseObject(responseBody);
        JSONArray choices = json.getJSONArray("choices");
        if (choices != null && !choices.isEmpty()) {
            return choices.getJSONObject(0).getJSONObject("message").getString("content");
        }
        return "";
    }

    private List<Question> parseQuestions(String response, AiGenerateDTO dto, Long userId) {
        List<Question> questions = new ArrayList<>();
        try {
            String jsonStr = response.trim();
            if (jsonStr.startsWith("```")) {
                jsonStr = jsonStr.replaceAll("```json?", "").replaceAll("```", "").trim();
            }
            int start = jsonStr.indexOf('[');
            int end = jsonStr.lastIndexOf(']');
            if (start >= 0 && end > start) {
                jsonStr = jsonStr.substring(start, end + 1);
            }

            JSONArray arr = JSON.parseArray(jsonStr);
            for (int i = 0; i < arr.size(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                String content = obj.getString("content");
                String answer = obj.getString("answer");
                if (content == null || content.trim().isEmpty()
                        || answer == null || answer.trim().isEmpty()) {
                    continue;
                }
                Question q = new Question();
                q.setType(dto.getType());
                q.setSubject(dto.getSubject());
                q.setDifficulty(dto.getDifficulty());
                q.setContent(content);
                q.setOptionsJson(obj.getString("optionsJson"));
                q.setAnswer(answer);
                q.setAnalysis(obj.getString("analysis"));
                q.setCreatedBy(userId);
                questions.add(q);
            }
        } catch (Exception e) {
            throw new RuntimeException("解析AI返回结果失败: " + e.getMessage());
        }
        return questions;
    }

    private String getTypeName(String type) {
        switch (type) {
            case "SINGLE_CHOICE": return "单选题";
            case "MULTI_CHOICE": return "多选题";
            case "TRUE_FALSE": return "判断题";
            case "SHORT_ANSWER": return "简答题";
            default: return "题目";
        }
    }

    private String getDifficultyName(int difficulty) {
        switch (difficulty) {
            case 1: return "简单";
            case 2: return "中等";
            case 3: return "困难";
            default: return "中等";
        }
    }
}
