import request from '@/utils/request'

export function getWallet() { return request.get('/payment/wallet') }
export function getPayChannels() { return request.get('/payment/channels') }
export function queryOrderStatus(orderNo: string) { return request.get('/payment/orders/status', { params: { orderNo } }) }

export interface RechargeParams {
  amount: number
  channel: 'BALANCE' | 'WECHAT' | 'ALIPAY'
}
export function rechargeWallet(data: RechargeParams) { return request.post('/payment/wallet/recharge', data) }

export interface PurchaseParams {
  examId: number
  channel: 'BALANCE' | 'WECHAT' | 'ALIPAY'
}
export function purchaseExam(data: PurchaseParams) { return request.post('/payment/purchase', data) }

export function getMyOrders(params?: { page?: number; size?: number }) { return request.get('/payment/orders', { params }) }
export function refundOrder(orderId: number) { return request.post(`/payment/orders/${orderId}/refund`) }
