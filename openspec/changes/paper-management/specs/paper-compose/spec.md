## ADDED Requirements

### Requirement: Auto compose paper by rules
The system SHALL auto-select questions from question bank based on composition rules.

#### Scenario: Successful auto compose
- **WHEN** teacher sends POST /api/paper/papers/auto with title and rules (type, difficulty, count, score)
- **THEN** system randomly selects matching questions and creates paper

#### Scenario: Insufficient questions
- **WHEN** rules require more questions than available in the bank
- **THEN** system returns error with detail about which rule has insufficient questions
