## ADDED Requirements

### Requirement: List records for grading
The system SHALL allow TEACHER to list exam records that need grading (status=1).

#### Scenario: List pending records
- **WHEN** teacher sends GET /api/exam/grading/records?examId=1
- **THEN** system returns records with status=1 for that exam

### Requirement: Grade subjective questions
The system SHALL allow TEACHER to assign scores to subjective questions.

#### Scenario: Grade and complete
- **WHEN** teacher submits scores for all subjective questions in a record
- **THEN** system updates answer scores, calculates subjective_score, updates total_score, sets status=2
