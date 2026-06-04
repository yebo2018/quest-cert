## ADDED Requirements
### Requirement: All orders query
#### Scenario: Admin queries all orders
- **WHEN** admin sends GET /api/finance/orders with filters
- **THEN** system returns paginated orders across all users

### Requirement: Transaction log query
#### Scenario: Query transactions
- **WHEN** admin sends GET /api/finance/transactions
- **THEN** system returns paginated transaction records
