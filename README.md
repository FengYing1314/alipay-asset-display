<p align="center">
  <img src="docs/assets/icon.png" width="72" height="72" alt="支付宝资产显示修改图标" />
</p>

<h1 align="center">支付宝资产显示修改</h1>

<p align="center">在本机独立设置支付宝资产金额、收益和本年理财收益率的显示值。</p>

<p align="center">
  <a href="https://github.com/FengYing1314/alipay-asset-display/actions/workflows/ci.yml"><img src="https://github.com/FengYing1314/alipay-asset-display/actions/workflows/ci.yml/badge.svg" alt="Checks" /></a>
  <a href="https://github.com/FengYing1314/alipay-asset-display/releases/tag/v1.0.0"><img src="https://img.shields.io/badge/version-v1.0.0-0F766E" alt="v1.0.0 稳定发行版" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-0F766E" alt="MIT 许可证" /></a>
</p>

<p align="center">
  <a href="https://github.com/FengYing1314/alipay-asset-display/releases/tag/v1.0.0"><strong>下载 APK</strong></a> ·
  <a href="docs/usage.md">使用指南</a> ·
  <a href="#常见问题">常见问题</a> ·
  <a href="https://github.com/FengYing1314/alipay-asset-display/issues/new/choose">问题反馈</a>
</p>

基于 LSPosed API 102，仅改变本机显示文本、绘制副本和朗读描述，不改变真实资产、账户数据、网络响应或支付能力。

## 功能与边界

| 页面       | 资产金额                 | 收益与收益率（选填）             |
| ---------- | ------------------------ | -------------------------------- |
| 理财首页   | 总资产、余额宝、基金汇总 | 昨日收益                         |
| 总资产详情 | 总额、余额、余额宝、基金 | 昨日收益、月收益、本年理财收益率 |
| 余额宝详情 | 顶部总金额               | 累计收益                         |
| 基金持有页 | 顶部汇总                 | 昨日收益、持有收益、累计收益     |
| 余额详情   | 可用余额主金额           | —                                |

- 四项资产金额独立保存，总资产不会自动求和。八项选填值按页面分组，留空保留原显示，旧配置无需重填。
- 收益可填正数、负数或零，本年收益率填 `3.25` 表示 `3.25%`。涨跌颜色沿用支付宝原有样式。
- 隐藏状态优先，身份变化后不回放旧数字。单只基金明细、产品利率、跑赢排名、份额、冻结额和“今日更新”等提示保持原样。

## 兼容要求

| 项目    | 当前要求                                                 |
| ------- | -------------------------------------------------------- |
| Android | Android 9（API 28）及以上                                |
| 框架    | 支持 API 102 及远程配置能力的 LSPosed 环境               |
| 支付宝  | `12.12.36.8000`（`212370`）、`12.12.66.8000`（`212610`） |
| 页面    | 已适配的页面结构与资源版本                               |

