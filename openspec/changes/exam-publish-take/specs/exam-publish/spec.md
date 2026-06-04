## ADDED Requirements

### Requirement: Publish exam
The system SHALL allow TEACHER to publish an exam by selecting a published paper and setting exam parameters.

#### Scenario: Create exam
- **WHEN** teacher sends POST /api/exam/exams with paperId, title, startTime, endTime, duration, maxAttempts
- **THEN** system creates an exam linked to the paper

### Requirement: List exams (teacher)
The system SHALL allow TEACHER to list all exams they created.

#### Scenario: Teacher exam list
- **WHEN** teacher sends GET /api/exam/exams
- **THEN** system returns paginated exam list with status

### Requirement: List available exams (student)
The system SHALL allow STUDENT to see exams they can participate in.

#### Scenario: Student available exams
- **WHEN** student sends GET /api/exam/available
- **THEN** system returns exams that are currently active (between startTime and endTime)
