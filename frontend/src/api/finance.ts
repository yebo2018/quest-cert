import request from '@/utils/request'
export function getFinanceOverview() { return request.get('/finance/overview') }
export function getAllOrders(params: { page?: number; size?: number; orderType?: number; status?: number }) { return request.get('/finance/orders', { params }) }
export function getTransactions(params: { page?: number; size?: number; type?: number }) { return request.get('/finance/transactions', { params }) }
