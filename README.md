# 门诊预约挂号系统

基于 Spring Boot、MyBatis-Plus、MySQL、Vue 3 和 Element Plus 的医院门诊预约挂号系统。系统实现从科室、医生、排班到预约、叫号、病历、处方、缴费和统计图表的门诊业务闭环。

## 功能模块

- 登录鉴权与角色权限：管理员、医生、患者
- 科室管理、医生管理、药品管理
- 排班管理：按日期和上午/下午维护号源，支持批量排班与停诊
- 在线预约：按科室、医生、日期时段分步预约
- 叫号队列：待就诊、就诊中、已完成、已过号
- 电子病历：医生填写主诉、现病史、诊断和医嘱
- 处方收费：药品明细、数量、单价、总额和缴费状态
- 统计图表：科室就诊量、预约趋势、医生工作量

## 技术栈

- 后端：Java 8、Spring Boot 2.7、MyBatis-Plus、JWT、Hutool、POI
- 前端：Vue 3、Vue Router、Pinia、Element Plus、Axios、ECharts、Vite
- 数据库：MySQL，初始化脚本位于 `db/init.sql`

## 运行方式

```bash
mysql -u root -p --default-character-set=utf8mb4 < db/init.sql
```

可通过环境变量覆盖数据库和 JWT 配置：

```env
DB_URL=jdbc:mysql://localhost:3306/clinic_appointment?useUnicode=true&characterEncoding=utf8&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai
DB_USERNAME=root
DB_PASSWORD=
JWT_SECRET=clinic-appointment-change-before-deploy
```

```bash
cd frontend
npm install
npm run build

cd ../backend
mvn spring-boot:run
```

访问地址：`http://localhost:8082/`

## 演示账号

初始化脚本提供管理员、医生和患者演示账号，默认演示密码为 `123456`。正式部署前请修改默认账号密码和 JWT 密钥。

## 核心实现

- 预约时使用数据库条件更新扣减剩余号源，避免并发超卖。
- 同一患者同一时段防重复预约。
- 取消预约时释放号源。
- 医生端支持叫号、过号、完成就诊。
- 病历、处方、缴费记录与具体挂号记录关联。
