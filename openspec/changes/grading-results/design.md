## Context

Phase 5 已实现客观题自动评分。交卷后 exam_record.status=1（已交卷），客观题已评分。主观题 exam_answer.is_correct=NULL 待评。

## Goals / Non-Goals

**Goals:**
- 教师查看待阅卷列表，逐个学生评分主观题
- 评分完成后 record.status=2（已评分），更新 subjective_score 和 total_score
- 考试维度统计：参考人数、平均分、最高/最低分、及格率
- 单题正确率统计
- 学生个人错题本（历次考试中答错的题目集合）
- 学生个人成绩列表

**Non-Goals:**
- 不实现AI辅助评分
- 不实现成绩 Excel 导出（后续迭代）
- 不实现学情分析图表

## Decisions

### API 设计

```
教师阅卷:
  GET  /api/exam/grading/records?examId=X     - 待阅卷记录列表
  GET  /api/exam/grading/records/{recordId}   - 某学生答卷详情
  POST /api/exam/grading/records/{recordId}/grade - 提交评分

统计:
  GET  /api/exam/statistics/{examId}          - 考试统计数据

学生:
  GET  /api/exam/my/records                   - 我的成绩列表
  GET  /api/exam/my/wrong-questions           - 我的错题本
```
