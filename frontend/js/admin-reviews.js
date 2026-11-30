document.addEventListener('DOMContentLoaded', () => {
    if (!ensureAdmin()) {
        return;
    }
    loadReviews();
});

async function loadReviews() {
    try {
        const res = await api.get('/admin/reviews');
        if (res.code === 200) {
            renderReviews(res.data);
        }
    } catch (e) {
        console.error('加载评价失败', e);
    }
}

function renderReviews(reviews) {
    const container = document.getElementById('reviewTable');
    container.innerHTML = `
        <table>
            <thead>
                <tr>
                    <th>ID</th><th>商品</th><th>买家</th><th>评分</th><th>内容</th><th>操作</th>
                </tr>
            </thead>
            <tbody>
                ${reviews.map(r => `
                    <tr>
                        <td>${r.id}</td>
                        <td>${escapeHtml(r.productTitle || '-')}</td>
                        <td>${escapeHtml(r.buyerName || '-')}</td>
                        <td>${'★'.repeat(r.rating)}${'☆'.repeat(5 - r.rating)}</td>
                        <td>${escapeHtml(r.content || '-')}</td>
                        <td>
                            <button class="btn btn-small btn-danger" onclick="deleteReview(${r.id})">删除</button>
                        </td>
                    </tr>
                `).join('')}
            </tbody>
        </table>
    `;
}

async function deleteReview(id) {
    if (confirm('确定要删除该评价吗？')) {
        const res = await api.delete(`/admin/reviews/${id}`);
        if (res.code === 200) { loadReviews(); } else { alert(res.message); }
    }
}
