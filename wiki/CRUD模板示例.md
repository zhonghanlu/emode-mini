# CRUD 模板示例

框架内置一套完整的 CRUD 示例 `DemoItem`（对应表 `ex_demo_item`），可直接用于对照分层规范或复制开发新业务。也可以使用 [代码生成器](代码生成器.md) 自动生成类似结构。

## 数据库表

`ex_demo_item` 定义在 `sql/migration/V1__baseline.sql`：

- `id` bigint 主键
- `name` 名称、`code` 编码（唯一校验）、`status` 状态、`sort` 排序、`remark` 备注
- 审计字段：`create_time`、`create_by`、`update_time`、`update_by`、`del_flag`

## 后端结构

沿用项目分层：Controller 在 `emode-app`，Biz 在 `emode-biz`，领域层在 `emode-example`。

```
emode-app/src/main/java/com/emode/web/controller/example/
└── DemoItemController.java              # /example/demo-item

emode-biz/src/main/java/com/emode/biz/example/
└── DemoItemBiz.java                     # 业务编排、事务、MapStruct 转换

emode-example/src/main/java/com/emode/example/demo/
├── entity/DemoItem.java                 # 继承 CommonEntity
├── mapper/DemoItemMapper.java           # BaseMapper<DemoItem>
├── mapperstruct/DemoItemStructMapper.java
├── model/dto/DemoItemDTO.java
├── model/query/DemoItemQuery.java       # 继承 PageQuery
├── model/request/DemoItemRequest.java   # 新增校验
├── model/edit/DemoItemEdit.java         # 修改（含 id）
├── model/vo/DemoItemVo.java
└── service/IDemoItemService.java + impl/DemoItemServiceImpl.java
```

### 示例接口

| 方法 | 路径 | 权限标识 | 操作日志 |
| --- | --- | --- | --- |
| POST | `/example/demo-item/add` | `example:demo:add` | 记录 |
| POST | `/example/demo-item/update` | `example:demo:edit` | 记录 |
| POST | `/example/demo-item/del` | `example:demo:remove` | 记录 |
| GET | `/example/demo-item/page` | `example:demo:query` | 不记录 |
| GET | `/example/demo-item/detail/{id}` | `example:demo:query` | 不记录 |
| POST | `/example/demo-item/upload` | `example:demo:add` | 记录（复用 `CommonFileBiz`） |

其中：

- 新增/修改会校验 `code` 唯一性（逻辑未删除数据内唯一）
- 删除为逻辑删除（`del_flag = Delete.YES`）
- 分页支持 `name`、`code` 模糊查询，`status` 精确查询，按 `sort` 升序、`createTime` 降序
- `upload` 演示复用统一文件上传能力（依赖 `emode-plugin-minio` + `CommonFileBiz`）

## 前端结构

- 列表页：`web/emode-web/src/views/example/demoItem/index.vue`
  - `PageWithSearch` + 搜索表单 + 新增按钮
  - `a-table` + `usePagination` 分页
  - 编辑/删除操作按钮，带 `v-hasPermi` 权限指令
- 新增/编辑弹窗：`web/emode-web/src/views/example/demoItem/AddOrUpdate.vue`
  - `a-modal` + `a-form` 表单校验
  - 编辑时调用详情接口回填
- 接口封装：`web/emode-web/src/api/example/demoItem/demoItem.ts`、`demoItem.d.ts`
- 动态路由：`web/emode-web/src/router/index.js` 中 `/example/demoItem/index`
- 菜单与按钮权限种子：`sql/migration/V1__baseline.sql` 中 `id = 8 / 132 / 1100~1103`

## 复制为新业务的步骤

1. 复制领域层结构（`entity`、`mapper`、`mapperstruct`、`model`、`service`）到目标包或新模块，替换 `DemoItem` 命名与表名、字段
2. 在 `emode-biz` 中编写 `XxxBiz`，在 `emode-app` 中编写 `XxxController`，替换接口路径与权限标识
3. 若新建独立 Maven 模块：
   - 在根 `pom.xml` 的 `<modules>` 与 `<dependencyManagement>` 中注册
   - 在 `emode-biz/pom.xml`（以及必要的 `emode-app/pom.xml`）引入依赖
   - 确认 `ModeApplication` 的 `scanBasePackages` 与 `@MapperScan` 能扫描新包
4. 如新增或不存在的字段校验（例如编码唯一），在 Service 实现中补充；通用 CRUD 也可直接用代码生成器生成
5. 在 `auth_permission` 补充目录/菜单/按钮权限数据
6. 前端在 `router/index.js` 的 `dynamicRoutes` 增加路由，在 `views/` 与 `api/` 新增页面与接口
7. 按钮权限使用 `v-hasPermi` 与 `PermissionKeysEnum`（或直接使用权限字符串）控制

## 提示

- 示例的 Biz 必须放在 `emode-biz`，Controller 放在 `emode-app`，领域层才放在独立模块（如 `emode-example`）
- 分页等查询接口不记录操作日志
- 生成的或手写的 Service 都遵循 `IDGenerator.next()` 主键、`CommonMybatisUtil.getById` 判空、逻辑删除的风格
