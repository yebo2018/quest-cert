## ADDED Requirements

### Requirement: User wallet
The system SHALL maintain a wallet balance for each user.

#### Scenario: Get wallet balance
- **WHEN** user sends GET /api/payment/wallet
- **THEN** system returns current balance

### Requirement: Recharge wallet
The system SHALL allow users to add funds to their wallet (simulated payment).

#### Scenario: Successful recharge
- **WHEN** user sends POST /api/payment/wallet/recharge with amount
- **THEN** balance increases, a recharge order and transaction record are created
