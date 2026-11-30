document.addEventListener('DOMContentLoaded', () => {
    const params = new URLSearchParams(window.location.search);
    const productId = params.get('id');
    if (productId) {
        loadPage(productId);
    }
});

async function loadPage(id) {
    await loadProduct(id);
    await Promise.all([
        loadReviews(id),
        loadFavoriteState(id)
    ]);
}

async function loadProduct(id) {
    const [productRes, favoriteCountRes] = await Promise.all([
        api.get(`/products/${id}`),
        api.get(`/products/${id}/favorite-count`)
    ]);

    if (productRes.code !== 200) {
        document.getElementById('productDetail').innerHTML = `<div class="empty-state">${escapeHtml(productRes.message)}</div>`;
        return;
    }
    renderProduct(productRes.data, favoriteCountRes.code === 200 ? favoriteCountRes.data : 0);
}

function renderProduct(product, favoriteCount) {
    const container = document.getElementById('productDetail');
    const user = getUser();
    const isOwner = user && user.id === product.sellerId;
    const canBuy = product.status === 'on_sale' && user && user.id !== product.sellerId;
    container.innerHTML = `
        <section class="detail-layout">
            <img class="detail-image" src="${resolveImageUrl(product.imageUrl, product)}" alt="${escapeHtml(product.title)}">
            <div class="detail-content">
                <div class="detail-badges">
                    <span class="meta-chip">${escapeHtml(product.categoryName || '未分类')}</span>
                    <span class="meta-chip">${statusText(product.status)}</span>
                    <span class="meta-chip">成色：${escapeHtml(product.conditionLevel || 'good')}</span>
                </div>
                <h1>${escapeHtml(product.title)}</h1>
                <p class="detail-price">¥${formatPrice(product.price)}</p>
                <p class="detail-text">${escapeHtml(product.description || '卖家暂未填写商品描述')}</p>
                <div class="detail-grid">
                    <div><strong>卖家：</strong>${escapeHtml(product.sellerName || '-')}</div>
                    <div><strong>浏览量：</strong>${product.viewCount || 0}</div>
                    <div><strong>收藏数：</strong>${favoriteCount || 0}</div>
                    <div><strong>发布时间：</strong>${escapeHtml(product.createTime || '-')}</div>
                </div>
                <div class="action-row">
                    ${canBuy ? `<button class="btn btn-primary" onclick="buyProduct(${product.id})">立即购买</button>` : ''}
                    ${!isOwner ? `<button class="btn btn-secondary" id="favoriteButton" onclick="toggleFavorite(${product.id})">收藏商品</button>` : ''}
                    ${isLoggedIn() && !isOwner ? `<button class="btn btn-secondary" onclick="reportProduct(${product.id}, ${product.sellerId})">举报商品</button>` : ''}
                    ${isOwner ? `<button class="btn btn-secondary" onclick="goTo('pages/user/my-products.html')">管理我的商品</button>` : ''}
                </div>
            </div>
        </section>
    `;
}

async function buyProduct(id) {
    if (!ensureLogin()) {
        return;
    }
    const res = await api.post('/orders', { productId: id });
    if (res.code === 200) {
        alert('下单成功');
        window.location.href = 'my-orders.html';
    } else {
        alert(res.message);
    }
}

async function loadFavoriteState(id) {
    if (!isLoggedIn()) {
        return;
    }
    const res = await api.get(`/favorites/check/${id}`);
    if (res.code === 200) {
        const button = document.getElementById('favoriteButton');
        if (button) {
            button.textContent = res.data ? '取消收藏' : '收藏商品';
            button.dataset.favorited = res.data ? 'true' : 'false';
        }
    }
}

async function toggleFavorite(id) {
    if (!ensureLogin()) {
        return;
    }
    const button = document.getElementById('favoriteButton');
    const favorited = button && button.dataset.favorited === 'true';
    const res = favorited
        ? await api.delete(`/favorites/${id}`)
        : await api.post(`/favorites/${id}`);
    if (res.code === 200) {
        alert(res.message);
        await loadFavoriteState(id);
        await loadProduct(id);
    } else {
        alert(res.message);
    }
}

async function loadReviews(productId) {
    const res = await api.get(`/reviews/product/${productId}`);
    if (res.code !== 200) {
        document.getElementById('reviewSummary').textContent = res.message;
        return;
    }

    const reviews = res.data || [];
    document.getElementById('reviewSummary').textContent = `共 ${reviews.length} 条评价`;
    const container = document.getElementById('reviewList');
    if (reviews.length === 0) {
        container.innerHTML = '<div class="empty-state">暂时还没有评价</div>';
        return;
    }

    container.innerHTML = reviews.map(review => `
        <article class="review-card">
            <div class="review-header">
                <strong>${escapeHtml(review.buyerName || '匿名买家')}</strong>
                <span>${'★'.repeat(review.rating)}${'☆'.repeat(5 - review.rating)}</span>
            </div>
            <p>${escapeHtml(review.content || '买家未填写评价内容')}</p>
            <div class="review-footer">${escapeHtml(review.createTime || '-')}</div>
        </article>
    `).join('');
}

async function reportProduct(productId, sellerId) {
    if (!ensureLogin()) {
        return;
    }
    const reason = prompt('请输入举报原因');
    if (!reason) {
        return;
    }
    const description = prompt('可补充举报说明（可选）') || '';
    const res = await api.post('/reports', {
        productId,
        reportedUserId: sellerId,
        reason,
        description
    });
    alert(res.message);
}
