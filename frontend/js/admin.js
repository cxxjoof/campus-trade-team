document.addEventListener('DOMContentLoaded', () => {
    if (!ensureAdmin()) {
        return;
    }
    loadDashboard();
});

async function loadDashboard() {
    try {
        const [dashboardRes, categoryRes, orderRes] = await Promise.all([
            api.get('/admin/statistics/dashboard'),
            api.get('/admin/statistics/categories'),
            api.get('/admin/statistics/orders')
        ]);
        if (dashboardRes.code === 200) {
            renderDashboard(dashboardRes.data, categoryRes.data || [], orderRes.data || []);
        }
    } catch (e) {
        console.error('加载统计数据失败', e);
    }
}

function renderDashboard(data, categories, orders) {
    const container = document.getElementById('dashboard');
    container.innerHTML = `
        <div class="stat-card">
            <div class="number">${data.totalUsers || 0}</div>
            <div class="label">用户总数</div>
        </div>
        <div class="stat-card">
            <div class="number">${data.totalProducts || 0}</div>
            <div class="label">商品总数</div>
        </div>
        <div class="stat-card">
            <div class="number">${data.onSaleProducts || 0}</div>
            <div class="label">在售商品</div>
        </div>
        <div class="stat-card">
            <div class="number">${data.soldProducts || 0}</div>
            <div class="label">已售商品</div>
        </div>
        <div class="stat-card">
            <div class="number">${data.totalOrders || 0}</div>
            <div class="label">订单总数</div>
        </div>
        <div class="stat-card">
            <div class="number">¥${formatPrice(data.totalAmount || 0)}</div>
            <div class="label">交易总额</div>
        </div>
        <div class="stat-card">
            <div class="number">${data.pendingReports || 0}</div>
            <div class="label">待处理举报</div>
        </div>
    `;

    const categoryContainer = document.getElementById('categoryStats');
    categoryContainer.innerHTML = categories.length ? `
        <table>
            <thead><tr><th>分类</th><th>商品数量</th></tr></thead>
            <tbody>
                ${categories.map(item => `
                    <tr>
                        <td>${escapeHtml(item.categoryName)}</td>
                        <td>${item.productCount}</td>
                    </tr>
                `).join('')}
            </tbody>
        </table>
    ` : '<div class="empty-state">暂无分类统计</div>';

    const orderContainer = document.getElementById('orderStats');
    orderContainer.innerHTML = orders.length ? `
        <table>
            <thead><tr><th>日期</th><th>订单数</th><th>完成金额</th></tr></thead>
            <tbody>
                ${orders.map(item => `
                    <tr>
                        <td>${escapeHtml(item.orderDate || '-')}</td>
                        <td>${item.orderCount || 0}</td>
                        <td>¥${formatPrice(item.finishedAmount || 0)}</td>
                    </tr>
                `).join('')}
            </tbody>
        </table>
    ` : '<div class="empty-state">暂无订单趋势</div>';
}
