## Why

在线考试需要防作弊机制保障公平。需要实现切屏检测（检测学生切换到其他应用/标签）、题目和选项乱序、禁止复制粘贴等措施。

## What Changes

- 考试表增加防作弊配置字段
- 前端答题页实现切屏检测（document visibilitychange 事件）
- 切屏次数记录到后端，超限可强制交卷
- 考试发布时可配置：是否启用切屏检测、切屏上限次数、是否禁止复制粘贴、是否题目乱序
- 前端答题页启用题目/选项乱序渲染
- 前端禁止右键、复制粘贴

## Capabilities

### New Capabilities
- `anti-cheat-config`: 防作弊配置（考试级别设置）
- `screen-switch-detection`: 切屏检测与记录
- `question-shuffle`: 题目和选项随机乱序

### Modified Capabilities
（无）

## Impact

- **数据库**: V19 exam_exam 增加防作弊配置字段，exam_record 增加切屏次数字段
- **后端**: 新增切屏记录接口，修改 startExam 支持乱序
- **前端**: 答题页增加切屏检测、复制禁用、乱序逻辑
