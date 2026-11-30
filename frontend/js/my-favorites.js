document.addEventListener('DOMContentLoaded', () => {
    if (!ensureLogin()) {
        return;
    }
    loadMyFavorites();
});

async function loadMyFavorites() {
    try {
        const res = await api.get('/favorites/my');
        if (res.code === 200) {
            renderFavorites(res.data);
        }
    } catch (e) {
        console.error('加载收藏失败', e);
    }
}

function renderFavorites(favorites) {
    const container = document.getElementById('myFavorites');
    if (!favorites || favorites.length === 0) {
        container.innerHTML = '<div class="empty-state">暂时还没有收藏商品</div>';
        return;
    }
    container.innerHTML = favorites.map(f => `
        <article class="product-card clickable-card" onclick="location.href='product-detail.html?id=${f.productId}'">
            <img class="product-image" src="${resolveImageUrl(f.productImageUrl, { title: f.productTitle, description: '', categoryName: '' })}" alt="${escapeHtml(f.productTitle || '商品')}">
            <div class="title">${escapeHtml(f.productTitle || '商品')}</div>
            <div class="price">¥${formatPrice(f.productPrice)}</div>
            <div class="desc">卖家：${escapeHtml(f.sellerName || '-')}</div>
            <div class="card-footer">
                <span class="status-tag status-${f.productStatus}">${statusText(f.productStatus)}</span>
                <span>${escapeHtml(f.favoriteTime || '-')}</span>
            </div>
            <div class="action-row compact">
                <button class="btn btn-small btn-danger" onclick="event.stopPropagation();cancelFavorite(${f.productId})">取消收藏</button>
            </div>
        </article>
    `).join('');
}

async function cancelFavorite(productId) {
    if (confirm('确定要取消收藏吗？')) {
        const res = await api.delete(`/favorites/${productId}`);
        if (res.code === 200) {
            alert('已取消收藏');
            loadMyFavorites();
        } else {
            alert(res.message);
        }
    }
}
