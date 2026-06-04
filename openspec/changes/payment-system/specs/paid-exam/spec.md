## ADDED Requirements

### Requirement: Paid exam check
The system SHALL block students from starting paid exams without purchase.

#### Scenario: Start paid exam without purchase
- **WHEN** student tries to start an exam with price > 0 and no paid order exists
- **THEN** system returns error "请先购买该考试"

### Requirement: Purchase exam
The system SHALL allow students to purchase paid exams using wallet balance.

#### Scenario: Successful purchase
- **WHEN** student sends POST /api/payment/purchase with examId and balance is sufficient
- **THEN** balance is deducted, order created, student can now start the exam

#### Scenario: Insufficient balance
- **WHEN** student tries to purchase but balance < price
- **THEN** system returns error "余额不足，请先充值"
