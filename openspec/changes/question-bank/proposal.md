## Why

认证授权体系已完成，教师可以登录系统。下一步核心业务是题库管理——这是考试系统的基石。教师需要能够创建、维护题目，按科目/知识点分类管理，支持多种题型，并能通过 Excel 批量导入导出题目，为后续组卷和考试功能提供数据基础。

## What Changes

- 设计并创建题库相关数据表（科目分类表、题目表、题目选项表）
- 实现科目/分类管理（CRUD、树形结构）
- 实现题目管理（支持单选、多选、判断、填空、简答 5 种题型）
- 实现题目 CRUD（新增、编辑、删除、启用/禁用、难度设置）
- 实现题目分页查询（按科目、题型、难度、关键字筛选）
- 实现 Excel 批量导入/导出题目
- 前端实现题库管理页面（分类树 + 题目列表 + 新增/编辑表单）

## Capabilities

### New Capabilities
- `question-category`: 题目分类/科目管理，支持树形结构的分类 CRUD
- `question-crud`: 题目增删改查，支持多题型、难度、知识点标签，分页筛选
- `question-import-export`: 题目 Excel 批量导入与导出

### Modified Capabilities
（无）

## Impact

- **数据库**: 新增 V7-V9 迁移脚本（exam_category, exam_question, exam_question_option 表）
- **后端**: 新增 question 模块（entity/mapper/service/controller/dto/vo）
- **前端**: 新增题库管理页面、分类管理页面
- **依赖**: 后端新增 Apache POI（Excel 处理）
