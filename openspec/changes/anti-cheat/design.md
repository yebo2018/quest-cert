## Context
考试功能已完成，需要在答题页加入防作弊措施。

## Goals / Non-Goals
**Goals:**
- 切屏检测 + 计数 + 超限警告/强制交卷
- 题目/选项乱序（种子随机，同一考生每次顺序固定）
- 前端禁止复制粘贴和右键

**Non-Goals:**
- 不实现摄像头监控
- 不实现IP限制
- 不实现浏览器锁定

## Decisions
- exam_exam 新增字段：enable_anti_cheat(TINYINT), max_switch_count(INT), shuffle_question(TINYINT), shuffle_option(TINYINT)
- exam_record 新增字段：switch_count(INT)
- 切屏记录 API：POST /api/exam/records/{id}/switch（每次切屏调用）
- 乱序在后端 startExam 时用 userId+examId 做种子 shuffle
