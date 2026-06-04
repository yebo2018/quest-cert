package com.questcert.modules.exam.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.questcert.common.exception.BusinessException;
import com.questcert.common.result.ResultCode;
import com.questcert.config.security.SecurityUtils;
import com.questcert.modules.exam.dto.SaveAnswerDTO;
import com.questcert.modules.exam.entity.ExamAnswer;
import com.questcert.modules.exam.entity.ExamExam;
import com.questcert.modules.exam.entity.ExamRecord;
import com.questcert.modules.exam.mapper.ExamAnswerMapper;
import com.questcert.modules.exam.mapper.ExamExamMapper;
import com.questcert.modules.exam.mapper.ExamRecordMapper;
import com.questcert.modules.exam.vo.ExamRecordVO;
import com.questcert.modules.exam.vo.ExamTakeVO;
import com.questcert.modules.paper.entity.ExamPaperQuestion;
import com.questcert.modules.paper.mapper.ExamPaperQuestionMapper;
import com.questcert.modules.question.entity.ExamQuestion;
import com.questcert.modules.question.entity.ExamQuestionOption;
import com.questcert.modules.question.mapper.ExamQuestionMapper;
import com.questcert.modules.question.mapper.ExamQuestionOptionMapper;
import com.questcert.modules.exam.service.ClassService;
import com.questcert.modules.payment.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExamRecordService {

    private final ExamExamMapper examMapper;
    private final ExamRecordMapper recordMapper;
    private final ExamAnswerMapper answerMapper;
    private final ExamPaperQuestionMapper paperQuestionMapper;
    private final ExamQuestionMapper questionMapper;
    private final ExamQuestionOptionMapper optionMapper;
    private final WalletService walletService;
    private final ClassService classService;

    @Transactional
    public ExamTakeVO startExam(Long examId) {
        Long userId = SecurityUtils.getCurrentUserId();
        ExamExam exam = examMapper.selectById(examId);
        if (exam == null) throw new BusinessException(ResultCode.NOT_FOUND, "考试不存在");

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(exam.getStartTime())) throw new BusinessException(ResultCode.BAD_REQUEST, "考试尚未开始");
        if (now.isAfter(exam.getEndTime())) throw new BusinessException(ResultCode.BAD_REQUEST, "考试已结束");

        // 检查已完成的考试次数（已交卷或已评分才算用掉一次机会）
        Long finishedAttempts = recordMapper.selectCount(new LambdaQueryWrapper<ExamRecord>()
                .eq(ExamRecord::getExamId, examId).eq(ExamRecord::getUserId, userId)
                .ge(ExamRecord::getStatus, 1));
        if (finishedAttempts >= exam.getMaxAttempts()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "已达到最大考试次数");
        }

        // 付费考试校验
        if (exam.getPrice() != null && exam.getPrice().compareTo(java.math.BigDecimal.ZERO) > 0) {
            if (!walletService.hasPurchased(userId, examId)) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "请先购买该考试");
            }
        }


        // 参考范围校验
        if (exam.getTargetType() != null && exam.getTargetType() > 0 && exam.getTargetIds() != null) {
            java.util.List<Long> targetIds = java.util.Arrays.stream(exam.getTargetIds().split(","))
                    .map(String::trim).filter(s -> !s.isEmpty()).map(Long::parseLong).toList();
            if (exam.getTargetType() == 1) {
                // 指定班级
                if (!classService.isUserInClasses(userId, targetIds)) {
                    throw new BusinessException(ResultCode.FORBIDDEN, "您不在该考试的参考范围内");
                }
            } else if (exam.getTargetType() == 2) {
                // 指定学员
                if (!targetIds.contains(userId)) {
                    throw new BusinessException(ResultCode.FORBIDDEN, "您不在该考试的参考范围内");
                }
            }
        }
        // 检查是否有进行中的记录
        ExamRecord ongoing = recordMapper.selectOne(new LambdaQueryWrapper<ExamRecord>()
                .eq(ExamRecord::getExamId, examId).eq(ExamRecord::getUserId, userId).eq(ExamRecord::getStatus, 0));
        if (ongoing != null) {
            return buildTakeVO(ongoing, exam);
        }

        // 创建新记录
        ExamRecord record = new ExamRecord();
        record.setExamId(examId);
        record.setUserId(userId);
        record.setStartTime(now);
        record.setStatus(0);
        record.setObjectiveScore(0);
        record.setSubjectiveScore(0);
        record.setTotalScore(0);
        recordMapper.insert(record);

        return buildTakeVO(record, exam);
    }

    public void saveAnswer(Long recordId, SaveAnswerDTO dto) {
        ExamRecord record = recordMapper.selectById(recordId);
        if (record == null || record.getStatus() != 0) throw new BusinessException(ResultCode.BAD_REQUEST, "考试已结束");
        if (!record.getUserId().equals(SecurityUtils.getCurrentUserId())) throw new BusinessException(ResultCode.FORBIDDEN);

        ExamAnswer existing = answerMapper.selectOne(new LambdaQueryWrapper<ExamAnswer>()
                .eq(ExamAnswer::getRecordId, recordId).eq(ExamAnswer::getQuestionId, dto.getQuestionId()));

        if (existing != null) {
            existing.setAnswer(dto.getAnswer());
            answerMapper.updateById(existing);
        } else {
            ExamAnswer answer = new ExamAnswer();
            answer.setRecordId(recordId);
            answer.setQuestionId(dto.getQuestionId());
            answer.setAnswer(dto.getAnswer());
            answer.setScore(0);
            answerMapper.insert(answer);
        }
    }

    @Transactional

    public java.util.Map<String, Object> recordScreenSwitch(Long recordId) {
        ExamRecord record = recordMapper.selectById(recordId);
        if (record == null || record.getStatus() != 0) return java.util.Map.of("switchCount", 0, "forceSubmit", false);

        ExamExam exam = examMapper.selectById(record.getExamId());
        record.setSwitchCount((record.getSwitchCount() != null ? record.getSwitchCount() : 0) + 1);
        recordMapper.updateById(record);

        boolean forceSubmit = exam.getEnableAntiCheat() != null && exam.getEnableAntiCheat() == 1
                && record.getSwitchCount() >= exam.getMaxSwitchCount();

        if (forceSubmit) {
            submitExam(recordId);
        }

        return java.util.Map.of("switchCount", record.getSwitchCount(), "forceSubmit", forceSubmit, "maxCount", exam.getMaxSwitchCount());
    }

    public ExamTakeVO getTakeData(Long recordId) {
        ExamRecord record = recordMapper.selectById(recordId);
        if (record == null) throw new BusinessException(ResultCode.NOT_FOUND, "记录不存在");
        ExamExam exam = examMapper.selectById(record.getExamId());
        return buildTakeVO(record, exam);
    }
    public void submitExam(Long recordId) {
        ExamRecord record = recordMapper.selectById(recordId);
        if (record == null || record.getStatus() != 0) throw new BusinessException(ResultCode.BAD_REQUEST, "考试已结束或不存在");
        if (!record.getUserId().equals(SecurityUtils.getCurrentUserId())) throw new BusinessException(ResultCode.FORBIDDEN);

        ExamExam exam = examMapper.selectById(record.getExamId());

        // 获取试卷题目及分值
        List<ExamPaperQuestion> paperQuestions = paperQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamPaperQuestion>().eq(ExamPaperQuestion::getPaperId, exam.getPaperId()));
        Map<Long, Integer> scoreMap = paperQuestions.stream()
                .collect(Collectors.toMap(ExamPaperQuestion::getQuestionId, ExamPaperQuestion::getScore));

        // 获取题目答案
        List<Long> qIds = paperQuestions.stream().map(ExamPaperQuestion::getQuestionId).toList();
        Map<Long, ExamQuestion> questionMap = qIds.isEmpty() ? Map.of() :
                questionMapper.selectBatchIds(qIds).stream().collect(Collectors.toMap(ExamQuestion::getId, q -> q));

        // 获取学生答案
        List<ExamAnswer> studentAnswers = answerMapper.selectList(
                new LambdaQueryWrapper<ExamAnswer>().eq(ExamAnswer::getRecordId, recordId));

        int objectiveScore = 0;
        for (ExamAnswer sa : studentAnswers) {
            ExamQuestion q = questionMap.get(sa.getQuestionId());
            if (q == null) continue;
            Integer maxScore = scoreMap.getOrDefault(sa.getQuestionId(), 0);

            // 自动评分：选择题和判断题
            if (q.getQuestionType() <= 3) {
                boolean correct = q.getAnswer().equalsIgnoreCase(sa.getAnswer() != null ? sa.getAnswer().trim() : "");
                sa.setIsCorrect(correct ? 1 : 0);
                sa.setScore(correct ? maxScore : 0);
                objectiveScore += sa.getScore();
            }
            // 填空和简答暂不自动评分
            answerMapper.updateById(sa);
        }

        record.setSubmitTime(LocalDateTime.now());
        record.setObjectiveScore(objectiveScore);
        record.setTotalScore(objectiveScore);
        record.setStatus(1);
        recordMapper.updateById(record);
    }

    public ExamRecordVO getResult(Long recordId) {
        ExamRecord record = recordMapper.selectById(recordId);
        if (record == null) throw new BusinessException(ResultCode.NOT_FOUND);

        // 数据权限：只有本人或管理员/教师可查看
        Long currentUserId = SecurityUtils.getCurrentUserId();
        java.util.List<String> roles = SecurityUtils.getCurrentRoles();
        if (!record.getUserId().equals(currentUserId)
                && !roles.contains("SUPER_ADMIN") && !roles.contains("TEACHER")) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权查看该记录");
        }

        ExamExam exam = examMapper.selectById(record.getExamId());
        List<ExamPaperQuestion> pqs = paperQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamPaperQuestion>().eq(ExamPaperQuestion::getPaperId, exam.getPaperId()));
        Map<Long, Integer> scoreMap = pqs.stream().collect(Collectors.toMap(ExamPaperQuestion::getQuestionId, ExamPaperQuestion::getScore));

        List<Long> qIds = pqs.stream().map(ExamPaperQuestion::getQuestionId).toList();
        Map<Long, ExamQuestion> questionMap = qIds.isEmpty() ? Map.of() :
                questionMapper.selectBatchIds(qIds).stream().collect(Collectors.toMap(ExamQuestion::getId, q -> q));

        List<ExamQuestionOption> allOpts = qIds.isEmpty() ? List.of() :
                optionMapper.selectList(new LambdaQueryWrapper<ExamQuestionOption>().in(ExamQuestionOption::getQuestionId, qIds));
        Map<Long, List<ExamQuestionOption>> optMap = allOpts.stream().collect(Collectors.groupingBy(ExamQuestionOption::getQuestionId));

        List<ExamAnswer> answers = answerMapper.selectList(new LambdaQueryWrapper<ExamAnswer>().eq(ExamAnswer::getRecordId, recordId));
        Map<Long, ExamAnswer> answerMap = answers.stream().collect(Collectors.toMap(ExamAnswer::getQuestionId, a -> a, (a, b) -> a));

        ExamRecordVO vo = new ExamRecordVO();
        vo.setId(record.getId());
        vo.setExamId(record.getExamId());
        vo.setExamTitle(exam.getTitle());
        vo.setObjectiveScore(record.getObjectiveScore());
        vo.setSubjectiveScore(record.getSubjectiveScore());
        vo.setTotalScore(record.getTotalScore());
        vo.setPaperTotalScore(pqs.stream().mapToInt(ExamPaperQuestion::getScore).sum());
        vo.setStatus(record.getStatus());
        vo.setStartTime(record.getStartTime());
        vo.setSubmitTime(record.getSubmitTime());

        vo.setAnswers(pqs.stream().sorted(Comparator.comparingInt(ExamPaperQuestion::getSort)).map(pq -> {
            ExamRecordVO.AnswerDetailVO detail = new ExamRecordVO.AnswerDetailVO();
            detail.setQuestionId(pq.getQuestionId());
            detail.setMaxScore(pq.getScore());
            ExamQuestion q = questionMap.get(pq.getQuestionId());
            if (q != null) {
                detail.setContent(q.getContent());
                detail.setQuestionType(q.getQuestionType());
                detail.setCorrectAnswer(q.getAnswer());
                detail.setOptions(optMap.getOrDefault(q.getId(), List.of()).stream().map(o -> {
                    ExamRecordVO.OptionVO ov = new ExamRecordVO.OptionVO();
                    ov.setOptionLabel(o.getOptionLabel());
                    ov.setOptionContent(o.getOptionContent());
                    return ov;
                }).toList());
            }
            ExamAnswer sa = answerMap.get(pq.getQuestionId());
            if (sa != null) {
                detail.setStudentAnswer(sa.getAnswer());
                detail.setIsCorrect(sa.getIsCorrect());
                detail.setScore(sa.getScore());
            }
            return detail;
        }).toList());

        return vo;
    }

    private ExamTakeVO buildTakeVO(ExamRecord record, ExamExam exam) {
        List<ExamPaperQuestion> pqs = paperQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamPaperQuestion>()
                        .eq(ExamPaperQuestion::getPaperId, exam.getPaperId())
                        .orderByAsc(ExamPaperQuestion::getSort));

        List<Long> qIds = pqs.stream().map(ExamPaperQuestion::getQuestionId).toList();
        Map<Long, ExamQuestion> qMap = qIds.isEmpty() ? Map.of() :
                questionMapper.selectBatchIds(qIds).stream().collect(Collectors.toMap(ExamQuestion::getId, q -> q));
        List<ExamQuestionOption> allOpts = qIds.isEmpty() ? List.of() :
                optionMapper.selectList(new LambdaQueryWrapper<ExamQuestionOption>().in(ExamQuestionOption::getQuestionId, qIds));
        Map<Long, List<ExamQuestionOption>> optMap = allOpts.stream().collect(Collectors.groupingBy(ExamQuestionOption::getQuestionId));

        // 已保存的答案
        List<ExamAnswer> saved = answerMapper.selectList(new LambdaQueryWrapper<ExamAnswer>().eq(ExamAnswer::getRecordId, record.getId()));

        ExamTakeVO vo = new ExamTakeVO();
        vo.setRecordId(record.getId());
        vo.setExamTitle(exam.getTitle());
        vo.setDuration(exam.getDuration());
        vo.setStartTime(record.getStartTime());
        vo.setDeadline(record.getStartTime().plusMinutes(exam.getDuration()));

        vo.setQuestions(pqs.stream().map(pq -> {
            ExamTakeVO.QuestionItem item = new ExamTakeVO.QuestionItem();
            item.setQuestionId(pq.getQuestionId());
            item.setScore(pq.getScore());
            item.setSort(pq.getSort());
            ExamQuestion q = qMap.get(pq.getQuestionId());
            if (q != null) {
                item.setQuestionType(q.getQuestionType());
                item.setContent(q.getContent());
                item.setOptions(optMap.getOrDefault(q.getId(), List.of()).stream().map(o -> {
                    ExamTakeVO.OptionItem oi = new ExamTakeVO.OptionItem();
                    oi.setOptionLabel(o.getOptionLabel());
                    oi.setOptionContent(o.getOptionContent());
                    return oi;
                }).toList());
            }
            return item;
        }).toList());

        // 乱序处理
        if (exam.getShuffleQuestion() != null && exam.getShuffleQuestion() == 1) {
            java.util.Collections.shuffle(vo.getQuestions(), new java.util.Random(record.getUserId() + record.getExamId()));
        }

        vo.setSavedAnswers(saved.stream().map(a -> {
            ExamTakeVO.SavedAnswer sa = new ExamTakeVO.SavedAnswer();
            sa.setQuestionId(a.getQuestionId());
            sa.setAnswer(a.getAnswer());
            return sa;
        }).toList());

        return vo;
    }
}
