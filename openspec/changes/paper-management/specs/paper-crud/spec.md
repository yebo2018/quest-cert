## ADDED Requirements

### Requirement: Create paper manually
The system SHALL allow TEACHER to create a paper with title, selected questions, and per-question scores.

#### Scenario: Create paper with questions
- **WHEN** teacher sends POST /api/paper/papers with title, questions list (questionId + score + sort)
- **THEN** system creates paper and calculates total score automatically

### Requirement: List papers
The system SHALL allow paginated query of papers with status filter and keyword search.

#### Scenario: List all papers
- **WHEN** teacher sends GET /api/paper/papers
- **THEN** system returns paginated paper list with total score, question count, status

### Requirement: Paper detail with questions
The system SHALL return full paper content including all questions and options.

#### Scenario: Get paper detail
- **WHEN** teacher sends GET /api/paper/papers/{id}
- **THEN** system returns paper info with ordered question list (content, options, score)

### Requirement: Update paper
The system SHALL allow updating paper title and question list.

#### Scenario: Update paper questions
- **WHEN** teacher sends PUT /api/paper/papers/{id} with new question list
- **THEN** system replaces questions and recalculates total score

### Requirement: Delete paper
The system SHALL allow deleting papers in draft status.

#### Scenario: Delete draft paper
- **WHEN** teacher deletes a paper with status=draft
- **THEN** paper is logically deleted

### Requirement: Copy paper
The system SHALL allow creating a copy of an existing paper.

#### Scenario: Copy paper
- **WHEN** teacher sends POST /api/paper/papers/{id}/copy
- **THEN** system creates a new draft paper with same questions and "(副本)" appended to title
