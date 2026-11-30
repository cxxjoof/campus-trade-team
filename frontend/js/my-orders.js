document.addEventListener('DOMContentLoaded', () => {
    if (!ensureLogin()) {
        return;
    }
    setupTabs();
    loadOrders('buyer');
});

function setupTabs() {
    document.querySelectorAll('.tab').forEach(tab => {
        tab.addEventListener('click', () => {
            document.querySelectorAll('.tab').forEach(t => t.classList.remove('active'));
            tab.classList.add('active');
            loadOrders(tab.dataset.type);
        });
    });
}

async function loadOrders(type) {
    try {
        const res = await api.get(`/orders/${type}`);
        if (res.code === 200) {
            const orders = res.data || [];
            if (type === 'buyer') {
                await enrichReviewState(orders);
            }
            renderOrders(orders, type);
        }
    } catch (e) {
        console.error('加载订单失败', e);
    }
}

async function enrichReviewState(orders) {
    const reviewableOrders = orders.filter(order => order.status === 'finished');
    await Promise.all(reviewableOrders.map(async (order) => {
        const res = await api.get(`/reviews/order/${order.id}/check`);
        order.reviewed = res.code === 200 ? !!res.data.reviewed : false;
    }));
}

function renderOrders(orders, type) {
    const container = document.getElementById('orderList');
    if (!orders || orders.length === 0) {
        container.innerHTML = '<div class="empty-state">暂无订单记录</div>';
        return;
    }
    container.innerHTML = orders.map(o => `
        <article class="order-card">
            <div class="order-header">
                <div>
                    <div class="title">${escapeHtml(o.productTitle || '商品')}</div>
                    <div class="order-no">${escapeHtml(o.orderNo || '')}</div>
                </div>
                <span class="status-tag status-${o.status}">${statusText(o.status)}</span>
            </div>
            <div class="detail-grid">
                <div><strong>订单金额：</strong>¥${formatPrice(o.amount)}</div>
                <div><strong>${type === 'buyer' ? '卖家' : '买家'}：</strong>${escapeHtml(type === 'buyer' ? o.sellerName : o.buyerName || '-')}</div>
                <div><strong>下单时间：</strong>${escapeHtml(o.createTime || '-')}</div>
                <div><strong>完成时间：</strong>${escapeHtml(o.finishTime || '-')}</div>
            </div>
            ${o.remark ? `<p class="order-remark"><strong>备注：</strong>${escapeHtml(o.remark)}</p>` : ''}
            <div class="action-row compact">
                <button class="btn btn-small btn-secondary" onclick="location.href='product-detail.html?id=${o.productId}'">查看商品</button>
                ${(o.status === 'pending' || o.status === 'trading') ? `
                    <button class="btn btn-small btn-danger" onclick="cancelOrder(${o.id})">取消</button>
                ` : ''}
                ${o.status === 'trading' ? `
                    <button class="btn btn-small" onclick="finishOrder(${o.id})">完成</button>
                ` : ''}
                ${type === 'buyer' && o.status === 'finished' && !o.reviewed ? `
                    <button class="btn btn-small" onclick="reviewOrder(${o.id})">评价订单</button>
                ` : ''}
                ${type === 'buyer' && o.status === 'finished' && o.reviewed ? `
                    <span class="status-note">已评价</span>
                ` : ''}
            </div>
        </article>
    `).join('');
}

async function cancelOrder(id) {
    if (confirm('确定要取消订单吗？')) {
        const res = await api.put(`/orders/${id}/cancel`);
        if (res.code === 200) {
            alert('取消成功');
            loadOrders(document.querySelector('.tab.active').dataset.type);
        } else {
            alert(res.message);
        }
    }
}

async function finishOrder(id) {
    if (confirm('确定要确认完成吗？')) {
        const res = await api.put(`/orders/${id}/finish`);
        if (res.code === 200) {
            alert('已完成');
            loadOrders(document.querySelector('.tab.active').dataset.type);
        } else {
            alert(res.message);
        }
    }
}

async function reviewOrder(orderId) {
    const rating = prompt('请输入评分（1-5）');
    if (!rating) {
        return;
    }
    const content = prompt('请输入评价内容（可选）') || '';
    const res = await api.post('/reviews', {
        orderId,
        rating: Number(rating),
        content
    });
    if (res.code === 200) {
        alert('评价成功');
        loadOrders('buyer');
        return;
    }
    alert(res.message);
}
