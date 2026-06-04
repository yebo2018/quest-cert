## ADDED Requirements

### Requirement: Export questions to Excel
The system SHALL export questions matching current filter to Excel file.

#### Scenario: Export filtered questions
- **WHEN** teacher sends GET /api/question/questions/export with filters
- **THEN** system returns Excel file with matching questions

### Requirement: Import questions from Excel
The system SHALL import questions from a standardized Excel template.

#### Scenario: Successful import
- **WHEN** teacher uploads valid Excel file to POST /api/question/questions/import
- **THEN** system creates all questions and returns success count

#### Scenario: Import with errors
- **WHEN** Excel contains rows with missing required fields
- **THEN** system skips invalid rows and returns error details with row numbers

### Requirement: Download import template
The system SHALL provide a blank Excel template for question import.

#### Scenario: Download template
- **WHEN** teacher sends GET /api/question/questions/template
- **THEN** system returns Excel template with headers and example row
