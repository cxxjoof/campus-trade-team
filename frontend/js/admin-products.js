document.addEventListener('DOMContentLoaded', () => {
    if (!ensureAdmin()) {
        return;
    }
    loadProducts();
});

async function loadProducts() {
    try {
        const res = await api.get('/admin/products');
        if (res.code === 200) {
            renderProducts(res.data);
        }
    } catch (e) {
        console.error('加载商品列表失败', e);
    }
}

function renderProducts(products) {
    const container = document.getElementById('productTable');
    container.innerHTML = `
        <table>
            <thead>
                <tr>
                    <th>ID</th><th>商品</th><th>价格</th><th>分类</th><th>卖家</th><th>状态</th><th>操作</th>
                </tr>
            </thead>
            <tbody>
                ${products.map(p => `
                    <tr>
                        <td>${p.id}</td>
                        <td>${escapeHtml(p.title)}</td>
                        <td>¥${formatPrice(p.price)}</td>
                        <td>${escapeHtml(p.categoryName || '-')}</td>
                        <td>${escapeHtml(p.sellerName || '-')}</td>
                        <td><span class="status-tag status-${p.status}">${statusText(p.status)}</span></td>
                        <td>
                            ${p.status === 'on_sale' ?
                                `<button class="btn btn-small btn-danger" onclick="offShelfProduct(${p.id})">下架</button>` :
                                p.status === 'off_shelf' ?
                                `<button class="btn btn-small" onclick="restoreProduct(${p.id})">恢复</button>` : ''
                            }
                            ${p.status !== 'trading' ? `<button class="btn btn-small btn-danger" onclick="deleteProduct(${p.id})">删除</button>` : ''}
                        </td>
                    </tr>
                `).join('')}
            </tbody>
        </table>
    `;
}

async function offShelfProduct(id) {
    const res = await api.put(`/admin/products/${id}/off-shelf`);
    if (res.code === 200) { loadProducts(); } else { alert(res.message); }
}

async function restoreProduct(id) {
    const res = await api.put(`/admin/products/${id}/restore`);
    if (res.code === 200) { loadProducts(); } else { alert(res.message); }
}

async function deleteProduct(id) {
    if (!confirm('确定删除该商品吗？')) {
        return;
    }
    const res = await api.delete(`/admin/products/${id}`);
    if (res.code === 200) { loadProducts(); } else { alert(res.message); }
}
