## 1. 数据库迁移

- [x] 1.1 创建 V7__create_exam_category.sql（分类表：id, name, parent_id, sort, status, create_time, update_time, deleted）
- [x] 1.2 创建 V8__create_exam_question.sql（题目表：id, category_id, question_type, difficulty, content, answer, analysis, status, create_by, create_time, update_time, deleted）
- [x] 1.3 创建 V9__create_exam_question_option.sql（选项表：id, question_id, option_label, option_content, sort）

## 2. 后端实体与Mapper

- [x] 2.1 创建 ExamCategory, ExamQuestion, ExamQuestionOption 实体类
- [x] 2.2 创建对应的 Mapper 接口

## 3. 分类管理

- [x] 3.1 创建 CategoryDTO、CategoryVO
- [x] 3.2 创建 CategoryService（CRUD、树形查询、删除校验）
- [x] 3.3 创建 CategoryController（/api/question/categories 路由）

## 4. 题目管理

- [x] 4.1 创建 QuestionDTO、QuestionQueryDTO、QuestionVO
- [x] 4.2 创建 QuestionService（CRUD、分页查询、状态切换）
- [x] 4.3 创建 QuestionController（/api/question/questions 路由）

## 5. Excel 导入导出

- [x] 5.1 pom.xml 添加 Apache POI 依赖
- [x] 5.2 实现 QuestionExcelService（导出、导入、模板下载）
- [x] 5.3 在 QuestionController 添加导入导出端点

## 6. 前端题库页面

- [x] 6.1 创建 api/question.ts（分类和题目 API）
- [x] 6.2 创建 views/question/CategoryManagement.vue（分类树管理）
- [x] 6.3 创建 views/question/QuestionBank.vue（题目列表 + 筛选 + 分页）
- [x] 6.4 创建 views/question/QuestionForm.vue（新增/编辑题目表单，动态题型切换）
- [x] 6.5 添加路由和菜单项

## 7. 集成验证

- [x] 7.1 验证分类 CRUD 和题目 CRUD 完整流程
