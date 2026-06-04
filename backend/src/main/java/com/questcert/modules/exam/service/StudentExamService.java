package com.questcert.modules.exam.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.questcert.config.security.SecurityUtils;
import com.questcert.modules.exam.entity.ExamAnswer;
import com.questcert.modules.exam.entity.ExamExam;
import com.questcert.modules.exam.entity.ExamRecord;
import com.questcert.modules.exam.mapper.ExamAnswerMapper;
import com.questcert.modules.exam.mapper.ExamExamMapper;
import com.questcert.modules.exam.mapper.ExamRecordMapper;
import com.questcert.modules.question.entity.ExamQuestion;
import com.questcert.modules.question.entity.ExamQuestionOption;
import com.questcert.modules.question.mapper.ExamQuestionMapper;
import com.questcert.modules.question.mapper.ExamQuestionOptionMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentExamService {

    private final ExamRecordMapper recordMapper;
    private final ExamExamMapper examMapper;
    private final ExamAnswerMapper answerMapper;
    private final ExamQuestionMapper questionMapper;
    private final ExamQuestionOptionMapper optionMapper;

    public List<MyRecordItem> getMyRecords() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<ExamRecord> records = recordMapper.selectList(new LambdaQueryWrapper<ExamRecord>()
                .eq(ExamRecord::getUserId, userId).orderByDesc(ExamRecord::getCreateTime));

        List<Long> examIds = records.stream().map(ExamRecord::getExamId).distinct().toList();
        Map<Long, String> examNames = examIds.isEmpty() ? Map.of() :
                examMapper.selectBatchIds(examIds).stream().collect(Collectors.toMap(ExamExam::getId, ExamExam::getTitle));

        return records.stream().map(r -> {
            MyRecordItem item = new MyRecordItem();
            item.setRecordId(r.getId());
            item.setExamTitle(examNames.getOrDefault(r.getExamId(), ""));
            item.setTotalScore(r.getTotalScore());
            item.setStatus(r.getStatus());
            item.setSubmitTime(r.getSubmitTime());
            return item;
        }).toList();
    }

    public List<WrongQuestionItem> getWrongQuestions() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<ExamRecord> records = recordMapper.selectList(new LambdaQueryWrapper<ExamRecord>()
                .eq(ExamRecord::getUserId, userId));
        List<Long> recordIds = records.stream().map(ExamRecord::getId).toList();

        if (recordIds.isEmpty()) return List.of();

        List<ExamAnswer> wrongAnswers = answerMapper.selectList(new LambdaQueryWrapper<ExamAnswer>()
                .in(ExamAnswer::getRecordId, recordIds).eq(ExamAnswer::getIsCorrect, 0));

        List<Long> qIds = wrongAnswers.stream().map(ExamAnswer::getQuestionId).distinct().toList();
        if (qIds.isEmpty()) return List.of();

        Map<Long, ExamQuestion> qMap = questionMapper.selectBatchIds(qIds).stream()
                .collect(Collectors.toMap(ExamQuestion::getId, q -> q));
        List<ExamQuestionOption> allOpts = optionMapper.selectList(
                new LambdaQueryWrapper<ExamQuestionOption>().in(ExamQuestionOption::getQuestionId, qIds));
        Map<Long, List<ExamQuestionOption>> optMap = allOpts.stream()
                .collect(Collectors.groupingBy(ExamQuestionOption::getQuestionId));

        // 去重，每题只显示一次（最近一次错误）
        Map<Long, ExamAnswer> latestWrong = wrongAnswers.stream()
                .collect(Collectors.toMap(ExamAnswer::getQuestionId, a -> a, (a, b) -> a));

        return latestWrong.values().stream().map(a -> {
            WrongQuestionItem item = new WrongQuestionItem();
            item.setQuestionId(a.getQuestionId());
            ExamQuestion q = qMap.get(a.getQuestionId());
            if (q != null) {
                item.setContent(q.getContent());
                item.setQuestionType(q.getQuestionType());
                item.setCorrectAnswer(q.getAnswer());
                item.setAnalysis(q.getAnalysis());
                item.setOptions(optMap.getOrDefault(q.getId(), List.of()).stream().map(o -> {
                    OptionItem oi = new OptionItem();
                    oi.setOptionLabel(o.getOptionLabel());
                    oi.setOptionContent(o.getOptionContent());
                    return oi;
                }).toList());
            }
            item.setStudentAnswer(a.getAnswer());
            return item;
        }).toList();
    }

    @Data
    public static class MyRecordItem {
        private Long recordId;
        private String examTitle;
        private Integer totalScore;
        private Integer status;
        private LocalDateTime submitTime;
    }

    @Data
    public static class WrongQuestionItem {
        private Long questionId;
        private String content;
        private Integer questionType;
        private String studentAnswer;
        private String correctAnswer;
        private String analysis;
        private List<OptionItem> options;
    }

    @Data
    public static class OptionItem {
        private String optionLabel;
        private String optionContent;
    }
}
