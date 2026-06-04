## ADDED Requirements
### Requirement: Record screen switches
#### Scenario: Screen switch detected
- **WHEN** frontend detects visibility change and sends POST /api/exam/records/{id}/switch
- **THEN** switch_count increments, if >= maxSwitchCount then auto-submit
