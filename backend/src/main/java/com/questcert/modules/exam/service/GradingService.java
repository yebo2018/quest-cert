package com.questcert.modules.exam.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.questcert.common.exception.BusinessException;
import com.questcert.common.result.ResultCode;
import com.questcert.modules.exam.entity.ExamAnswer;
import com.questcert.modules.exam.entity.ExamExam;
import com.questcert.modules.exam.entity.ExamRecord;
import com.questcert.modules.exam.mapper.ExamAnswerMapper;
import com.questcert.modules.exam.mapper.ExamExamMapper;
import com.questcert.modules.exam.mapper.ExamRecordMapper;
import com.questcert.modules.system.entity.SysUser;
import com.questcert.modules.system.mapper.SysUserMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GradingService {

    private final ExamRecordMapper recordMapper;
    private final ExamAnswerMapper answerMapper;
    private final ExamExamMapper examMapper;
    private final SysUserMapper userMapper;

    public List<GradingRecordItem> getPendingRecords(Long examId) {
        List<ExamRecord> records = recordMapper.selectList(new LambdaQueryWrapper<ExamRecord>()
                .eq(ExamRecord::getExamId, examId).eq(ExamRecord::getStatus, 1));

        List<Long> userIds = records.stream().map(ExamRecord::getUserId).distinct().toList();
        Map<Long, String> userNames = userIds.isEmpty() ? Map.of() :
                userMapper.selectBatchIds(userIds).stream().collect(Collectors.toMap(SysUser::getId, u -> u.getNickname() != null ? u.getNickname() : u.getUsername()));

        return records.stream().map(r -> {
            GradingRecordItem item = new GradingRecordItem();
            item.setRecordId(r.getId());
            item.setUserId(r.getUserId());
            item.setUsername(userNames.getOrDefault(r.getUserId(), ""));
            item.setObjectiveScore(r.getObjectiveScore());
            item.setSubmitTime(r.getSubmitTime() != null ? r.getSubmitTime().toString() : "");
            return item;
        }).toList();
    }

    @Transactional
    public void gradeRecord(Long recordId, List<GradeItem> grades) {
        ExamRecord record = recordMapper.selectById(recordId);
        if (record == null) throw new BusinessException(ResultCode.NOT_FOUND);

        int subjectiveScore = 0;
        for (GradeItem g : grades) {
            ExamAnswer answer = answerMapper.selectOne(new LambdaQueryWrapper<ExamAnswer>()
                    .eq(ExamAnswer::getRecordId, recordId).eq(ExamAnswer::getQuestionId, g.getQuestionId()));
            if (answer != null) {
                answer.setScore(g.getScore());
                answer.setIsCorrect(g.getScore() > 0 ? 1 : 0);
                answerMapper.updateById(answer);
                subjectiveScore += g.getScore();
            }
        }

        record.setSubjectiveScore(subjectiveScore);
        record.setTotalScore(record.getObjectiveScore() + subjectiveScore);
        record.setStatus(2);
        recordMapper.updateById(record);
    }

    @Data
    public static class GradingRecordItem {
        private Long recordId;
        private Long userId;
        private String username;
        private Integer objectiveScore;
        private String submitTime;
    }

    @Data
    public static class GradeItem {
        private Long questionId;
        private Integer score;
    }
}
