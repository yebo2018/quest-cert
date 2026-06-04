package com.questcert.modules.question.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.questcert.common.exception.BusinessException;
import com.questcert.common.result.ResultCode;
import com.questcert.modules.question.dto.CategoryDTO;
import com.questcert.modules.question.entity.ExamCategory;
import com.questcert.modules.question.entity.ExamQuestion;
import com.questcert.modules.question.mapper.ExamCategoryMapper;
import com.questcert.modules.question.mapper.ExamQuestionMapper;
import com.questcert.modules.question.vo.CategoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final ExamCategoryMapper categoryMapper;
    private final ExamQuestionMapper questionMapper;

    public List<CategoryVO> getTree() {
        List<ExamCategory> all = categoryMapper.selectList(
                new LambdaQueryWrapper<ExamCategory>().orderByAsc(ExamCategory::getSort));
        return buildTree(all, 0L);
    }

    public void create(CategoryDTO dto) {
        ExamCategory category = new ExamCategory();
        category.setName(dto.getName());
        category.setParentId(dto.getParentId());
        category.setSort(dto.getSort());
        category.setStatus(1);
        categoryMapper.insert(category);
    }

    public void update(Long id, CategoryDTO dto) {
        ExamCategory category = categoryMapper.selectById(id);
        if (category == null) throw new BusinessException(ResultCode.NOT_FOUND, "分类不存在");
        category.setName(dto.getName());
        category.setSort(dto.getSort());
        categoryMapper.updateById(category);
    }

    public void delete(Long id) {
        // 检查是否有子分类
        Long childCount = categoryMapper.selectCount(
                new LambdaQueryWrapper<ExamCategory>().eq(ExamCategory::getParentId, id));
        if (childCount > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "该分类下存在子分类，无法删除");
        }
        // 检查是否有题目
        Long questionCount = questionMapper.selectCount(
                new LambdaQueryWrapper<ExamQuestion>().eq(ExamQuestion::getCategoryId, id));
        if (questionCount > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "该分类下存在题目，无法删除");
        }
        categoryMapper.deleteById(id);
    }

    private List<CategoryVO> buildTree(List<ExamCategory> all, Long parentId) {
        return all.stream()
                .filter(c -> c.getParentId().equals(parentId))
                .map(c -> {
                    CategoryVO vo = new CategoryVO();
                    vo.setId(c.getId());
                    vo.setName(c.getName());
                    vo.setParentId(c.getParentId());
                    vo.setSort(c.getSort());
                    vo.setStatus(c.getStatus());
                    vo.setChildren(buildTree(all, c.getId()));
                    return vo;
                })
                .collect(Collectors.toList());
    }
}
