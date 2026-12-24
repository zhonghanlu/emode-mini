export const PAGE_SIZE_DEFAULT = 10

export const VUE_REQUEST_OPTIONS_DEFAULT = {
  manual: true,
  pagination: {
    currentKey: 'pageNum',
    pageSizeKey: 'pageSize',
    totalKey: 'total',
    totalPageKey: 'pages',
  },
  debounceInterval: 300,
}

/** 版权信息（按项目需要自行修改） */
export const COPYRIGHT = {
  year: '2026',
  author: 'emode-framework',
  content: '',
}

/** 表单两列的标签宽度 */
export const FOMR_ITEM_LABEL_COL = { span: 6 }
/** 表单两列的内容宽度 */
export const FOMR_ITEM_WRAPPER_COL = { span: 18 }
/** 表单单列的标签宽度 */
export const FOMR_ITEM_LABEL_COL_LARGE = { span: 3 }
/** 表单单列的内容宽度 */
export const FOMR_ITEM_WRAPPER_COL_LARGE = { span: 21 }

/** 首次登录强制修改初始密码页面 */
export const FORCE_PASSWORD_PATH = '/system/user/profile'

/** 首次登录强制修改初始密码路由参数 */
export const FORCE_PASSWORD_QUERY = { forcePwd: '1' }

/** 权限标识（与后端 @SaCheckPermission / 权限菜单 permissions 保持一致） */
export enum PermissionKeysEnum {
  /** 用户新增 */
  SYSTEM_USER_ADD = 'system:user:add',
  /** 用户修改 */
  SYSTEM_USER_EDIT = 'system:user:edit',

  /** 角色新增 */
  SYSTEM_ROLE_ADD = 'system:role:add',
  /** 角色修改 */
  SYSTEM_ROLE_EDIT = 'system:role:edit',
  /** 角色删除 */
  SYSTEM_ROLE_REMOVE = 'system:role:remove',

  /** 权限新增 */
  SYSTEM_AUTH_ADD = 'system:auth:add',
  /** 权限修改 */
  SYSTEM_AUTH_EDIT = 'system:auth:edit',
  /** 权限删除 */
  SYSTEM_AUTH_REMOVE = 'system:auth:remove',

  /** 配置新增 */
  SYSTEM_CONFIG_ADD = 'system:config:add',
  /** 配置修改 */
  SYSTEM_CONFIG_EDIT = 'system:config:edit',
  /** 配置删除 */
  SYSTEM_CONFIG_REMOVE = 'system:config:remove',

  /** 文件新增 */
  SYSTEM_FILE_ADD = 'system:file:add',
  /** 文件查看 */
  SYSTEM_FILE_DETAIL = 'system:file:detail',
  /** 文件删除 */
  SYSTEM_FILE_REMOVE = 'system:file:remove',

  /** 站内信发送 */
  SYSTEM_NOTICE_ADD = 'system:notice:add',
  /** 站内信查看 */
  SYSTEM_NOTICE_DETAIL = 'system:notice:detail',

  /** 代码生成查询 */
  SYSTEM_GEN_QUERY = 'system:gen:query',
  /** 代码生成下载 */
  SYSTEM_GEN_DOWNLOAD = 'system:gen:download',

  /** CRUD 模板示例 */
  EXAMPLE_DEMO_ADD = 'example:demo:add',
  EXAMPLE_DEMO_EDIT = 'example:demo:edit',
  EXAMPLE_DEMO_REMOVE = 'example:demo:remove',
}
