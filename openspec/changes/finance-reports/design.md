## Context
支付模块已完成，pay_order 和 pay_transaction 表有交易数据。需要聚合统计。

## Goals / Non-Goals
**Goals:**
- 财务总览：今日收入、本月收入、总收入、订单数、退款金额
- 全部订单管理（管理员）：分页、筛选
- 交易流水：分页、按用户/类型/时间筛选

**Non-Goals:**
- 不实现图表可视化（后续迭代可接 ECharts）
- 不实现 Excel 导出

## Decisions
- API: GET /api/finance/overview, GET /api/finance/orders, GET /api/finance/transactions
- 仅 SUPER_ADMIN 和 FINANCE 角色可访问
