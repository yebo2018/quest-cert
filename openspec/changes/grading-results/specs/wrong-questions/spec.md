## ADDED Requirements

### Requirement: Student exam history
The system SHALL allow students to view their exam records.

#### Scenario: My records
- **WHEN** student sends GET /api/exam/my/records
- **THEN** system returns list of their exam records with scores

### Requirement: Wrong question book
The system SHALL compile questions the student answered incorrectly.

#### Scenario: Get wrong questions
- **WHEN** student sends GET /api/exam/my/wrong-questions
- **THEN** system returns questions where is_correct=0, with correct answer and student answer
