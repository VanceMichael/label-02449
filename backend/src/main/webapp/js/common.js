// 通用工具函数
// 依赖: config.js (必须先加载)

// 获取登录页完整 URL（显式使用当前 origin，避免跳转到 localhost:80）
function getLoginUrl() {
    return new URL('/login.jsp', window.location.origin).href;
}

// Toast 提示
const Toast = {
    container: null,
    
    init() {
        if (!this.container) {
            this.container = document.createElement('div');
            this.container.className = 'toast-container';
            document.body.appendChild(this.container);
        }
    },
    
    show(message, type = 'info', duration = AppConfig.TOAST.DURATION) {
        this.init();
        const toast = document.createElement('div');
        toast.className = `toast ${type}`;
        
        const icons = {
            success: '✓',
            error: '✕',
            warning: '⚠',
            info: 'ℹ'
        };
        
        toast.innerHTML = `<span class="toast-icon">${icons[type] || icons.info}</span><span>${message}</span>`;
        this.container.appendChild(toast);
        
        setTimeout(() => {
            toast.style.animation = 'toastIn 0.3s ease reverse';
            setTimeout(() => toast.remove(), 300);
        }, duration);
    },
    
    success(message) { this.show(message, 'success'); },
    error(message) { this.show(message, 'error'); },
    warning(message) { this.show(message, 'warning'); },
    info(message) { this.show(message, 'info'); }
};

// 加载状态管理
const Loading = {
    show(container = 'body') {
        const target = document.querySelector(container);
        if (!target) return;
        
        const loading = document.createElement('div');
        loading.className = 'loading-overlay';
        loading.innerHTML = '<div class="loading-spinner"></div>';
        target.style.position = 'relative';
        target.appendChild(loading);
    },
    
    hide(container = 'body') {
        const target = document.querySelector(container);
        if (!target) return;
        
        const loading = target.querySelector('.loading-overlay');
        if (loading) loading.remove();
    }
};

// AJAX 请求封装
const Http = {
    baseUrl: '',
    
    async request(url, options = {}) {
        const defaultOptions = {
            headers: {
                'X-Requested-With': 'XMLHttpRequest'
            }
        };
        
        const mergedOptions = { ...defaultOptions, ...options };
        
        try {
            const response = await fetch(this.baseUrl + url, mergedOptions);
            
            // 检查是否是文件下载
            const contentType = response.headers.get('content-type');
            if (contentType && contentType.includes('application/vnd.openxmlformats')) {
                return response.blob();
            }
            
            const data = await response.json();
            
            if (response.status === AppConfig.HTTP_STATUS.UNAUTHORIZED) {
                Toast.error(AppConfig.ERROR_MSG.UNAUTHORIZED);
                setTimeout(() => {
                    window.location.href = getLoginUrl();
                }, 1500);
                return null;
            }
            
            return data;
        } catch (error) {
            console.error('Request error:', error);
            Toast.error(AppConfig.ERROR_MSG.NETWORK_ERROR);
            return null;
        }
    },
    
    async get(url, params = {}) {
        const queryString = new URLSearchParams(params).toString();
        const fullUrl = queryString ? `${url}?${queryString}` : url;
        return this.request(fullUrl);
    },
    
    async post(url, data = {}) {
        const formData = new URLSearchParams();
        for (const key in data) {
            if (data[key] !== null && data[key] !== undefined) {
                formData.append(key, data[key]);
            }
        }
        
        return this.request(url, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
                'X-Requested-With': 'XMLHttpRequest'
            },
            body: formData
        });
    },
    
    async download(url, params = {}) {
        const queryString = new URLSearchParams(params).toString();
        const fullUrl = queryString ? `${url}?${queryString}` : url;
        const blob = await this.request(fullUrl);
        return blob;
    }
};

// 模态框管理
const Modal = {
    show(id) {
        const modal = document.getElementById(id);
        if (modal) {
            modal.classList.add('show');
            document.body.style.overflow = 'hidden';
        }
    },
    
    hide(id) {
        const modal = document.getElementById(id);
        if (modal) {
            modal.classList.remove('show');
            document.body.style.overflow = '';
        }
    },
    
    toggle(id) {
        const modal = document.getElementById(id);
        if (modal) {
            if (modal.classList.contains('show')) {
                this.hide(id);
            } else {
                this.show(id);
            }
        }
    }
};

