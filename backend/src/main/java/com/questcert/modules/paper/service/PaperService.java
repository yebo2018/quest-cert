package com.questcert.modules.paper.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questcert.common.exception.BusinessException;
import com.questcert.common.result.ResultCode;
import com.questcert.config.security.SecurityUtils;
import com.questcert.modules.paper.dto.AutoComposeDTO;
import com.questcert.modules.paper.dto.PaperDTO;
import com.questcert.modules.paper.dto.PaperQueryDTO;
import com.questcert.modules.paper.entity.ExamPaper;
import com.questcert.modules.paper.entity.ExamPaperQuestion;
import com.questcert.modules.paper.mapper.ExamPaperMapper;
import com.questcert.modules.paper.mapper.ExamPaperQuestionMapper;
import com.questcert.modules.paper.vo.PaperDetailVO;
import com.questcert.modules.paper.vo.PaperVO;
import com.questcert.modules.question.entity.ExamQuestion;
import com.questcert.modules.question.entity.ExamQuestionOption;
import com.questcert.modules.question.mapper.ExamCategoryMapper;
import com.questcert.modules.question.mapper.ExamQuestionMapper;
import com.questcert.modules.question.mapper.ExamQuestionOptionMapper;
import com.questcert.modules.question.vo.QuestionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaperService {

    private final ExamPaperMapper paperMapper;
    private final ExamPaperQuestionMapper paperQuestionMapper;
    private final ExamQuestionMapper questionMapper;
    private final ExamQuestionOptionMapper optionMapper;
    private final ExamCategoryMapper categoryMapper;

    public Page<PaperVO> pagePapers(PaperQueryDTO dto) {
        Page<ExamPaper> page = new Page<>(dto.getPage(), dto.getSize());
        LambdaQueryWrapper<ExamPaper> wrapper = new LambdaQueryWrapper<>();
        if (dto.getStatus() != null) wrapper.eq(ExamPaper::getStatus, dto.getStatus());
        if (StringUtils.hasText(dto.getKeyword())) wrapper.like(ExamPaper::getTitle, dto.getKeyword());
        wrapper.orderByDesc(ExamPaper::getCreateTime);

        Page<ExamPaper> result = paperMapper.selectPage(page, wrapper);
        Page<PaperVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::toVO).toList());
        return voPage;
    }

    @Transactional
    public void createPaper(PaperDTO dto) {
        ExamPaper paper = new ExamPaper();
        paper.setTitle(dto.getTitle());
        paper.setPassScore(dto.getPassScore());
        paper.setStatus(0);
        paper.setCreateBy(SecurityUtils.getCurrentUserId());

        int totalScore = 0;
        for (PaperDTO.PaperQuestionItem item : dto.getQuestions()) {
            totalScore += item.getScore();
        }
        paper.setTotalScore(totalScore);
        paper.setQuestionCount(dto.getQuestions().size());
        paperMapper.insert(paper);

        saveQuestions(paper.getId(), dto.getQuestions());
    }

    @Transactional
    public void updatePaper(Long id, PaperDTO dto) {
        ExamPaper paper = paperMapper.selectById(id);
        if (paper == null) throw new BusinessException(ResultCode.NOT_FOUND, "试卷不存在");

        paper.setTitle(dto.getTitle());
        paper.setPassScore(dto.getPassScore());

        int totalScore = 0;
        for (PaperDTO.PaperQuestionItem item : dto.getQuestions()) {
            totalScore += item.getScore();
        }
        paper.setTotalScore(totalScore);
        paper.setQuestionCount(dto.getQuestions().size());
        paperMapper.updateById(paper);

        paperQuestionMapper.delete(new LambdaQueryWrapper<ExamPaperQuestion>().eq(ExamPaperQuestion::getPaperId, id));
        saveQuestions(id, dto.getQuestions());
    }

    public void deletePaper(Long id) {
        paperMapper.deleteById(id);
    }

    @Transactional
    public void copyPaper(Long id) {
        ExamPaper source = paperMapper.selectById(id);
        if (source == null) throw new BusinessException(ResultCode.NOT_FOUND, "试卷不存在");

        ExamPaper copy = new ExamPaper();
        copy.setTitle(source.getTitle() + "(副本)");
        copy.setTotalScore(source.getTotalScore());
        copy.setPassScore(source.getPassScore());
        copy.setQuestionCount(source.getQuestionCount());
        copy.setStatus(0);
        copy.setCreateBy(SecurityUtils.getCurrentUserId());
        paperMapper.insert(copy);

        List<ExamPaperQuestion> questions = paperQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamPaperQuestion>().eq(ExamPaperQuestion::getPaperId, id));
        for (ExamPaperQuestion pq : questions) {
            ExamPaperQuestion newPq = new ExamPaperQuestion();
            newPq.setPaperId(copy.getId());
            newPq.setQuestionId(pq.getQuestionId());
            newPq.setScore(pq.getScore());
            newPq.setSort(pq.getSort());
            paperQuestionMapper.insert(newPq);
        }
    }

    @Transactional
    public void autoCompose(AutoComposeDTO dto) {
        List<PaperDTO.PaperQuestionItem> items = new ArrayList<>();
        int sort = 0;

        for (AutoComposeDTO.ComposeRule rule : dto.getRules()) {
            LambdaQueryWrapper<ExamQuestion> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ExamQuestion::getStatus, 1);
            if (rule.getQuestionType() != null) wrapper.eq(ExamQuestion::getQuestionType, rule.getQuestionType());
            if (rule.getDifficulty() != null) wrapper.eq(ExamQuestion::getDifficulty, rule.getDifficulty());
            if (dto.getCategoryId() != null) wrapper.eq(ExamQuestion::getCategoryId, dto.getCategoryId());

            List<ExamQuestion> candidates = questionMapper.selectList(wrapper);
            if (candidates.size() < rule.getCount()) {
                String typeName = switch (rule.getQuestionType()) {
                    case 1 -> "单选题"; case 2 -> "多选题"; case 3 -> "判断题"; case 4 -> "填空题"; case 5 -> "简答题";
                    default -> "未知题型";
                };
                String diffName = switch (rule.getDifficulty()) {
                    case 1 -> "简单"; case 2 -> "中等"; case 3 -> "困难"; default -> "";
                };
                throw new BusinessException(ResultCode.BAD_REQUEST,
                        String.format("%s(%s)题目不足，需要%d题，仅有%d题", typeName, diffName, rule.getCount(), candidates.size()));
            }

            Collections.shuffle(candidates);
            for (int i = 0; i < rule.getCount(); i++) {
                PaperDTO.PaperQuestionItem item = new PaperDTO.PaperQuestionItem();
                item.setQuestionId(candidates.get(i).getId());
                item.setScore(rule.getScorePerQuestion());
                item.setSort(sort++);
                items.add(item);
            }
        }

        PaperDTO paperDTO = new PaperDTO();
        paperDTO.setTitle(dto.getTitle());
        paperDTO.setPassScore(dto.getPassScore());
        paperDTO.setQuestions(items);
        createPaper(paperDTO);
    }

    public PaperDetailVO getDetail(Long id) {
        ExamPaper paper = paperMapper.selectById(id);
        if (paper == null) throw new BusinessException(ResultCode.NOT_FOUND, "试卷不存在");

        List<ExamPaperQuestion> pqs = paperQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamPaperQuestion>()
                        .eq(ExamPaperQuestion::getPaperId, id)
                        .orderByAsc(ExamPaperQuestion::getSort));

        List<Long> questionIds = pqs.stream().map(ExamPaperQuestion::getQuestionId).toList();
        Map<Long, ExamQuestion> questionMap = questionIds.isEmpty() ? Map.of() :
                questionMapper.selectBatchIds(questionIds).stream()
                        .collect(Collectors.toMap(ExamQuestion::getId, q -> q));

        List<ExamQuestionOption> allOptions = questionIds.isEmpty() ? List.of() :
                optionMapper.selectList(new LambdaQueryWrapper<ExamQuestionOption>()
                        .in(ExamQuestionOption::getQuestionId, questionIds));
        Map<Long, List<ExamQuestionOption>> optionMap = allOptions.stream()
                .collect(Collectors.groupingBy(ExamQuestionOption::getQuestionId));

        PaperDetailVO vo = new PaperDetailVO();
        vo.setId(paper.getId());
        vo.setTitle(paper.getTitle());
        vo.setTotalScore(paper.getTotalScore());
        vo.setPassScore(paper.getPassScore());
        vo.setQuestionCount(paper.getQuestionCount());
        vo.setStatus(paper.getStatus());

        vo.setQuestions(pqs.stream().map(pq -> {
            PaperDetailVO.PaperQuestionVO pqvo = new PaperDetailVO.PaperQuestionVO();
            pqvo.setId(pq.getId());
            pqvo.setQuestionId(pq.getQuestionId());
            pqvo.setScore(pq.getScore());
            pqvo.setSort(pq.getSort());

            ExamQuestion q = questionMap.get(pq.getQuestionId());
            if (q != null) {
                QuestionVO qvo = new QuestionVO();
                qvo.setId(q.getId());
                qvo.setQuestionType(q.getQuestionType());
                qvo.setDifficulty(q.getDifficulty());
                qvo.setContent(q.getContent());
                qvo.setAnswer(q.getAnswer());
                qvo.setAnalysis(q.getAnalysis());
                List<ExamQuestionOption> opts = optionMap.getOrDefault(q.getId(), List.of());
                qvo.setOptions(opts.stream().map(o -> {
                    QuestionVO.OptionVO ov = new QuestionVO.OptionVO();
                    ov.setId(o.getId());
                    ov.setOptionLabel(o.getOptionLabel());
                    ov.setOptionContent(o.getOptionContent());
                    return ov;
                }).toList());
                pqvo.setQuestion(qvo);
            }
            return pqvo;
        }).toList());

        return vo;
    }

    public void updateStatus(Long id, Integer status) {
        ExamPaper paper = paperMapper.selectById(id);
        if (paper == null) throw new BusinessException(ResultCode.NOT_FOUND, "试卷不存在");
        paper.setStatus(status);
        paperMapper.updateById(paper);
    }

    private void saveQuestions(Long paperId, List<PaperDTO.PaperQuestionItem> items) {
        int sort = 0;
        for (PaperDTO.PaperQuestionItem item : items) {
            ExamPaperQuestion pq = new ExamPaperQuestion();
            pq.setPaperId(paperId);
            pq.setQuestionId(item.getQuestionId());
            pq.setScore(item.getScore());
            pq.setSort(item.getSort() != null ? item.getSort() : sort++);
            paperQuestionMapper.insert(pq);
        }
    }

    private PaperVO toVO(ExamPaper paper) {
        PaperVO vo = new PaperVO();
        vo.setId(paper.getId());
        vo.setTitle(paper.getTitle());
        vo.setTotalScore(paper.getTotalScore());
        vo.setPassScore(paper.getPassScore());
        vo.setQuestionCount(paper.getQuestionCount());
        vo.setStatus(paper.getStatus());
        vo.setCreateTime(paper.getCreateTime());
        return vo;
    }
}
