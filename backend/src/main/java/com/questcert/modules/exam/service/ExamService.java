package com.questcert.modules.exam.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questcert.common.exception.BusinessException;
import com.questcert.common.result.ResultCode;
import com.questcert.config.security.SecurityUtils;
import com.questcert.modules.exam.dto.ExamDTO;
import com.questcert.modules.exam.entity.ExamExam;
import com.questcert.modules.exam.mapper.ExamExamMapper;
import com.questcert.modules.exam.vo.ExamVO;
import com.questcert.modules.paper.entity.ExamPaper;
import com.questcert.modules.paper.mapper.ExamPaperMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExamService {

    private final ExamExamMapper examMapper;
    private final ExamPaperMapper paperMapper;

    public void createExam(ExamDTO dto) {
        ExamPaper paper = paperMapper.selectById(dto.getPaperId());
        if (paper == null || paper.getStatus() != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "试卷不存在或未发布");
        }

        ExamExam exam = new ExamExam();
        exam.setTitle(dto.getTitle());
        exam.setPaperId(dto.getPaperId());
        exam.setStartTime(dto.getStartTime());
        exam.setEndTime(dto.getEndTime());
        exam.setDuration(dto.getDuration());
        exam.setMaxAttempts(dto.getMaxAttempts());
        exam.setPrice(dto.getPrice() != null ? dto.getPrice() : java.math.BigDecimal.ZERO);
        exam.setEnableAntiCheat(dto.getEnableAntiCheat());
        exam.setMaxSwitchCount(dto.getMaxSwitchCount());
        exam.setShuffleQuestion(dto.getShuffleQuestion());
        exam.setShuffleOption(dto.getShuffleOption());
        exam.setStatus(0);
        exam.setCreateBy(SecurityUtils.getCurrentUserId());
        examMapper.insert(exam);
    }

    public Page<ExamVO> pageExams(int page, int size, String keyword) {
        Page<ExamExam> p = new Page<>(page, size);
        LambdaQueryWrapper<ExamExam> w = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) w.like(ExamExam::getTitle, keyword);
        w.orderByDesc(ExamExam::getCreateTime);
        Page<ExamExam> result = examMapper.selectPage(p, w);

        List<Long> paperIds = result.getRecords().stream().map(ExamExam::getPaperId).distinct().toList();
        Map<Long, String> paperNames = paperIds.isEmpty() ? Map.of() :
                paperMapper.selectBatchIds(paperIds).stream().collect(Collectors.toMap(ExamPaper::getId, ExamPaper::getTitle));

        Page<ExamVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(e -> toVO(e, paperNames)).toList());
        return voPage;
    }

    public List<ExamVO> getAvailableExams() {
        LocalDateTime now = LocalDateTime.now();
        List<ExamExam> exams = examMapper.selectList(
                new LambdaQueryWrapper<ExamExam>()
                        .le(ExamExam::getStartTime, now)
                        .ge(ExamExam::getEndTime, now)
                        .orderByDesc(ExamExam::getCreateTime));

        List<Long> paperIds = exams.stream().map(ExamExam::getPaperId).distinct().toList();
        Map<Long, String> paperNames = paperIds.isEmpty() ? Map.of() :
                paperMapper.selectBatchIds(paperIds).stream().collect(Collectors.toMap(ExamPaper::getId, ExamPaper::getTitle));

        return exams.stream().map(e -> toVO(e, paperNames)).toList();
    }

    public void deleteExam(Long id) {
        examMapper.deleteById(id);
    }

    private ExamVO toVO(ExamExam e, Map<Long, String> paperNames) {
        ExamVO vo = new ExamVO();
        vo.setId(e.getId());
        vo.setTitle(e.getTitle());
        vo.setPaperId(e.getPaperId());
        vo.setPaperTitle(paperNames.getOrDefault(e.getPaperId(), ""));
        vo.setStartTime(e.getStartTime());
        vo.setEndTime(e.getEndTime());
        vo.setDuration(e.getDuration());
        vo.setMaxAttempts(e.getMaxAttempts());
        vo.setPrice(e.getPrice());
        vo.setStatus(e.getStatus());
        vo.setCreateTime(e.getCreateTime());
        return vo;
    }
}
