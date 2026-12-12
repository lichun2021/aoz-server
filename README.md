# AOZ 服务端主干仓库 (aoz-server)

Java 8 + Maven 微服务集群源码（基于 2024.04.18 整理去重版）。

## 目录结构
- \ramework/\：底层共享框架（\doomsday-framework\）
- \maven-local-repo/\：已失效外部源的私有/历史依赖 JAR（\spymemcached\、\gexin\、\wxpay\、\lipay\ 等）
- \services/game-server/\：主游戏服（\DoomsdayServer1.0\，已补齐 \model.xml\ 与 2024.04.18 配置，修复 \create.sql\ 缺失逗号）
- \services/sso-server/\：单点登录服（\DoomsdaySSOServer1.0\）
- \services/payment-server/\：支付服（\DoomsdayPaymentServer\）
- \services/activity-server/\：活动服（\DoomsdayActivityServer\）
- \services/chat-server/\：聊天服（\SLGChatServer1.0.1\）
- \services/icon-server/\：头像服（\DoomsDayIconServer1.11\）
- \services/cross/\：9 个跨服战场微服务主干
- \services/ops/\：GM 后台（\gm-tool\）及合服、防沉迷、反外挂、机器人等辅助服务
- \deploy/\：本地管理脚本