// 确认对话框
const Confirm = {
    modalId: 'confirmModal',
    
    init() {
        if (document.getElementById(this.modalId)) return;
        
        const modal = document.createElement('div');
        modal.id = this.modalId;
        modal.className = 'modal-overlay';
        modal.innerHTML = `
            <div class="modal" style="width: 400px;">
                <div class="modal-body">
                    <div class="confirm-dialog">
                        <div class="confirm-icon warning" id="confirmIcon">⚠</div>
                        <div class="confirm-title" id="confirmTitle">确认操作</div>
                        <div class="confirm-message" id="confirmMessage">确定要执行此操作吗？</div>
                    </div>
                </div>
                <div class="modal-footer">
                    <button class="btn btn-info" onclick="Confirm.cancel()">取消</button>
                    <button class="btn btn-danger" id="confirmBtn" onclick="Confirm.confirm()">确定</button>
                </div>
            </div>
        `;
        document.body.appendChild(modal);
    },
    
    show(options = {}) {
        this.init();
        
        const { title = '确认操作', message = '确定要执行此操作吗？', type = 'warning', onConfirm } = options;
        
        document.getElementById('confirmTitle').textContent = title;
        document.getElementById('confirmMessage').textContent = message;
        
        const icon = document.getElementById('confirmIcon');
        icon.className = `confirm-icon ${type}`;
        icon.textContent = type === 'danger' ? '✕' : '⚠';
        
        this.onConfirm = onConfirm;
        Modal.show(this.modalId);
    },
    
    confirm() {
        if (this.onConfirm) this.onConfirm();
        Modal.hide(this.modalId);
    },
    
    cancel() {
        Modal.hide(this.modalId);
    }
};

// 分页组件
class Pagination {
    constructor(options) {
        this.container = options.container;
        this.total = options.total || 0;
        this.page = options.page || 1;
        this.size = options.size || 10;
        this.onChange = options.onChange || (() => {});
        this.render();
    }
    
    get totalPages() {
        return Math.ceil(this.total / this.size);
    }
    
    setTotal(total) {
        this.total = total;
        this.render();
    }
    
    setPage(page) {
        this.page = page;
        this.render();
    }
    
    render() {
        const container = document.querySelector(this.container);
        if (!container) return;
        
        if (this.total === 0) {
            container.innerHTML = '<span class="pagination-info">暂无数据</span>';
            return;
        }
        
        const start = (this.page - 1) * this.size + 1;
        const end = Math.min(this.page * this.size, this.total);
        
        let html = `<span class="pagination-info">共 ${this.total} 条，第 ${start}-${end} 条</span>`;
        
        // 上一页
        html += `<button ${this.page <= 1 ? 'disabled' : ''} onclick="pagination.goTo(${this.page - 1})">上一页</button>`;
        
        // 页码
        const pages = this.getPageNumbers();
        pages.forEach(p => {
            if (p === '...') {
                html += `<button disabled>...</button>`;
            } else {
                html += `<button class="${p === this.page ? 'active' : ''}" onclick="pagination.goTo(${p})">${p}</button>`;
            }
        });
        
        // 下一页
        html += `<button ${this.page >= this.totalPages ? 'disabled' : ''} onclick="pagination.goTo(${this.page + 1})">下一页</button>`;
        
        container.innerHTML = html;
    }
    
    getPageNumbers() {
        const pages = [];
        const total = this.totalPages;
        const current = this.page;
        
        if (total <= 7) {
            for (let i = 1; i <= total; i++) pages.push(i);
        } else {
            pages.push(1);
            if (current > 3) pages.push('...');
            
            const start = Math.max(2, current - 1);
            const end = Math.min(total - 1, current + 1);
            
            for (let i = start; i <= end; i++) pages.push(i);
            
            if (current < total - 2) pages.push('...');
            pages.push(total);
        }
        
        return pages;
    }
    
    goTo(page) {
        if (page < 1 || page > this.totalPages || page === this.page) return;
        this.page = page;
        this.onChange(page);
        this.render();
    }
}

// 表单工具
const Form = {
    getData(formId) {
        const form = document.getElementById(formId);
        if (!form) return {};
        
        const data = {};
        const inputs = form.querySelectorAll('input, select, textarea');
        inputs.forEach(input => {
            if (input.name) {
                data[input.name] = input.value;
            }
        });
        return data;
    },
    
    setData(formId, data) {
        const form = document.getElementById(formId);
        if (!form) return;
        
        for (const key in data) {
            const input = form.querySelector(`[name="${key}"]`);
            if (input) {
                input.value = data[key] !== null ? data[key] : '';
            }
        }
    },
    
    reset(formId) {
        const form = document.getElementById(formId);
        if (form) {
            form.reset();
            // 清除隐藏字段
            const hiddenInputs = form.querySelectorAll('input[type="hidden"]');
            hiddenInputs.forEach(input => {
                if (input.name !== 'action') {
                    input.value = '';
                }
            });
            // 清除验证状态
            form.querySelectorAll('.form-group').forEach(group => {
                group.classList.remove('error', 'success');
            });
        }
    },
    
    validate(formId, rules) {
        const data = this.getData(formId);
        const form = document.getElementById(formId);
        let isValid = true;
        
        // 清除之前的验证状态
        if (form) {
            form.querySelectorAll('.form-group').forEach(group => {
                group.classList.remove('error', 'success');
            });
        }
        
        for (const field in rules) {
            const rule = rules[field];
            const value = data[field];
            const input = form ? form.querySelector(`[name="${field}"]`) : null;
            const formGroup = input ? input.closest('.form-group') : null;
            
            let errorMsg = null;
            
            if (rule.required && (!value || value.trim() === '')) {
                errorMsg = rule.message || `${field}不能为空`;
            } else if (rule.pattern && value && !rule.pattern.test(value)) {
                errorMsg = rule.message || `${field}格式不正确`;
            } else if (rule.min !== undefined && value && parseFloat(value) < rule.min) {
                errorMsg = rule.message || `${field}不能小于${rule.min}`;
            } else if (rule.max !== undefined && value && parseFloat(value) > rule.max) {
                errorMsg = rule.message || `${field}不能大于${rule.max}`;
            } else if (rule.minLength !== undefined && value && value.length < rule.minLength) {
                errorMsg = rule.message || `${field}长度不能少于${rule.minLength}位`;
            }
            
            if (errorMsg) {
                if (formGroup) formGroup.classList.add('error');
                if (isValid) Toast.error(errorMsg);
                isValid = false;
            } else if (formGroup && value) {
                formGroup.classList.add('success');
            }
        }
        
        return isValid;
    }
};

