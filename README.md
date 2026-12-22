# Restful Fast Request

- [简体中文](./README.zh_CN.md)
- Version before v2022.1.4

<a href="https://www.jetbrains.com"><img src="https://resources.jetbrains.com/storage/products/company/brand/logos/jb_beam.svg" width="10%" /></a>
<a href="https://www.jetbrains.com/idea"><img src="https://resources.jetbrains.com/storage/products/company/brand/logos/IntelliJ_IDEA_icon.svg" width="10%" /></a>

[![Slack](https://img.shields.io/static/v1?label=Slack&message=Restful-Fast-Request&logo=slack&color=38B580)](https://join.slack.com/t/restfulfastrequest/shared_invite/zt-1we57vum8-TALhTHI2uNmPF2bx1NDyWw)
[![Twitter](https://img.shields.io/static/v1?label=Twitter&message=FastRequest666&logo=twitter&color=FC8D34)](https://twitter.com/FastRequest666)
[![Telegram](https://img.shields.io/static/v1?label=Telegram&message=Restful%20Fast%20Request&logo=telegram&color=32CD32)](https://t.me/restful_fast_request)
[![](https://badgen.net/badge/Github/fast-request/21D789?icon=github)](https://github.com/dromara/fast-request)
[![](https://img.shields.io/static/v1?label=Gitee&message=fast-request&color=FF318C&logo=gitee)](https://gitee.com/dromara/fast-request)
[![](https://img.shields.io/static/v1?label=AtomGit_G-Star&message=fast-request&color=DA203E&logo=AtomGit)](https://atomgit.com/dromara/fast-request)

[![JetBrains Plugins][plugin-img]][plugin]
![Version](https://img.shields.io/jetbrains/plugin/v/16988?logo=IntelliJ%20IDEA)
![Downloads](https://img.shields.io/jetbrains/plugin/d/16988?color=FE2857)
![Rating](https://img.shields.io/jetbrains/plugin/r/rating/16988)
![License](https://img.shields.io/github/license/dromara/fast-request?color=087CFA)
[![OSCS Status](https://www.oscs1024.com/platform/badge/dromara/fast-request.svg?size=small)](https://www.oscs1024.com/project/dromara/fast-request?ref=badge_small)

[**Restful Fast Request**][plugin] is the IDEA version of Postman. It is a powerful RESTful API toolkit plugin (HTTP client) that helps you quickly generate URLs and params from existing methods.

`Plugin = API debug tool + API manager tool + API search tool`

It has a beautiful interface to compose requests, inspect server responses, store your API requests and export API requests. The plugin helps you debug requests right inside the IntelliJ IDEA window.

Compared with the HTTP Client, Restful Fast Request not only has the built-in functions of the HTTP Client, but also provides a friendly, easy-to-understand and intuitive interface, which makes it more convenient and simple for users to debug APIs. At the same time, various types of parameters also provide different customization methods to make it more flexible. It also integrates additional features such as search, Postman integration, Swagger support, and so on.

## Supported Frameworks

- Spring framework (Spring MVC / Spring Boot)
- JAX-RS

## Purpose

The purpose of the plugin is to simplify development and improve efficiency. Our vision is to become the best partner of IDEA, just like Contra's 1P, 2P, base-friend collocation, and double the efficiency.

## Documentation

- [中文文档](https://api-buddy.cn)
- [English Document](https://api-buddy.com/en)

## Features

- API navigate tree
- SearchEveryWhere for API
- APIs export to Postman
- Generate URL and parameters in one click
- Send request to debug API (supports modifying the generated parameters)
- Domain customization and switching
- Custom parameter parse
- String generation strategy
- Save API
- Manage APIs (search filter, modify API name)
- One-click locate the API saved in history and jump back to the method
- API to curl
- Automatically associate APIs to module groups
- Built-in JSON parameter editor

## Screenshots

**Send request**

![Send request](./screenshot/example.gif)

**SearchEveryWhere for API**

![SearchEveryWhere for API](./docs/.vuepress/public/img/searchEveryWhere.gif)

**Send and download**

![Send and download](./screenshot/downloadFile.gif)

**API management**

![API management](./screenshot/apis_hd.png)

**API navigate**

![API navigate](./screenshot/apinav.gif)

**API export to Postman**

![API export to Postman](./docs/.vuepress/public/img/export2postman.gif)

**API list preview**

![API list preview](./docs/.vuepress/public/img/apiPreview.gif)

## Install

**Using the IDE plugin system**

1. Open <kbd>Preferences</kbd> (<kbd>Settings</kbd> on Windows/Linux) > <kbd>Plugins</kbd> > <kbd>Browse repositories...</kbd>
2. Search for "Restful Fast Request" and click <kbd>Install Plugin</kbd>

![Install from the plugin marketplace](./screenshot/download.png)

## Documentation Optimization

We welcome contributions to the documentation at [api-buddy.com](https://api-buddy.com/en/). The source is in [docs](./docs) and uses [vuepress-theme-hope](https://theme-hope.vuejs.press/). Chinese pages are in `docs/`, and their English counterparts are in `docs/en/`. Update both versions when changing shared instructions.

Use the same environment as the [documentation CI workflow](./.github/workflows/docs-test.yml):

- Node.js 22
- pnpm 10.5.2, as pinned in [package.json](./package.json)

Run the following commands from the repository root to install dependencies and preview the documentation:

```sh
pnpm install --frozen-lockfile
pnpm docs:dev
```

Open the local URL printed in the terminal. Stop the preview with `Ctrl+C`.

Before opening a pull request, run the same build check as CI:

```sh
pnpm docs:build
```

The generated site is written to `docs/.vuepress/dist/`. Do not include generated files in the pull request.

## Contributors

[Mister-Hope](https://github.com/Mister-Hope), author of [vuepress-theme-hope](https://vuepress-theme-hope.github.io/v2/)

## Contributing

Contributions are welcome! Feel free to open an issue to report a bug or suggest a feature, and submit a pull request with your changes.

[latest-release]: https://github.com/dromara/fast-request/releases/latest
[plugin]: https://plugins.jetbrains.com/plugin/16988
[plugin-img]: https://img.shields.io/badge/plugin-Restful_Fast_Request-x.svg?logo=IntelliJ%20IDEA
