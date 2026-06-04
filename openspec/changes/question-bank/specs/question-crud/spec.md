## ADDED Requirements

### Requirement: Create question
The system SHALL allow TEACHER and SUPER_ADMIN to create questions with type, difficulty, category, content, answer, analysis, and options (for choice questions).

#### Scenario: Create single-choice question
- **WHEN** teacher creates a question with type=1, content, 4 options, and correct answer
- **THEN** system creates the question and its options, stores correct option as answer

#### Scenario: Create multiple-choice question
- **WHEN** teacher creates a question with type=2, content, options, and multiple correct answers
- **THEN** system creates question with comma-separated correct option IDs as answer

#### Scenario: Create true-false question
- **WHEN** teacher creates a question with type=3 and answer TRUE or FALSE
- **THEN** system creates question without options, answer is TRUE/FALSE

#### Scenario: Create fill-in-blank question
- **WHEN** teacher creates a question with type=4 and text answer
- **THEN** system creates question with text answer for auto-grading

#### Scenario: Create essay question
- **WHEN** teacher creates a question with type=5 and reference answer
- **THEN** system creates question with reference answer for manual grading

### Requirement: Query questions with filters
The system SHALL support paginated query with filters: categoryId, questionType, difficulty, keyword, status.

#### Scenario: Filter by category and type
- **WHEN** teacher queries with categoryId=1 and questionType=1
- **THEN** system returns only single-choice questions in that category

#### Scenario: Keyword search
- **WHEN** teacher queries with keyword="计算机"
- **THEN** system returns questions whose content contains "计算机"

### Requirement: Update question
The system SHALL allow updating question content, options, answer, difficulty, and category.

#### Scenario: Update question content and answer
- **WHEN** teacher sends PUT /api/question/questions/{id} with new content
- **THEN** system updates the question and its options

### Requirement: Delete question
The system SHALL allow logical deletion of questions.

#### Scenario: Delete question
- **WHEN** teacher sends DELETE /api/question/questions/{id}
- **THEN** question is logically deleted

### Requirement: Toggle question status
The system SHALL allow enabling/disabling questions (disabled questions not used in exams).

#### Scenario: Disable question
- **WHEN** teacher sends PUT /api/question/questions/{id}/status with status=0
- **THEN** question is disabled
