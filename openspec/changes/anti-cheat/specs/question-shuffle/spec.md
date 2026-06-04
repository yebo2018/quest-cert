## ADDED Requirements
### Requirement: Shuffle questions and options
#### Scenario: Start exam with shuffle enabled
- **WHEN** student starts exam with shuffleQuestion=true
- **THEN** questions are returned in randomized order (deterministic per user+exam)
