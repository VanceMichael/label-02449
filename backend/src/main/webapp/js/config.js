/**
 * 前端配置文件
 * 集中管理API端点、常量、配置项
 */

const AppConfig = {
    // API 端点配置
    API: {
        USER: 'user',
        STUDENT: 'student',
        CLASS: 'class',
        SUBJECT: 'subject',
        SCORE: 'score',
        SEMESTER: 'semester',
        PERMISSION: 'permission',
        LOG: 'log'
    },

    // 操作类型
    ACTION: {
        // 通用操作
        LIST: 'list',
        GET: 'get',
        ADD: 'add',
        UPDATE: 'update',
        DELETE: 'delete',
        
        // 用户操作
        LOGIN: 'login',
        LOGOUT: 'logout',
        CURRENT: 'current',
        RESET_PASSWORD: 'resetPassword',
        
        // 导出操作
        EXPORT: 'export',
        EXPORT_CSV: 'exportCsv',
        
        // 成绩操作
        STATISTICS: 'statistics',
        SEMESTERS: 'semesters',
        
        // 学期操作
        SET_CURRENT: 'setCurrent',
        
        // 权限操作
        MENUS: 'menus',
        USER_MENUS: 'userMenus',
        USER_MENU_IDS: 'userMenuIds',
        SAVE_MENUS: 'saveMenus',
        ASSIGNMENTS: 'assignments',
        ADD_ASSIGNMENT: 'addAssignment',
        DELETE_ASSIGNMENT: 'deleteAssignment',
        SCOPE: 'scope',
        
        // 其他
        ALL: 'all'
    },

    // 分页配置
    PAGINATION: {
        DEFAULT_PAGE: 1,
        DEFAULT_PAGE_SIZE: 10,
        PAGE_SIZE_OPTIONS: [10, 20, 50, 100]
    },

    // 性别配置
    GENDER: {
        MALE: 1,
        FEMALE: 2,
        TEXT: {
            1: '男',
            2: '女'
        }
    },

    // 用户角色
    ROLE: {
        ADMIN: 1,
        USER: 0,
        TEXT: {
            1: '管理员',
            0: '普通用户'
        }
    },

    // 用户状态
    STATUS: {
        ENABLED: 1,
        DISABLED: 0,
        TEXT: {
            1: '启用',
            0: '禁用'
        }
    },

    // 成绩范围
    SCORE: {
        MIN: 0,
        MAX: 150,
        LEVEL: {
            EXCELLENT: 90,  // 优秀
            GOOD: 80,       // 良好
            MEDIUM: 70,     // 中等
            PASS: 60        // 及格
        }
    },

    // HTTP 状态码
    HTTP_STATUS: {
        OK: 200,
        UNAUTHORIZED: 401,
        FORBIDDEN: 403,
        SERVER_ERROR: 500
    },

    // Toast 配置
    TOAST: {
        DURATION: 3000,
        POSITION: 'top-right'
    },

    // 模态框配置
    MODAL: {
        ANIMATION_DURATION: 300
    },

    // 表格配置
    TABLE: {
        EMPTY_TEXT: '暂无数据',
        LOADING_TEXT: '加载中...'
    },

    // 日期格式
    DATE_FORMAT: {
        DATE: 'YYYY-MM-DD',
        DATETIME: 'YYYY-MM-DD HH:mm:ss',
        TIME: 'HH:mm:ss'
    },

    // 文件导出
    EXPORT: {
        EXCEL_EXT: '.xlsx',
        CSV_EXT: '.csv',
        MAX_EXPORT_SIZE: 10000
    },

    // 验证规则
    VALIDATION: {
        USERNAME: {
            MIN_LENGTH: 2,
            MAX_LENGTH: 20,
            PATTERN: /^[a-zA-Z0-9_]+$/
        },
        PASSWORD: {
            MIN_LENGTH: 6,
            MAX_LENGTH: 20
        },
        PHONE: {
            PATTERN: /^1[3-9]\d{9}$/
        },
        STUDENT_NO: {
            PATTERN: /^\d+$/
        }
    },

    // 错误消息
    ERROR_MSG: {
        NETWORK_ERROR: '网络错误，请稍后重试',
        UNAUTHORIZED: '请先登录',
        FORBIDDEN: '您没有权限执行此操作',
        SERVER_ERROR: '服务器错误，请稍后重试',
        VALIDATION_ERROR: '数据验证失败',
        UNKNOWN_ERROR: '未知错误'
    },

    // 成功消息
    SUCCESS_MSG: {
        SAVE: '保存成功',
        DELETE: '删除成功',
        UPDATE: '更新成功',
        ADD: '新增成功',
        EXPORT: '导出成功',
        IMPORT: '导入成功'
    }
};

// 冻结配置对象，防止被修改
Object.freeze(AppConfig);
Object.freeze(AppConfig.API);
Object.freeze(AppConfig.ACTION);
Object.freeze(AppConfig.PAGINATION);
Object.freeze(AppConfig.GENDER);
Object.freeze(AppConfig.ROLE);
Object.freeze(AppConfig.STATUS);
Object.freeze(AppConfig.SCORE);
Object.freeze(AppConfig.HTTP_STATUS);
Object.freeze(AppConfig.TOAST);
Object.freeze(AppConfig.MODAL);
Object.freeze(AppConfig.TABLE);
Object.freeze(AppConfig.DATE_FORMAT);
Object.freeze(AppConfig.EXPORT);
Object.freeze(AppConfig.VALIDATION);
Object.freeze(AppConfig.ERROR_MSG);
Object.freeze(AppConfig.SUCCESS_MSG);
