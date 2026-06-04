## Why
收缴费系统已运行，需要为管理员和财务人员提供财务数据总览、交易流水查询、收入统计报表等功能，实现财务数据可视化和对账管理。

## What Changes
- 财务总览（今日/本月收入、订单数、充值金额、退款金额）
- 交易流水查询（分页、按时间/类型筛选）
- 所有订单管理（管理员视角，可查看全部用户订单）
- 前端财务总览仪表盘和流水查询页

## Capabilities
### New Capabilities
- `finance-dashboard`: 财务数据总览
- `finance-transactions`: 交易流水查询与管理

### Modified Capabilities
（无）

## Impact
- **后端**: 新增 finance 模块（FinanceController、统计 SQL）
- **前端**: 新增财务总览页、流水查询页
