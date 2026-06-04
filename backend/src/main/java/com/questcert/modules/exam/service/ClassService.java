package com.questcert.modules.exam.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questcert.common.exception.BusinessException;
import com.questcert.common.result.ResultCode;
import com.questcert.config.security.SecurityUtils;
import com.questcert.modules.exam.entity.ExamClass;
import com.questcert.modules.exam.entity.ExamClassUser;
import com.questcert.modules.exam.mapper.ExamClassMapper;
import com.questcert.modules.exam.mapper.ExamClassUserMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClassService {

    private final ExamClassMapper classMapper;
    private final ExamClassUserMapper classUserMapper;

    public Page<ExamClass> pageClasses(int page, int size, String keyword) {
        Page<ExamClass> p = new Page<>(page, size);
        LambdaQueryWrapper<ExamClass> w = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) w.like(ExamClass::getName, keyword);
        w.orderByDesc(ExamClass::getCreateTime);
        return classMapper.selectPage(p, w);
    }

    public void createClass(String name, String description) {
        ExamClass c = new ExamClass();
        c.setName(name);
        c.setDescription(description);
        c.setCreateBy(SecurityUtils.getCurrentUserId());
        classMapper.insert(c);
    }

    public void deleteClass(Long id) { classMapper.deleteById(id); }

    public List<ExamClassUser> getClassUsers(Long classId) {
        return classUserMapper.selectList(new LambdaQueryWrapper<ExamClassUser>().eq(ExamClassUser::getClassId, classId));
    }

    @Transactional
    public void addUsers(Long classId, List<Long> userIds) {
        for (Long userId : userIds) {
            Long count = classUserMapper.selectCount(new LambdaQueryWrapper<ExamClassUser>()
                    .eq(ExamClassUser::getClassId, classId).eq(ExamClassUser::getUserId, userId));
            if (count == 0) {
                ExamClassUser cu = new ExamClassUser();
                cu.setClassId(classId);
                cu.setUserId(userId);
                classUserMapper.insert(cu);
            }
        }
    }

    public void removeUser(Long classId, Long userId) {
        classUserMapper.delete(new LambdaQueryWrapper<ExamClassUser>()
                .eq(ExamClassUser::getClassId, classId).eq(ExamClassUser::getUserId, userId));
    }

    /**
     * 检查用户是否在指定班级列表中
     */
    public boolean isUserInClasses(Long userId, List<Long> classIds) {
        if (classIds == null || classIds.isEmpty()) return false;
        return classUserMapper.selectCount(new LambdaQueryWrapper<ExamClassUser>()
                .eq(ExamClassUser::getUserId, userId).in(ExamClassUser::getClassId, classIds)) > 0;
    }
}
