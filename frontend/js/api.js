const API_ORIGIN = 'http://localhost:8080';
const API_BASE = `${API_ORIGIN}/api`;

function buildHeaders(hasBody = false) {
    const headers = {};
    const token = getToken();
    if (token) {
        headers.Authorization = `Bearer ${token}`;
    }
    if (hasBody) {
        headers['Content-Type'] = 'application/json';
    }
    return headers;
}

async function request(method, url, data) {
    const options = {
        method,
        headers: buildHeaders(data !== undefined)
    };
    if (data !== undefined) {
        options.body = JSON.stringify(data);
    }

    let response;
    try {
        response = await fetch(API_BASE + url, options);
    } catch (error) {
        return {
            code: 500,
            message: '无法连接后端服务，请确认 http://localhost:8080 已启动',
            data: null
        };
    }

    try {
        return await response.json();
    } catch (error) {
        return {
            code: 500,
            message: '服务器返回了无法解析的数据',
            data: null
        };
    }
}

const api = {
    get: (url) => request('GET', url),
    post: (url, data) => request('POST', url, data),
    put: (url, data) => request('PUT', url, data),
    delete: (url) => request('DELETE', url)
};

function getToken() {
    return localStorage.getItem('token');
}

function setToken(token) {
    localStorage.setItem('token', token);
}

function getUser() {
    const raw = localStorage.getItem('user');
    if (!raw) {
        return null;
    }
    try {
        return JSON.parse(raw);
    } catch (error) {
        return null;
    }
}

function setUser(user) {
    localStorage.setItem('user', JSON.stringify(user));
}

function clearAuth() {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
}

function isLoggedIn() {
    return !!getToken();
}

function isAdminUser() {
    const user = getUser();
    return !!user && user.role === 'admin';
}

function getRootPrefix() {
    return window.location.pathname.includes('/pages/') ? '../../' : '';
}

function goTo(pathFromRoot) {
    window.location.href = getRootPrefix() + pathFromRoot;
}

async function logout() {
    try {
        await api.post('/users/logout');
    } catch (error) {
        // Ignore logout failures and clear local state anyway.
    }
    clearAuth();
    goTo('index.html');
}

function ensureLogin() {
    if (!isLoggedIn()) {
        alert('请先登录');
        goTo('pages/user/login.html');
        return false;
    }
    return true;
}

function ensureAdmin() {
    if (!ensureLogin()) {
        return false;
    }
    if (!isAdminUser()) {
        alert('仅管理员可访问该页面');
        goTo('index.html');
        return false;
    }
    return true;
}

function resolveImageUrl(imageUrl, product) {
    if (!imageUrl) {
        const matched = resolvePresetProductImage(product);
        if (matched) {
            return matched;
        }
        return 'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="640" height="480"><rect width="100%25" height="100%25" fill="%23e8f3ff"/><text x="50%25" y="50%25" dominant-baseline="middle" text-anchor="middle" fill="%235b7c99" font-size="28">暂无图片</text></svg>';
    }
    if (/^(https?:|data:)/.test(imageUrl)) {
        return imageUrl;
    }
    if (imageUrl.startsWith('images/')) {
        return getRootPrefix() + imageUrl;
    }
    if (imageUrl.startsWith('/images/')) {
        return getRootPrefix() + imageUrl.substring(1);
    }
    if (imageUrl.startsWith('/')) {
        return `${API_ORIGIN}${imageUrl}`;
    }
    return `${API_ORIGIN}/${imageUrl}`;
}

function resolvePresetProductImage(product) {
    if (!product) {
        return null;
    }
    const text = `${product.title || product.name || ''} ${product.categoryName || ''} ${product.description || ''}`.toLowerCase();
    const base = getRootPrefix() + 'images/products/';

    if (text.includes('数学') || text.includes('教材') || text.includes('书')) {
        return `${base}math-book.svg`;
    }
    if (text.includes('耳机') || text.includes('蓝牙')) {
        return `${base}earbuds.svg`;
    }
    if (text.includes('台灯') || text.includes('宿舍')) {
        return `${base}desk-lamp.svg`;
    }
    if (text.includes('篮球')) {
        return `${base}basketball.svg`;
    }
    if (text.includes('自行车') || text.includes('山地车') || text.includes('山地自行车')) {
        return `${base}bike.svg`;
    }
    if (text.includes('羽绒服') || text.includes('外套') || text.includes('服装')) {
        return `${base}winter-coat.svg`;
    }
    return `${base}generic-campus.svg`;
}

function escapeHtml(value) {
    return String(value ?? '')
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

function formatPrice(price) {
    const number = Number(price);
    return Number.isFinite(number) ? number.toFixed(2) : '0.00';
}

function statusText(status) {
    const map = {
        normal: '正常',
        disabled: '已禁用',
        enabled: '启用',
        on_sale: '在售',
        trading: '交易中',
        sold: '已售出',
        off_shelf: '已下架',
        deleted: '已删除',
        pending: '待处理',
        finished: '已完成',
        cancelled: '已取消',
        processed: '已处理',
        rejected: '已驳回'
    };
    return map[status] || status || '-';
}

function renderAdminQuickActions() {
    const sidebar = document.querySelector('.admin-sidebar');
    if (!sidebar || sidebar.querySelector('.admin-quick-actions')) {
        return;
    }

    const user = getUser();
    if (!user || user.role !== 'admin') {
        return;
    }

    sidebar.insertAdjacentHTML('beforeend', `
        <div class="admin-quick-actions">
            <div class="admin-user-badge">${escapeHtml(user.username)}</div>
            <a href="${getRootPrefix()}index.html" class="admin-quick-link">\u8fd4\u56de\u9996\u9875</a>
            <a href="javascript:void(0)" id="adminLogoutLink" class="admin-quick-link admin-logout-link">\u9000\u51fa\u767b\u5f55</a>
        </div>
    `);

    const logoutLink = document.getElementById('adminLogoutLink');
    if (logoutLink) {
        logoutLink.addEventListener('click', () => logout());
    }
}

function renderTopNav() {
    const container = document.getElementById('navLinks');
    if (!container) {
        return;
    }

    const prefix = getRootPrefix();
    const user = getUser();
    if (!user) {
        container.innerHTML = `
            <a href="${prefix}pages/user/login.html">登录</a>
            <a href="${prefix}pages/user/register.html">注册</a>
        `;
        return;
    }

    const links = [
        `<span class="nav-user">你好，${escapeHtml(user.username)}</span>`,
        `<a href="${prefix}pages/user/publish.html">发布商品</a>`,
        `<a href="${prefix}pages/user/my-products.html">我的商品</a>`,
        `<a href="${prefix}pages/user/my-orders.html">我的订单</a>`,
        `<a href="${prefix}pages/user/my-favorites.html">我的收藏</a>`,
        `<a href="${prefix}pages/user/profile.html">个人中心</a>`
    ];

    if (user.role === 'admin') {
        links.push(`<a href="${prefix}pages/admin/dashboard.html">管理后台</a>`);
    }
    links.push('<a href="javascript:void(0)" id="logoutLink">退出登录</a>');
    container.innerHTML = links.join('');

    const logoutLink = document.getElementById('logoutLink');
    if (logoutLink) {
        logoutLink.addEventListener('click', () => logout());
    }
}

document.addEventListener('DOMContentLoaded', renderTopNav);
document.addEventListener('DOMContentLoaded', renderAdminQuickActions);