// 按钮加载状态
function setButtonLoading(btn, loading) {
    if (typeof btn === 'string') {
        btn = document.getElementById(btn);
    }
    if (!btn) return;
    
    if (loading) {
        btn.classList.add('loading');
        btn.disabled = true;
        btn.dataset.originalText = btn.innerHTML;
    } else {
        btn.classList.remove('loading');
        btn.disabled = false;
        if (btn.dataset.originalText) {
            btn.innerHTML = btn.dataset.originalText;
        }
    }
}

// 按钮波纹效果
function addRippleEffect(e) {
    const btn = e.currentTarget;
    const ripple = document.createElement('span');
    ripple.className = 'ripple';
    
    const rect = btn.getBoundingClientRect();
    const size = Math.max(rect.width, rect.height);
    
    ripple.style.width = ripple.style.height = size + 'px';
    ripple.style.left = e.clientX - rect.left - size / 2 + 'px';
    ripple.style.top = e.clientY - rect.top - size / 2 + 'px';
    
    btn.appendChild(ripple);
    
    setTimeout(() => ripple.remove(), 600);
}

// 文件下载
function downloadFile(blob, filename) {
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = filename;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    window.URL.revokeObjectURL(url);
}

// 格式化日期
function formatDate(dateStr) {
    if (!dateStr) return '';
    const date = new Date(dateStr);
    return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
    });
}

// 初始化侧边栏菜单
function initSidebar() {
    const currentPage = window.location.pathname.split('/').pop();
    const menuItems = document.querySelectorAll('.menu-item');
    
    menuItems.forEach(item => {
        const href = item.getAttribute('data-href');
        if (href && currentPage.includes(href.replace('.jsp', ''))) {
            item.classList.add('active');
        }
        
        item.addEventListener('click', () => {
            if (href) {
                window.location.href = href;
            }
        });
    });
    
    // 移动端菜单切换
    const mobileMenuBtn = document.querySelector('.mobile-menu-btn');
    const sidebar = document.querySelector('.sidebar');
    const overlay = document.querySelector('.sidebar-overlay');
    
    if (mobileMenuBtn && sidebar) {
        mobileMenuBtn.addEventListener('click', () => {
            sidebar.classList.toggle('show');
            if (overlay) overlay.classList.toggle('show');
        });
        
        if (overlay) {
            overlay.addEventListener('click', () => {
                sidebar.classList.remove('show');
                overlay.classList.remove('show');
            });
        }
    }
}

// 初始化按钮波纹效果 - 已禁用
function initRippleEffect() {
    // 禁用波纹效果，防止按钮大小变化
}

// 退出登录
async function logout() {
    Confirm.show({
        title: '退出登录',
        message: '确定要退出登录吗？',
        type: 'warning',
        onConfirm: async () => {
            const result = await Http.get('user', { action: 'logout' });
            if (result && result.code === 200) {
                Toast.success('退出成功');
                setTimeout(() => {
                    window.location.href = getLoginUrl();
                }, 1000);
            }
        }
    });
}

// 防抖函数
function debounce(func, wait) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
    };
}

// 节流函数
function throttle(func, limit) {
    let inThrottle;
    return function(...args) {
        if (!inThrottle) {
            func.apply(this, args);
            inThrottle = true;
            setTimeout(() => inThrottle = false, limit);
        }
    };
}

// 页面加载完成后初始化
document.addEventListener('DOMContentLoaded', () => {
    initSidebar();
    initRippleEffect();
    
    // 点击模态框外部关闭
    document.querySelectorAll('.modal-overlay').forEach(overlay => {
        overlay.addEventListener('click', (e) => {
            if (e.target === overlay) {
                overlay.classList.remove('show');
                document.body.style.overflow = '';
            }
        });
    });
    
    // ESC 键关闭模态框
    document.addEventListener('keydown', (e) => {
        if (e.key === 'Escape') {
            document.querySelectorAll('.modal-overlay.show').forEach(modal => {
                modal.classList.remove('show');
            });
            document.body.style.overflow = '';
        }
    });
});
