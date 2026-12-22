# Restful Fast Request

- [English](./README.md)
- Version before v2022.1.4

<a href="https://www.jetbrains.com"><img src="https://resources.jetbrains.com/storage/products/company/brand/logos/jb_beam.svg" width="10%" /></a>
<a href="https://www.jetbrains.com/idea"><img src="https://resources.jetbrains.com/storage/products/company/brand/logos/IntelliJ_IDEA_icon.svg" width="10%" /></a>
<a href="https://gitee.com/dromara/fast-request"><img src="https://gitee.com/dromara/fast-request/widgets/widget_3.svg" width="15%" alt="Fork me on Gitee" /></a>

[![Slack](https://img.shields.io/static/v1?label=Slack&message=Restful-Fast-Request&logo=slack&color=38B580)](https://join.slack.com/t/restfulfastrequest/shared_invite/zt-1we57vum8-TALhTHI2uNmPF2bx1NDyWw)
[![Twitter](https://img.shields.io/static/v1?label=Twitter&message=FastRequest666&logo=twitter&color=FC8D34)](https://twitter.com/FastRequest666)
[![](https://badgen.net/badge/Github/fast-request/21D789?icon=github)](https://github.com/dromara/fast-request)
[![](https://img.shields.io/static/v1?label=Gitee&message=fast-request&color=FF318C&logo=gitee)](https://gitee.com/dromara/fast-request)
[![](https://img.shields.io/static/v1?label=AtomGit_G-Star&message=fast-request&color=DA203E&logo=AtomGit)](https://atomgit.com/dromara/fast-request)
[![Slack](https://img.shields.io/badge/Slack-%23Fast--Request-DD1265?logo=Slack)](https://fastrequest.slack.com)
[![OSCS Status](https://www.oscs1024.com/platform/badge/dromara/fast-request.svg?size=small)](https://www.oscs1024.com/project/dromara/fast-request?ref=badge_small)

[![JetBrains Plugins][plugin-img]][plugin]
![Version](https://img.shields.io/jetbrains/plugin/v/16988?logo=IntelliJ%20IDEA)
![Downloads](https://img.shields.io/jetbrains/plugin/d/16988?color=FE2857)
![License](https://img.shields.io/github/license/dromara/fast-request?color=087CFA)

[**Restful Fast Request**][plugin] 是 IDEA 版 Postman，一个强大的 RESTful API 工具包插件（HTTP 客户端），可以根据已有的方法帮助你快速生成 URL 和参数。

`Restful Fast Request = API 调试工具 + API 管理工具 + API 搜索工具`

它提供友好的界面来完成请求、检查服务端响应、保存和导出 API 请求，帮助你在 IDEA 界面内更快、更高效地调试 API。

对比 HTTP Client，Restful Fast Request 不仅拥有其内置功能，还提供了友好、易懂、直观的界面，让调试 API 更加方便简洁。同时各类参数也提供了不同的定制方式，使用更加灵活；此外还集成了搜索、Postman 集成、Swagger 支持等扩展功能。

## 支持的框架

- Spring 系列框架（Spring MVC / Spring Boot）
- JAX-RS

## 宗旨

插件的宗旨是为简化开发、提高效率而生。我们的愿景是成为 IDEA 最好的搭档，就像魂斗罗中的 1P、2P，基友搭配，效率翻倍。

## 文档

- [中文文档](https://api-buddy.cn)
- [English Document](https://api-buddy.com/en/)

## 群聊

[https://api-buddy.cn/guide/concatGroup.html](https://api-buddy.cn/guide/concatGroup.html)

为更快速地回复问题，可以加入微信群，同时也可以一起探讨技术问题。

| ![微信技术群](./docs/.vuepress/public/img/wechatGroup.png) |
| ---------------------------------------------------------- |
| 如果扫码失败请直接搜微信号 FastRequest99                   |

## 功能

- API 导航树
- SearchEveryWhere 搜索 API
- API 导出到 Postman
- 一键生成 URL 和参数
- 发送请求调试 API（支持修改生成的参数）
- 域名定制及切换
- 自定义参数解析
- 字符串生成策略化
- 保存 API
- 管理 API（搜索过滤、修改 API 名称）
- 一键定位历史保存的 API 并跳转到对应方法
- API 转 curl
- 自动将 API 关联到模块分组
- 内置 JSON 参数编辑器

## 截图

**发送请求**

![发送请求](./screenshot/example.gif)

**SearchEveryWhere 搜索 API**

![SearchEveryWhere 搜索 API](./docs/.vuepress/public/img/searchEveryWhere.gif)

**下载文件**

![下载文件](./screenshot/downloadFile.gif)

**API 管理**

![API 管理](./screenshot/apis_hd.png)

**API 导航**

![API 导航](./screenshot/apinav.gif)

**API 导出到 Postman**

![API 导出到 Postman](./docs/.vuepress/public/img/export2postman.gif)

**API 一览表**

![API 一览表](./docs/.vuepress/public/img/apiPreview.gif)

## 安装

**插件市场安装**

1. 打开 <kbd>Preferences</kbd>（<kbd>Settings</kbd>）> <kbd>Plugins</kbd> > <kbd>Browse repositories...</kbd>
2. 搜索 "Restful Fast Request"，点击 <kbd>Install</kbd>

![插件市场安装](./screenshot/download.png)

## 文档优化

欢迎开发者帮忙优化 [api-buddy.cn](https://api-buddy.cn) 的文档内容。文档源码位于 [docs](./docs) 目录，使用 [vuepress-theme-hope](https://theme-hope.vuejs.press/zh/) 主题。中文页面位于 `docs/`，对应的英文页面位于 `docs/en/`。修改通用说明时，请同步更新中英文版本。

请使用与 [文档 CI 工作流](./.github/workflows/docs-test.yml) 一致的环境：

- Node.js 22
- pnpm 10.5.2，版本固定在 [package.json](./package.json) 中

在仓库根目录执行以下命令，安装依赖并预览文档：

```sh
pnpm install --frozen-lockfile
pnpm docs:dev
```

打开终端输出的本地访问地址，使用 `Ctrl+C` 停止预览。

提交 PR 前，请执行与 CI 相同的构建检查：

```sh
pnpm docs:build
```

生成的站点位于 `docs/.vuepress/dist/`，请勿将生成文件包含在 PR 中。

## 特别鸣谢

[vuepress-theme-hope 主题](https://vuepress-theme-hope.github.io/v2/)作者 [Mister-Hope](https://github.com/Mister-Hope) 提供文档支持

OsChina、Gitee 为 Restful Fast Request 提供宣传、托管等服务

[![](./screenshot/org/gitee.svg)](https://gitee.com)
[![](./screenshot/org/OSChina.svg)](https://www.oschina.net)

[latest-release]: https://github.com/dromara/fast-request/releases/latest
[plugin]: https://plugins.jetbrains.com/plugin/16988
[plugin-img]: https://img.shields.io/badge/plugin-Restful_Fast_Request-x.svg?logo=IntelliJ%20IDEA
