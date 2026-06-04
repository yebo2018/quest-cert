## 1. 数据库与后端
- [x] 1.1 V19 迁移：exam_exam 增加防作弊字段，exam_record 增加 switch_count
- [x] 1.2 更新 ExamExam 实体和 ExamDTO/VO 增加防作弊字段
- [x] 1.3 ExamRecordController 新增 POST /{recordId}/switch 接口
- [x] 1.4 ExamRecordService.startExam 支持题目/选项乱序

## 2. 前端
- [x] 2.1 ExamTake.vue 添加切屏检测（visibilitychange）
- [x] 2.2 ExamTake.vue 禁止复制粘贴和右键
- [x] 2.3 ExamManagement.vue 发布考试表单增加防作弊选项

## 3. 验证
- [x] 3.1 验证切屏计数和防作弊配置生效
