package com.questcert.modules.question.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.questcert.config.security.SecurityUtils;
import com.questcert.modules.question.entity.ExamCategory;
import com.questcert.modules.question.entity.ExamQuestion;
import com.questcert.modules.question.entity.ExamQuestionOption;
import com.questcert.modules.question.mapper.ExamCategoryMapper;
import com.questcert.modules.question.mapper.ExamQuestionMapper;
import com.questcert.modules.question.mapper.ExamQuestionOptionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionExcelService {

    private final ExamQuestionMapper questionMapper;
    private final ExamQuestionOptionMapper optionMapper;
    private final ExamCategoryMapper categoryMapper;

    private static final String[] HEADERS = {"科目", "题型", "难度", "题干", "选项A", "选项B", "选项C", "选项D", "选项E", "选项F", "答案", "解析"};
    private static final Map<String, Integer> TYPE_MAP = Map.of("单选", 1, "多选", 2, "判断", 3, "填空", 4, "简答", 5);
    private static final Map<Integer, String> TYPE_NAME = Map.of(1, "单选", 2, "多选", 3, "判断", 4, "填空", 5, "简答");
    private static final Map<String, Integer> DIFF_MAP = Map.of("简单", 1, "中等", 2, "困难", 3);
    private static final Map<Integer, String> DIFF_NAME = Map.of(1, "简单", 2, "中等", 3, "困难");

    public byte[] generateTemplate() throws IOException {
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("题目模板");
            Row header = sheet.createRow(0);
            for (int i = 0; i < HEADERS.length; i++) {
                header.createCell(i).setCellValue(HEADERS[i]);
            }
            // 示例行
            Row example = sheet.createRow(1);
            example.createCell(0).setCellValue("计算机基础");
            example.createCell(1).setCellValue("单选");
            example.createCell(2).setCellValue("简单");
            example.createCell(3).setCellValue("CPU的中文名称是？");
            example.createCell(4).setCellValue("中央处理器");
            example.createCell(5).setCellValue("内存");
            example.createCell(6).setCellValue("硬盘");
            example.createCell(7).setCellValue("显卡");
            example.createCell(10).setCellValue("A");
            example.createCell(11).setCellValue("CPU即中央处理器");

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            wb.write(out);
            return out.toByteArray();
        }
    }

    @Transactional
    public Map<String, Object> importQuestions(MultipartFile file) throws IOException {
        int success = 0;
        List<String> errors = new ArrayList<>();

        // 预加载分类缓存
        List<ExamCategory> categories = categoryMapper.selectList(new LambdaQueryWrapper<>());
        Map<String, Long> categoryNameToId = new HashMap<>();
        categories.forEach(c -> categoryNameToId.put(c.getName(), c.getId()));

        try (Workbook wb = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = wb.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                try {
                    String categoryName = getCellString(row, 0);
                    String typeName = getCellString(row, 1);
                    String diffName = getCellString(row, 2);
                    String content = getCellString(row, 3);
                    String answer = getCellString(row, 10);

                    if (content.isBlank() || answer.isBlank()) {
                        errors.add("第" + (i + 1) + "行：题干或答案为空");
                        continue;
                    }

                    Integer type = TYPE_MAP.get(typeName);
                    if (type == null) { errors.add("第" + (i + 1) + "行：题型无效"); continue; }

                    Integer diff = DIFF_MAP.getOrDefault(diffName, 1);
                    Long categoryId = categoryNameToId.get(categoryName);
                    if (categoryId == null) {
                        // 自动创建分类
                        ExamCategory cat = new ExamCategory();
                        cat.setName(categoryName);
                        cat.setParentId(0L);
                        cat.setSort(0);
                        cat.setStatus(1);
                        categoryMapper.insert(cat);
                        categoryId = cat.getId();
                        categoryNameToId.put(categoryName, categoryId);
                    }

                    ExamQuestion q = new ExamQuestion();
                    q.setCategoryId(categoryId);
                    q.setQuestionType(type);
                    q.setDifficulty(diff);
                    q.setContent(content);
                    q.setAnswer(answer);
                    q.setAnalysis(getCellString(row, 11));
                    q.setStatus(1);
                    q.setCreateBy(SecurityUtils.getCurrentUserId());
                    questionMapper.insert(q);

                    // 选择题选项
                    if (type == 1 || type == 2) {
                        String[] labels = {"A", "B", "C", "D", "E", "F"};
                        for (int j = 0; j < 6; j++) {
                            String optContent = getCellString(row, 4 + j);
                            if (!optContent.isBlank()) {
                                ExamQuestionOption opt = new ExamQuestionOption();
                                opt.setQuestionId(q.getId());
                                opt.setOptionLabel(labels[j]);
                                opt.setOptionContent(optContent);
                                opt.setSort(j);
                                optionMapper.insert(opt);
                            }
                        }
                    }
                    success++;
                } catch (Exception e) {
                    errors.add("第" + (i + 1) + "行：" + e.getMessage());
                }
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("errors", errors);
        return result;
    }

    public byte[] exportQuestions(Long categoryId, Integer questionType, Integer difficulty) throws IOException {
        LambdaQueryWrapper<ExamQuestion> wrapper = new LambdaQueryWrapper<>();
        if (categoryId != null) wrapper.eq(ExamQuestion::getCategoryId, categoryId);
        if (questionType != null) wrapper.eq(ExamQuestion::getQuestionType, questionType);
        if (difficulty != null) wrapper.eq(ExamQuestion::getDifficulty, difficulty);
        wrapper.eq(ExamQuestion::getStatus, 1);

        List<ExamQuestion> questions = questionMapper.selectList(wrapper);
        Map<Long, String> categoryNames = new HashMap<>();
        categoryMapper.selectList(new LambdaQueryWrapper<>()).forEach(c -> categoryNames.put(c.getId(), c.getName()));

        Map<Long, List<ExamQuestionOption>> optionMap = new HashMap<>();
        if (!questions.isEmpty()) {
            List<Long> qIds = questions.stream().map(ExamQuestion::getId).toList();
            optionMapper.selectList(new LambdaQueryWrapper<ExamQuestionOption>().in(ExamQuestionOption::getQuestionId, qIds))
                    .forEach(o -> optionMap.computeIfAbsent(o.getQuestionId(), k -> new ArrayList<>()).add(o));
        }

        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("题目导出");
            Row header = sheet.createRow(0);
            for (int i = 0; i < HEADERS.length; i++) header.createCell(i).setCellValue(HEADERS[i]);

            int rowIdx = 1;
            for (ExamQuestion q : questions) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(categoryNames.getOrDefault(q.getCategoryId(), ""));
                row.createCell(1).setCellValue(TYPE_NAME.getOrDefault(q.getQuestionType(), ""));
                row.createCell(2).setCellValue(DIFF_NAME.getOrDefault(q.getDifficulty(), ""));
                row.createCell(3).setCellValue(q.getContent());

                List<ExamQuestionOption> opts = optionMap.getOrDefault(q.getId(), List.of());
                for (ExamQuestionOption opt : opts) {
                    int col = switch (opt.getOptionLabel()) {
                        case "A" -> 4; case "B" -> 5; case "C" -> 6; case "D" -> 7; case "E" -> 8; case "F" -> 9;
                        default -> -1;
                    };
                    if (col >= 0) row.createCell(col).setCellValue(opt.getOptionContent());
                }
                row.createCell(10).setCellValue(q.getAnswer());
                row.createCell(11).setCellValue(q.getAnalysis() != null ? q.getAnalysis() : "");
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            wb.write(out);
            return out.toByteArray();
        }
    }

    private String getCellString(Row row, int col) {
        Cell cell = row.getCell(col);
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> String.valueOf((int) cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default -> "";
        };
    }
}
