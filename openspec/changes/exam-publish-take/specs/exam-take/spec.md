## ADDED Requirements

### Requirement: Start exam
The system SHALL create an exam record when student starts an exam.

#### Scenario: Start exam successfully
- **WHEN** student sends POST /api/exam/records/start with examId
- **THEN** system creates record with startTime, returns paper questions (without answers)

#### Scenario: Exceed max attempts
- **WHEN** student has reached maxAttempts for this exam
- **THEN** system returns error "已达到最大考试次数"

### Requirement: Save answers
The system SHALL allow saving student answers during the exam.

#### Scenario: Save single answer
- **WHEN** student sends POST /api/exam/records/{recordId}/answers with questionId and answer
- **THEN** system saves or updates the answer for that question

### Requirement: Submit exam
The system SHALL allow student to submit (finish) the exam.

#### Scenario: Submit and auto-grade
- **WHEN** student sends POST /api/exam/records/{recordId}/submit
- **THEN** system marks record as submitted, auto-grades objective questions, calculates score

### Requirement: Get exam result
The system SHALL allow student to view their exam result after submission.

#### Scenario: View result
- **WHEN** student sends GET /api/exam/records/{recordId}
- **THEN** system returns score, each question with student answer and correct answer
