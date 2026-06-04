## ADDED Requirements

### Requirement: Exam statistics
The system SHALL provide statistics for a given exam.

#### Scenario: Get exam stats
- **WHEN** teacher sends GET /api/exam/statistics/{examId}
- **THEN** system returns: totalParticipants, avgScore, maxScore, minScore, passRate, questionStats (per-question correct rate)
