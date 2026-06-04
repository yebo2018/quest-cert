## ADDED Requirements

### Requirement: Order list
The system SHALL allow users to view their order history.

#### Scenario: My orders
- **WHEN** user sends GET /api/payment/orders
- **THEN** system returns paginated order list

### Requirement: Refund
The system SHALL allow refund for purchased exams if not yet taken.

#### Scenario: Successful refund
- **WHEN** user requests refund and has not started the exam
- **THEN** order status changes to refunded, balance restored
