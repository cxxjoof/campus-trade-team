document.addEventListener('DOMContentLoaded', () => {
    if (!ensureLogin()) {
        return;
    }
    loadCategories();
    setupPublishForm();
});

async function loadCategories() {
    try {
        const res = await api.get('/categories');
        if (res.code === 200) {
            const select = document.getElementById('category');
            select.innerHTML = '<option value="">请选择分类</option>' +
                res.data.map(c => `<option value="${c.id}">${c.name}</option>`).join('');
        }
    } catch (e) {
        console.error('加载分类失败', e);
    }
}

function setupPublishForm() {
    const form = document.getElementById('publishForm');
    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        const data = {
            name: document.getElementById('name').value.trim(),
            categoryId: Number(document.getElementById('category').value),
            price: Number(document.getElementById('price').value),
            conditionLevel: document.getElementById('conditionLevel').value,
            description: document.getElementById('description').value.trim(),
            imageUrl: document.getElementById('imageUrl').value.trim()
        };
        const res = await api.post('/products', data);
        if (res.code === 200) {
            alert('发布成功');
            window.location.href = 'my-products.html';
        } else {
            alert(res.message);
        }
    });
}
