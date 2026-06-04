package com.questcert.modules.exam.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.questcert.modules.exam.entity.ExamAnswer;
import com.questcert.modules.exam.entity.ExamExam;
import com.questcert.modules.exam.entity.ExamRecord;
import com.questcert.modules.exam.mapper.ExamAnswerMapper;
import com.questcert.modules.exam.mapper.ExamExamMapper;
import com.questcert.modules.exam.mapper.ExamRecordMapper;
import com.questcert.modules.paper.entity.ExamPaperQuestion;
import com.questcert.modules.paper.mapper.ExamPaperQuestionMapper;
import com.questcert.modules.question.entity.ExamQuestion;
import com.questcert.modules.question.mapper.ExamQuestionMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final ExamExamMapper examMapper;
    private final ExamRecordMapper recordMapper;
    private final ExamAnswerMapper answerMapper;
    private final ExamPaperQuestionMapper paperQuestionMapper;
    private final ExamQuestionMapper questionMapper;

    public ExamStatisticsVO getStatistics(Long examId) {
        ExamExam exam = examMapper.selectById(examId);
        List<ExamRecord> records = recordMapper.selectList(new LambdaQueryWrapper<ExamRecord>()
                .eq(ExamRecord::getExamId, examId).in(ExamRecord::getStatus, List.of(1, 2)));

        ExamStatisticsVO vo = new ExamStatisticsVO();
        vo.setExamTitle(exam.getTitle());
        vo.setTotalParticipants(records.size());

        if (records.isEmpty()) {
            vo.setAvgScore(0.0); vo.setMaxScore(0); vo.setMinScore(0); vo.setPassRate(0.0);
            vo.setQuestionStats(List.of());
            return vo;
        }

        List<Integer> scores = records.stream().map(ExamRecord::getTotalScore).toList();
        vo.setAvgScore(scores.stream().mapToInt(i -> i).average().orElse(0));
        vo.setMaxScore(Collections.max(scores));
        vo.setMinScore(Collections.min(scores));

        // 及格率 (总分的60%)
        List<ExamPaperQuestion> pqs = paperQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamPaperQuestion>().eq(ExamPaperQuestion::getPaperId, exam.getPaperId()));
        int paperTotal = pqs.stream().mapToInt(ExamPaperQuestion::getScore).sum();
        int passLine = (int) (paperTotal * 0.6);
        long passCount = scores.stream().filter(s -> s >= passLine).count();
        vo.setPassRate(records.size() > 0 ? (double) passCount / records.size() * 100 : 0);

        // 单题正确率
        List<Long> recordIds = records.stream().map(ExamRecord::getId).toList();
        List<ExamAnswer> allAnswers = recordIds.isEmpty() ? List.of() :
                answerMapper.selectList(new LambdaQueryWrapper<ExamAnswer>().in(ExamAnswer::getRecordId, recordIds));

        Map<Long, List<ExamAnswer>> byQuestion = allAnswers.stream().collect(Collectors.groupingBy(ExamAnswer::getQuestionId));
        List<Long> qIds = pqs.stream().map(ExamPaperQuestion::getQuestionId).toList();
        Map<Long, ExamQuestion> qMap = qIds.isEmpty() ? Map.of() :
                questionMapper.selectBatchIds(qIds).stream().collect(Collectors.toMap(ExamQuestion::getId, q -> q));

        vo.setQuestionStats(pqs.stream().map(pq -> {
            QuestionStatItem item = new QuestionStatItem();
            item.setQuestionId(pq.getQuestionId());
            ExamQuestion q = qMap.get(pq.getQuestionId());
            item.setContent(q != null ? q.getContent() : "");
            List<ExamAnswer> qAnswers = byQuestion.getOrDefault(pq.getQuestionId(), List.of());
            long correct = qAnswers.stream().filter(a -> a.getIsCorrect() != null && a.getIsCorrect() == 1).count();
            item.setCorrectRate(qAnswers.size() > 0 ? (double) correct / qAnswers.size() * 100 : 0);
            return item;
        }).toList());

        return vo;
    }

    @Data
    public static class ExamStatisticsVO {
        private String examTitle;
        private Integer totalParticipants;
        private Double avgScore;
        private Integer maxScore;
        private Integer minScore;
        private Double passRate;
        private List<QuestionStatItem> questionStats;
    }

    @Data
    public static class QuestionStatItem {
        private Long questionId;
        private String content;
        private Double correctRate;
    }
}
