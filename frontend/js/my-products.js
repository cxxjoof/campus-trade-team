let myProductMap = {};

document.addEventListener('DOMContentLoaded', () => {
    if (!ensureLogin()) {
        return;
    }
    loadMyProducts();
});

async function loadMyProducts() {
    try {
        const res = await api.get('/products/my');
        if (res.code === 200) {
            renderProducts(res.data);
        }
    } catch (e) {
        console.error('加载我的商品失败', e);
    }
}

function renderProducts(products) {
    myProductMap = {};
    products.forEach((product) => {
        myProductMap[product.id] = product;
    });

    const container = document.getElementById('myProducts');
    if (!products || products.length === 0) {
        container.innerHTML = '<div class="empty-state">你还没有发布商品</div>';
        return;
    }
    container.innerHTML = products.map(p => `
        <article class="product-card">
            <img class="product-image" src="${resolveImageUrl(p.imageUrl, p)}" alt="${escapeHtml(p.title)}">
            <div class="title">${escapeHtml(p.title)}</div>
            <div class="price">¥${formatPrice(p.price)}</div>
            <div class="desc">${escapeHtml(p.description || '暂无描述')}</div>
            <div class="card-footer">
                <span class="status-tag status-${p.status}">${statusText(p.status)}</span>
                <span>${escapeHtml(p.categoryName || '-')}</span>
            </div>
            <div class="action-row compact">
                <button class="btn btn-small btn-secondary" onclick="editProduct(${p.id})">编辑</button>
                ${p.status === 'on_sale' ? `<button class="btn btn-small btn-danger" onclick="offShelfProduct(${p.id})">下架</button>` : ''}
                ${p.status !== 'trading' && p.status !== 'sold' ? `<button class="btn btn-small btn-danger" onclick="deleteProduct(${p.id})">删除</button>` : ''}
            </div>
        </article>
    `).join('');
}

async function editProduct(id) {
    const product = myProductMap[id];
    if (!product) {
        alert('未找到商品信息，请刷新后重试');
        return;
    }

    const name = prompt('修改商品名称', product.title);
    if (!name) {
        return;
    }
    const nextPrice = prompt('修改价格', product.price);
    if (!nextPrice) {
        return;
    }
    const nextDescription = prompt('修改商品描述', product.description || '') || '';
    const nextImageUrl = prompt('修改图片地址', product.imageUrl || '') || '';
    const nextCondition = prompt('修改成色（new/almost_new/good/normal/old）', product.conditionLevel || 'good') || (product.conditionLevel || 'good');

    const res = await api.put(`/products/${id}`, {
        name,
        description: nextDescription,
        price: Number(nextPrice),
        imageUrl: nextImageUrl,
        conditionLevel: nextCondition
    });
    if (res.code === 200) {
        alert('修改成功');
        loadMyProducts();
        return;
    }
    alert(res.message);
}

async function offShelfProduct(id) {
    if (confirm('确定要下架该商品吗？')) {
        const res = await api.put(`/products/${id}/off-shelf`);
        if (res.code === 200) {
            alert('下架成功');
            loadMyProducts();
        } else {
            alert(res.message);
        }
    }
}

async function deleteProduct(id) {
    if (!confirm('确定要删除该商品吗？')) {
        return;
    }
    const res = await api.delete(`/products/${id}`);
    if (res.code === 200) {
        alert('删除成功');
        loadMyProducts();
        return;
    }
    alert(res.message);
}
