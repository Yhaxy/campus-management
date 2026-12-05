# 校园管理系统（Campus Management System）

## 项目概述

本项目是软件工程导论课程的小组项目，旨在为高校师生开发一个**校园管理系统**，覆盖校园学习与日常生活中的高频场景。系统采用 B/S 架构，用户通过浏览器即可访问。项目按照 Scrum 流程进行迭代开发，使用 git 进行团队协作与版本管理。

**目标用户**：在校学生、教师、宿舍/后勤管理人员。

**开发流程**：需求分析（用户故事）→ 架构与 UI 设计 → 迭代开发（Sprint + Scrum 看板）→ 测试（单元测试/UI 测试/覆盖率统计）→ CI/CD（Jenkins/GitHub Actions）→ 容器化部署（Docker/Kubernetes）。

## 功能介绍

1. **用户管理**：学生、教师、管理员的注册、登录、角色权限管理，个人信息维护。
2. **课程管理与选课**：课程信息浏览、在线选课与退课、课表查询，选课人数与冲突校验。
3. **成绩管理**：教师录入与发布成绩，学生查询成绩并自动计算绩点（GPA），支持成绩单导出。
4. **校园活动管理**：活动发布、在线报名与签到、活动人数统计与提醒。
5. **宿舍管理**：宿舍分配与调换申请、住宿信息查询、报修申请与处理进度跟踪。
6. **校园通知公告**：通知的发布与分类浏览，重要事项的置顶与推送提醒。

## 小组成员

- Yhaxy（组长）

> 小组成员名单待补充。

## 文档

- **Sprint 1 看板**（Product Backlog / Sprint Backlog / In Progress / Done）：https://github.com/users/Yhaxy/projects/4
- 需求分析与用户故事：见 Sprint 看板 Product Backlog 列（含优先级与预计工作量）
- 架构设计与 UI 设计稿：见 `docs/` 目录
- Sprint 回顾与各类报告：见 `docs/` 目录
- **自动化测试**：`backend/`（JUnit 5 单元测试 32 个，JaCoCo 覆盖率 99% 指令 / 95% 分支；`mvn test` 运行并生成 `target/site/jacoco/index.html`）

## 运行与演示

**方式一：交互式命令行（推荐演示用）**

```bash
# 本机
cd backend
mvn -q package -DskipTests
java -jar target/campus-management-backend-1.0.0-SNAPSHOT.jar -i
```

启动后输入学号登录，进入主菜单：`1 选课 / 2 退课 / 3 课程列表 / 4 选课名单 / 5 录入成绩算 GPA / 6 登录信息 / 0 退出`。预置 4 门课程（容量较小，可演示「人数已满」「重复选课」等校验分支）。

**方式二：Docker（默认演示模式，输出 GPA 报告后退出，供 CI 冒烟验证）**

```bash
docker run --rm ghcr.io/yhaxy/campus-management:latest
```

`-i` 参数与 Docker 交互：`docker run -it --rm ghcr.io/yhaxy/campus-management:latest -i`
