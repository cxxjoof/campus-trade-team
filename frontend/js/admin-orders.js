document.addEventListener('DOMContentLoaded', () => {
    if (!ensureAdmin()) {
        return;
    }
    loadOrders();
});

async function loadOrders() {
    try {
        const res = await api.get('/admin/orders');
        if (res.code === 200) {
            renderOrders(res.data);
        }
    } catch (e) {
        console.error('加载订单失败', e);
    }
}

function renderOrders(orders) {
    const container = document.getElementById('orderTable');
    container.innerHTML = `
        <table>
            <thead>
                <tr>
                    <th>订单号</th><th>商品</th><th>买家</th><th>卖家</th><th>金额</th><th>状态</th>
                </tr>
            </thead>
            <tbody>
                ${orders.map(o => `
                    <tr>
                        <td>${escapeHtml(o.orderNo)}</td>
                        <td>${escapeHtml(o.productTitle || '-')}</td>
                        <td>${escapeHtml(o.buyerName || '-')}</td>
                        <td>${escapeHtml(o.sellerName || '-')}</td>
                        <td>¥${formatPrice(o.amount)}</td>
                        <td><span class="status-tag status-${o.status}">${statusText(o.status)}</span></td>
                    </tr>
                `).join('')}
            </tbody>
        </table>
    `;
}