**支付宝 `12.12.66.8000` 需要包含本次修复的[开发构建](#获取-actions-构建包)或自行构建当前源码。** 已发布的 `v1.0.0` 仅支持 `12.12.36.8000`。Debug 包无法直接覆盖正式发行包。

支付宝版本相同也可能因页面资源更新而不再匹配。未知版本、未知结构或无法唯一识别的页面保持原样；具体资源版本见 [兼容条件](docs/verification.md#兼容条件)。

## 使用与安装

1. 新版适配和选填项请使用[开发构建](#获取-actions-构建包)。如需历史稳定版，可从 [v1.0.0 正式发布页](https://github.com/FengYing1314/alipay-asset-display/releases/tag/v1.0.0) 下载。切换签名前阅读 [更新与签名](docs/usage.md#更新与签名)。
2. 在 LSPosed 中启用“支付宝资产显示修改”，作用域勾选 **支付宝**。
3. 完全退出并重新打开支付宝，使模块随新进程加载。
4. 打开模块设置，确认框架连接，填写四项金额，需要时展开对应页面填写收益。打开页顶开关，点击 **保存配置**。
5. 重新进入目标页面，核对显示结果、隐藏与恢复，以及其他字段是否保持原样。

“已保存”表示框架确认配置写入，目标页面是否应用还需实际查看。完整步骤、金额格式、停用及恢复方式见 [使用指南](docs/usage.md)。

### 获取正式发行版

[Release 页面](https://github.com/FengYing1314/alipay-asset-display/releases/tag/v1.0.0) 提供 APK、`SHA256SUMS` 和 `SIGNING-CERTIFICATE.txt`，分别用于安装、核对文件完整性和核对发行签名证书指纹。仓库也保留 [发行证书信息](SIGNING-CERTIFICATE.txt)，操作方法见 [下载与校验](docs/usage.md#下载与校验)。

从 v1.0.0 起，正式 Release 使用固定发行密钥。历史 v0.1.0 和 Actions 构建仍为 Debug 签名，不能直接覆盖迁移到新 Release 签名；请先记录配置，再按 [迁移说明](docs/usage.md#更新与签名) 自行处理已有安装。

### 获取 Actions 构建包

需要更新的开发构建时，可从成功的 [Checks 运行](https://github.com/FengYing1314/alipay-asset-display/actions/workflows/ci.yml) 下载 Debug APK；需要登录 GitHub，产物保留 7 天。这些包不使用正式发行签名，不能直接覆盖 Release 安装。[获取步骤与限制](docs/usage.md#获取-actions-构建包)。

### 从旧包名迁移

旧包名 `io.github.fengying.alipaydisplaydemo` 与当前包名 `io.github.fengying.alipaydisplay` 是两个独立应用，配置不会自动继承。请按 [迁移步骤](docs/usage.md#从旧包名迁移) 记录配置、停用旧模块并重新启用新模块。

## 常见问题

**需要 LSPosed 吗？** 需要支持 API 102 及远程配置能力的框架。单独安装 APK 不会让目标页面生效。

**保存成功，页面为什么没有变化？** 依次检查作用域、支付宝版本和进程是否已重启，再重新进入目标页面。页面资源或结构不匹配时也会保持原样，详见 [排错步骤](docs/usage.md#常见问题)。

**如何恢复原来的显示？** 在模块设置关闭页顶开关并保存，再重新进入目标页面。也可在 LSPosed 停用模块后完全退出并重新打开支付宝，详见 [停用与恢复](docs/usage.md#停用与恢复)。

**可以修改真实余额或付款金额吗？** 不可以。模块只调整指定位置的本机显示，不改变真实资产和支付能力。

## 开发与构建

使用仓库自带 Gradle wrapper 和锁定依赖。工具版本、构建命令、APK 输出位置和离线检查见 [贡献指南](CONTRIBUTING.md#开发环境)。

- [架构说明](docs/architecture.md)：模块职责、配置链路、应用标识与资源布局。
- [验证与诊断](docs/verification.md)：已验证范围、兼容条件及设备排查方法。
- [变更记录](CHANGELOG.md)：版本变化与迁移说明。

## 参与项目

使用问题和兼容反馈请提交 [Issue](https://github.com/FengYing1314/alipay-asset-display/issues/new/choose)，附上版本、复现步骤和预期结果。请使用合成或脱敏信息，不上传真实金额、账户信息、完整 URL、设备转储或签名材料。

欢迎通过 [贡献指南](CONTRIBUTING.md) 参与文档、问题复现与代码改进；参与交流请遵守 [行为准则](CODE_OF_CONDUCT.md)。涉及漏洞或隐私的问题按 [安全政策](SECURITY.md) 报告。

## 许可证

项目采用 [MIT 许可证](LICENSE)，第三方依赖保留其原许可证，见 [第三方声明](THIRD_PARTY_NOTICES.md)。本项目与支付宝及其关联主体没有隶属或背书关系，相关应用及商标归各自权利人所有。
