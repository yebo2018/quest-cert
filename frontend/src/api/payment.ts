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

// ===== 超级管理员：支付渠道配置 =====
export interface WechatPayConfig {
  enabled: boolean
  wxAppId?: string
  wxMchId?: string
  wxApiV3Key?: string
  wxSerialNumber?: string
  wxPrivateKey?: string
  notifyUrl?: string
}
export interface AlipayConfig {
  enabled: boolean
  aliAppId?: string
  aliPrivateKey?: string
  aliPublicKey?: string
  aliGateway?: string
  notifyUrl?: string
  returnUrl?: string
}
export function getWechatConfig() { return request.get('/admin/pay-config/wechat') }
export function getAlipayConfig() { return request.get('/admin/pay-config/alipay') }
export function saveWechatConfig(data: WechatPayConfig) { return request.put('/admin/pay-config/wechat', data) }
export function saveAlipayConfig(data: AlipayConfig) { return request.put('/admin/pay-config/alipay', data) }
export function getPayConfigStatus() { return request.get('/admin/pay-config/status') }
