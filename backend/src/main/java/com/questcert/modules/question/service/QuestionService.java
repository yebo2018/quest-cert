package com.questcert.modules.question.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questcert.common.exception.BusinessException;
import com.questcert.common.result.ResultCode;
import com.questcert.config.security.SecurityUtils;
import com.questcert.modules.question.dto.QuestionDTO;
import com.questcert.modules.question.dto.QuestionQueryDTO;
import com.questcert.modules.question.entity.ExamCategory;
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

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuestionService {

    private final ExamQuestionMapper questionMapper;
    private final ExamQuestionOptionMapper optionMapper;
    private final ExamCategoryMapper categoryMapper;

    public Page<QuestionVO> pageQuestions(QuestionQueryDTO dto) {
        Page<ExamQuestion> page = new Page<>(dto.getPage(), dto.getSize());
        LambdaQueryWrapper<ExamQuestion> wrapper = new LambdaQueryWrapper<>();

        if (dto.getCategoryId() != null) wrapper.eq(ExamQuestion::getCategoryId, dto.getCategoryId());
        if (dto.getQuestionType() != null) wrapper.eq(ExamQuestion::getQuestionType, dto.getQuestionType());
        if (dto.getDifficulty() != null) wrapper.eq(ExamQuestion::getDifficulty, dto.getDifficulty());
        if (dto.getStatus() != null) wrapper.eq(ExamQuestion::getStatus, dto.getStatus());
        if (StringUtils.hasText(dto.getKeyword())) wrapper.like(ExamQuestion::getContent, dto.getKeyword());
        wrapper.orderByDesc(ExamQuestion::getCreateTime);

        Page<ExamQuestion> result = questionMapper.selectPage(page, wrapper);

        // 批量获取分类名和选项
        List<Long> categoryIds = result.getRecords().stream().map(ExamQuestion::getCategoryId).distinct().toList();
        Map<Long, String> categoryNames = categoryIds.isEmpty() ? Map.of() :
                categoryMapper.selectBatchIds(categoryIds).stream()
                        .collect(Collectors.toMap(ExamCategory::getId, ExamCategory::getName));

        List<Long> questionIds = result.getRecords().stream().map(ExamQuestion::getId).toList();
        List<ExamQuestionOption> allOptions = questionIds.isEmpty() ? List.of() :
                optionMapper.selectList(new LambdaQueryWrapper<ExamQuestionOption>()
                        .in(ExamQuestionOption::getQuestionId, questionIds)
                        .orderByAsc(ExamQuestionOption::getSort));

        Map<Long, List<ExamQuestionOption>> optionMap = allOptions.stream()
                .collect(Collectors.groupingBy(ExamQuestionOption::getQuestionId));

        Page<QuestionVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(q -> toVO(q, categoryNames, optionMap)).toList());
        return voPage;
    }

    @Transactional
    public void createQuestion(QuestionDTO dto) {
        ExamQuestion question = new ExamQuestion();
        question.setCategoryId(dto.getCategoryId());
        question.setQuestionType(dto.getQuestionType());
        question.setDifficulty(dto.getDifficulty());
        question.setContent(dto.getContent());
        question.setAnswer(dto.getAnswer());
        question.setAnalysis(dto.getAnalysis());
        question.setStatus(1);
        question.setCreateBy(SecurityUtils.getCurrentUserId());
        questionMapper.insert(question);

        saveOptions(question.getId(), dto.getOptions());
    }

    @Transactional
    public void updateQuestion(Long id, QuestionDTO dto) {
        ExamQuestion question = questionMapper.selectById(id);
        if (question == null) throw new BusinessException(ResultCode.NOT_FOUND, "题目不存在");

        question.setCategoryId(dto.getCategoryId());
        question.setQuestionType(dto.getQuestionType());
        question.setDifficulty(dto.getDifficulty());
        question.setContent(dto.getContent());
        question.setAnswer(dto.getAnswer());
        question.setAnalysis(dto.getAnalysis());
        questionMapper.updateById(question);

        // 重建选项
        optionMapper.delete(new LambdaQueryWrapper<ExamQuestionOption>()
                .eq(ExamQuestionOption::getQuestionId, id));
        saveOptions(id, dto.getOptions());
    }

    public void deleteQuestion(Long id) {
        questionMapper.deleteById(id);
    }

    public void toggleStatus(Long id, Integer status) {
        ExamQuestion question = questionMapper.selectById(id);
        if (question == null) throw new BusinessException(ResultCode.NOT_FOUND, "题目不存在");
        question.setStatus(status);
        questionMapper.updateById(question);
    }

    public QuestionVO getDetail(Long id) {
        ExamQuestion question = questionMapper.selectById(id);
        if (question == null) throw new BusinessException(ResultCode.NOT_FOUND, "题目不存在");

        ExamCategory category = categoryMapper.selectById(question.getCategoryId());
        List<ExamQuestionOption> options = optionMapper.selectList(
                new LambdaQueryWrapper<ExamQuestionOption>()
                        .eq(ExamQuestionOption::getQuestionId, id)
                        .orderByAsc(ExamQuestionOption::getSort));

        Map<Long, String> categoryNames = category != null ?
                Map.of(category.getId(), category.getName()) : Map.of();
        Map<Long, List<ExamQuestionOption>> optionMap = Map.of(id, options);
        return toVO(question, categoryNames, optionMap);
    }

    private void saveOptions(Long questionId, List<QuestionDTO.OptionDTO> options) {
        if (options == null || options.isEmpty()) return;
        int sort = 0;
        for (QuestionDTO.OptionDTO opt : options) {
            ExamQuestionOption option = new ExamQuestionOption();
            option.setQuestionId(questionId);
            option.setOptionLabel(opt.getOptionLabel());
            option.setOptionContent(opt.getOptionContent());
            option.setSort(sort++);
            optionMapper.insert(option);
        }
    }

    private QuestionVO toVO(ExamQuestion q, Map<Long, String> categoryNames, Map<Long, List<ExamQuestionOption>> optionMap) {
        QuestionVO vo = new QuestionVO();
        vo.setId(q.getId());
        vo.setCategoryId(q.getCategoryId());
        vo.setCategoryName(categoryNames.getOrDefault(q.getCategoryId(), ""));
        vo.setQuestionType(q.getQuestionType());
        vo.setDifficulty(q.getDifficulty());
        vo.setContent(q.getContent());
        vo.setAnswer(q.getAnswer());
        vo.setAnalysis(q.getAnalysis());
        vo.setStatus(q.getStatus());
        vo.setCreateTime(q.getCreateTime());

        List<ExamQuestionOption> opts = optionMap.getOrDefault(q.getId(), List.of());
        vo.setOptions(opts.stream().map(o -> {
            QuestionVO.OptionVO ov = new QuestionVO.OptionVO();
            ov.setId(o.getId());
            ov.setOptionLabel(o.getOptionLabel());
            ov.setOptionContent(o.getOptionContent());
            return ov;
        }).toList());
        return vo;
    }
}
