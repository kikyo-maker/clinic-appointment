# 医院门诊预约挂号管理系统

软件工程课程设计。五人小组围绕门诊号源管理完成需求分析、概要设计、详细设计、UML 建模和原型验证，最终提交一份设计报告 PDF。

**从这里开始**　[五人分工](docs/00-项目管理/分工安排.md) · [三次会议分工](docs/00-项目管理/三次会议分工.md) · [统一业务规则](docs/00-项目管理/业务规则.md) · [Git 协作步骤](docs/00-项目管理/协作规范.md)

[五人最终分工与三次会议计划（PDF）](docs/00-项目管理/五人最终分工与三次会议计划.pdf) · [可编辑版（Word）](docs/00-项目管理/五人最终分工与三次会议计划.docx)

## 设计问题

同一时段只剩一个号，两位患者同时提交预约。如何确保只有一张挂号单生效？如果成功者取消预约，医生又同时叫号，系统怎样避免重复释放号源？

围绕这一场景，管理员维护排班，患者查号、预约、取消并查询记录，医生处理候诊、叫号、过号与重叫。病历、收费和自动候补不在本次设计范围内。

## 分工与交付

|成员|任务目录|个人分支|交付重点|
|---|---|---|---|
|A|[01-概要设计](docs/01-概要设计/README.md)|`docs/architecture`|架构包图、接口表、合稿|
|B|[02-需求分析](docs/02-需求分析/README.md)|`docs/requirements`|六份用例规约、用例图、两张活动图|
|C|[03-静态建模](docs/03-静态建模/README.md)|`docs/modeling`|两张类图、状态图、数据字典|
|D|[04-动态建模](docs/04-动态建模/README.md)|`docs/interaction`|三张顺序图、通信图、异常处理|
|E|[05-原型与验证](docs/05-原型与验证/README.md)|`docs/prototype`|五张原型、追踪表、至少十二条检查案例|

## 如何参与

1. 接受协作者邀请，克隆本仓库或更新本地 `main`。从最新的 `main` 创建个人分支。
2. 进入上表目录填写 Markdown 模板，附可编辑图源和 PNG，用 UC01 至 UC06 串联需求、模型与检查案例。无需部署系统。
3. 向 **kikyo-maker/clinic-appointment 的 main** 提交合并请求。B 与 E、C 与 D 互审，A 统筹合并。
4. 组长汇总[会议纪要](docs/06-会议记录/会议纪要模板.md)和[最终报告](docs/07-最终报告/报告模板.md)，计划于 2027 年 1 月 8 日提交。

> 这是公开仓库。两份模板先复制改名再填写，副本留在各自目录。姓名学号、线下照片、实际报告、凭据及真实患者资料不得公开提交。

## 参考实现

本仓库 Fork 自 [yishuo299/clinic-appointment](https://github.com/yishuo299/clinic-appointment)。原项目代码保留供分析，课程成果集中在 `docs/`。请把源码行为、小组拟议规则和实际测试结果分开记录。

- [后端预约服务](backend/src/main/java/com/grad/clinic/service/AppointmentService.java) 供核对预约、取消和状态变更。
- [前端预约页面](frontend/src/views/AppointmentBooking.vue) 供核对页面流程。
- [数据库初始化脚本](db/init.sql) 供核对字段与关系。
- [原项目 README](https://github.com/yishuo299/clinic-appointment/blob/a4fe71ab33289ed80c4287e1af28e36efaf4ffdf/README.md) 保留原运行说明。

## 课程验收

合稿前按[八讲课件对照表](docs/00-项目管理/课件对照.md)检查图表与用例之间的对应关系。
