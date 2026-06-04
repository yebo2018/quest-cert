## Context

题库管理已完成，题目按分类组织，支持5种题型和3种难度。本次实现试卷管理，让教师能组建完整试卷用于考试。

## Goals / Non-Goals

**Goals:**
- 手动组卷：教师从题库选择题目，设置每题分值
- 智能组卷：按规则（题型×数量×难度）自动从题库抽题
- 试卷预览：查看完整试卷内容
- 试卷复制：快速基于现有试卷创建新版本

**Non-Goals:**
- 不实现试卷版本管理
- 不实现题目去重检测
- 不实现试卷模板保存

## Decisions

### 1. 表结构

- `exam_paper`: 试卷主表（名称、总分、及格分、状态、创建人）
- `exam_paper_question`: 试卷题目关联表（试卷ID、题目ID、分值、排序、题目分组）

### 2. 智能组卷规则

教师提交组卷规则：
```json
{
  "categoryId": 1,
  "rules": [
    {"questionType": 1, "difficulty": 1, "count": 10, "scorePerQuestion": 2},
    {"questionType": 1, "difficulty": 2, "count": 5, "scorePerQuestion": 3},
    {"questionType": 2, "difficulty": 2, "count": 5, "scorePerQuestion": 4}
  ]
}
```
系统按规则从题库随机抽题，如果题目不够则报错。

### 3. 权限

- SUPER_ADMIN 和 TEACHER 可管理试卷
- 试卷状态：草稿/已发布/已归档

## Risks / Trade-offs

| Risk | Mitigation |
|------|------------|
| 自动组卷题目不够 | 返回明确错误，提示哪种题型不足 |
| 试卷题目被删除 | 题目逻辑删除，已引用的题目仍可显示 |
