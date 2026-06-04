# Quest-Cert 微信小程序部署上线指南

## 一、前置条件

| 条件 | 说明 | 获取方式 |
|------|------|----------|
| 小程序账号 | 已注册并认证的微信小程序 | [mp.weixin.qq.com](https://mp.weixin.qq.com) |
| AppID | 小程序唯一标识 | 公众平台 → 开发管理 → 开发设置 |
| AppSecret | 小程序密钥 | 同上（重置后只显示一次，妥善保管） |
| 后端域名 | 已备案 + HTTPS 的域名 | 如 `https://api.your-domain.com` |
| 微信开发者工具 | 本地调试开发 | [下载地址](https://developers.weixin.qq.com/miniprogram/dev/devtools/download.html) |

## 二、微信公众平台配置

### 2.1 配置服务器域名

登录 [微信公众平台](https://mp.weixin.qq.com) → 开发管理 → 开发设置 → 服务器域名：

| 类型 | 域名 |
|------|------|
| request 合法域名 | `https://api.your-domain.com` |
| uploadFile 合法域名 | `https://api.your-domain.com`（如需文件上传） |

> ⚠️ 每月最多修改 5 次，请一次性配好！

### 2.2 配置业务域名（可选）

如果小程序内嵌 web-view 页面，需要配置：
- 开发管理 → 开发设置 → 业务域名

### 2.3 获取 AppID 和 AppSecret

- 开发管理 → 开发设置 → AppID（复制）
- 开发管理 → 开发设置 → AppSecret（点击重置生成）

## 三、后端配置

### 3.1 环境变量

在服务器 `.env` 文件中配置：

```bash
# 微信小程序
WECHAT_MINI_APP_ID=wx1234567890abcdef    # 替换为你的 AppID
WECHAT_MINI_APP_SECRET=your_app_secret   # 替换为你的 AppSecret
```

### 3.2 后端接口地址

小程序所有请求走 `/api/mini/*` 路径。确保后端 Nginx 配置中该路径正常代理：

```nginx
location /api/mini/ {
    proxy_pass http://backend:8080/api/mini/;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
}
```

### 3.3 安全配置确认

- `/api/mini/login` 和 `/api/mini/register` 已在 Security 白名单（无需 Token）
- 其他小程序接口需要 JWT Token（请求头 `Authorization: Bearer xxx`）

## 四、小程序代码配置

### 4.1 修改 API 地址

编辑 `miniprogram/app.js`：

```javascript
App({
  globalData: {
    baseUrl: 'https://api.your-domain.com/api/mini',  // 改为你的域名
    token: ''
  },
  // ...
})
```

### 4.2 修改 project.config.json

```json
{
  "appid": "wx1234567890abcdef",  // 替换为你的 AppID
  "projectname": "quest-cert-mini",
  // ...
}
```

### 4.3 替换 TabBar 图标

将 `miniprogram/static/` 下的占位图标替换为正式设计稿：

| 文件名 | 尺寸 | 说明 |
|--------|------|------|
| tab-exam.png | 81×81 px | 考试 Tab 默认图标 |
| tab-exam-active.png | 81×81 px | 考试 Tab 选中图标 |
| tab-score.png | 81×81 px | 成绩 Tab 默认图标 |
| tab-score-active.png | 81×81 px | 成绩 Tab 选中图标 |
| tab-my.png | 81×81 px | 我的 Tab 默认图标 |
| tab-my-active.png | 81×81 px | 我的 Tab 选中图标 |

> 图标要求：PNG 格式，不超过 40KB，建议使用线性图标

## 五、本地开发调试

### 5.1 微信开发者工具

1. 下载安装 [微信开发者工具](https://developers.weixin.qq.com/miniprogram/dev/devtools/download.html)
2. 登录微信开发者工具
3. 导入项目 → 选择 `miniprogram/` 目录 → 填入 AppID
4. 在项目设置中勾选「不校验合法域名」（开发时）

### 5.2 开发环境连接本地后端

修改 `app.js` 中的 baseUrl：

```javascript
baseUrl: 'http://localhost:8080/api/mini',  // 本地开发
```

在开发者工具中勾选：设置 → 项目设置 → ☑️ 不校验合法域名、web-view（业务域名）、TLS 版本以及 HTTPS 证书

### 5.3 调试流程

```
1. 启动后端: cd backend && mvn spring-boot:run
2. 打开微信开发者工具，导入 miniprogram/ 目录
3. 模拟器中测试登录、考试、支付等功能
4. 真机调试：开发者工具 → 真机调试 → 扫码
```

## 六、发布上线

### 6.1 提交审核

1. 微信开发者工具 → 上传代码（填写版本号和描述）
2. 登录公众平台 → 版本管理 → 开发版本 → 提交审核

### 6.2 审核注意事项

| 注意点 | 说明 |
|--------|------|
| 类目选择 | 教育 → 在线教育（需要资质） |
| 资质要求 | 在线教育类需要《信息网络传播视听节目许可证》或教育部门批文 |
| 登录方式 | 必须支持微信快捷登录，不能强制账号密码登录 |
| 支付功能 | 如使用微信支付需要开通小程序支付（商户平台关联小程序） |
| 隐私协议 | 需要在小程序中展示隐私政策 |
| 用户协议 | 注册时需要用户同意用户协议 |

### 6.3 审核通过后

公众平台 → 版本管理 → 审核版本 → 发布

### 6.4 灰度发布（可选）

发布时可选择：
- 全量发布
- 按比例灰度（5%/20%/50%/100%）

## 七、小程序支付配置（微信支付）

如果需要在小程序内直接微信支付（不走余额）：

### 7.1 开通小程序支付

1. 登录 [微信商户平台](https://pay.weixin.qq.com)
2. 产品中心 → 开通 JSAPI 支付
3. 产品中心 → AppID 账号管理 → 关联小程序 AppID

### 7.2 后端实现小程序 JSAPI 支付

当前系统支持 Native 扫码支付（PC端）。小程序需要使用 JSAPI 支付方式，需要额外实现：

```java
// WechatPayService 中添加 JSAPI 下单方法
public Map<String, String> createJsapiOrder(String orderNo, String description, 
                                              BigDecimal amount, String openId) {
    // 调用微信 JSAPI 下单接口
    // 返回 timeStamp, nonceStr, package, signType, paySign
    // 前端用 wx.requestPayment(params) 调起支付
}
```

小程序端调起支付：
```javascript
wx.requestPayment({
  timeStamp: res.data.timeStamp,
  nonceStr: res.data.nonceStr,
  package: res.data.package,
  signType: 'RSA',
  paySign: res.data.paySign,
  success(res) { /* 支付成功 */ },
  fail(res) { /* 支付失败 */ }
})
```

> 当前版本使用「余额支付」模式（先充值到平台，再购买考试），如需直接微信支付购买，需要补充 JSAPI 支付逻辑。

## 八、运维监控

### 8.1 小程序后台数据

公众平台 → 统计 → 可查看：
- 日活用户 / 新增用户
- 访问页面路径分析
- 用户留存

### 8.2 错误监控

公众平台 → 开发管理 → 运维中心：
- JS 错误日志
- 接口请求成功率
- 性能数据

### 8.3 版本回退

如发布后发现严重 Bug：
- 公众平台 → 版本管理 → 可回退到上一版本（24h 内）

## 九、目录结构总览

```
miniprogram/
├── app.js                    # 全局逻辑（初始化、登录态检查）
├── app.json                  # 全局配置（页面列表、TabBar、窗口样式）
├── app.wxss                  # 全局样式
├── project.config.json       # 项目配置（AppID）
├── sitemap.json              # 索引配置
├── utils/
│   └── request.js            # HTTP 请求封装（自动 Token、401 跳转）
├── static/                   # TabBar 图标
└── pages/
    ├── login/                # 登录/注册（微信快捷登录 + 账号密码）
    ├── exam-list/            # 考试列表（显示价格、购买、开始考试）
    ├── exam-take/            # 在线答题（倒计时、自动保存、切屏检测）
    ├── exam-result/          # 考试结果详情（逐题对比答案）
    ├── my-records/           # 我的成绩（历次考试记录列表）
    ├── wrong-questions/      # 错题本（错题详情 + 解析）
    ├── wallet/               # 我的钱包（余额、充值、交易记录）
    └── index/                # 个人中心（用户信息、功能入口、退出）
```

## 十、常见问题

| 问题 | 解决方案 |
|------|----------|
| 请求报 `request:fail url not in domain list` | 公众平台配置 request 合法域名 |
| 真机调试正常，预览/体验版报错 | 检查是否用了 localhost，改为正式域名 |
| `wx.login` 获取不到 code | 检查是否在开发者工具中模拟，真机需要网络正常 |
| 审核被拒：类目不对 | 选择「教育-在线教育」类目 |
| 审核被拒：强制登录 | 首页（考试列表）应允许浏览不强制登录，点击开始考试时再要求登录 |
| 支付失败 | 检查商户号是否关联了小程序 AppID |
