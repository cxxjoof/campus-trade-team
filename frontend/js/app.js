document.addEventListener('DOMContentLoaded', () => {
    bindSearch();
    loadCategories();
    loadProducts();
});

function bindSearch() {
    const form = document.getElementById('searchForm');
    form.addEventListener('submit', async (event) => {
        event.preventDefault();
        await loadProducts(true);
    });

    document.getElementById('resetSearch').addEventListener('click', async () => {
        form.reset();
        await loadProducts(false);
    });
}

async function loadCategories() {
    try {
        const res = await api.get('/categories');
        if (res.code === 200) {
            const select = document.getElementById('categoryFilter');
            select.innerHTML = '<option value="">全部分类</option>' +
                res.data.map(category => `
                    <option value="${category.id}">${escapeHtml(category.name)}</option>
                `).join('');
        }
    } catch (e) {
        console.error('加载分类失败', e);
    }
}

async function loadProducts(useSearch = false) {
    try {
        let url = '/products';
        if (useSearch) {
            const params = new URLSearchParams();
            const keyword = document.getElementById('keyword').value.trim();
            const categoryId = document.getElementById('categoryFilter').value;
            const minPrice = document.getElementById('minPrice').value;
            const maxPrice = document.getElementById('maxPrice').value;

            if (keyword) {
                params.set('keyword', keyword);
            }
            if (categoryId) {
                params.set('categoryId', categoryId);
            }
            if (minPrice) {
                params.set('minPrice', minPrice);
            }
            if (maxPrice) {
                params.set('maxPrice', maxPrice);
            }
            url = `/products/search${params.toString() ? `?${params.toString()}` : ''}`;
        }

        const res = await api.get(url);
        if (res.code !== 200) {
            alert(res.message);
            return;
        }
        renderProducts(res.data || []);
    } catch (error) {
        console.error('加载商品失败', error);
    }
}

function renderProducts(products) {
    const container = document.getElementById('productList');
    document.getElementById('productSummary').textContent = `共找到 ${products.length} 件商品`;
    if (!products || products.length === 0) {
        container.innerHTML = '<div class="empty-state">暂无符合条件的商品</div>';
        return;
    }
    container.innerHTML = products.map(product => `
        <article class="product-card clickable-card" onclick="location.href='pages/user/product-detail.html?id=${product.id}'">
            <img class="product-image" src="${resolveImageUrl(product.imageUrl, product)}" alt="${escapeHtml(product.title)}">
            <div class="product-meta">
                <span class="meta-chip">${escapeHtml(product.categoryName || '未分类')}</span>
                <span class="meta-chip">${statusText(product.status)}</span>
            </div>
            <div class="title">${escapeHtml(product.title)}</div>
            <div class="price">¥${formatPrice(product.price)}</div>
            <div class="desc">${escapeHtml(product.description || '暂无描述')}</div>
            <div class="card-footer">
                <span>${escapeHtml(product.sellerName || '匿名卖家')}</span>
                <span>${product.viewCount || 0} 次浏览</span>
            </div>
        </article>
    `).join('');
}
