## ADDED Requirements

### Requirement: Category CRUD
The system SHALL allow TEACHER and SUPER_ADMIN to create, update, delete, and list question categories in a tree structure (max 2 levels).

#### Scenario: Create root category
- **WHEN** teacher sends POST /api/question/categories with name and parentId=0
- **THEN** system creates a root-level category

#### Scenario: Create sub-category
- **WHEN** teacher sends POST /api/question/categories with name and valid parentId
- **THEN** system creates a child category under the specified parent

#### Scenario: List category tree
- **WHEN** user sends GET /api/question/categories/tree
- **THEN** system returns all categories in tree structure with children nested

#### Scenario: Delete category with questions
- **WHEN** teacher tries to delete a category that has questions
- **THEN** system returns error "该分类下存在题目，无法删除"

#### Scenario: Update category
- **WHEN** teacher sends PUT /api/question/categories/{id} with new name
- **THEN** system updates the category name
