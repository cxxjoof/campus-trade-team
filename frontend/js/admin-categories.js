let categoryMap = {};

document.addEventListener('DOMContentLoaded', () => {
    if (!ensureAdmin()) {
        return;
    }
    loadCategories();
});

async function loadCategories() {
    try {
        const res = await api.get('/categories');
        if (res.code === 200) {
            renderCategories(res.data);
        }
    } catch (e) {
        console.error('加载分类失败', e);
    }
}

function renderCategories(categories) {
    categoryMap = {};
    categories.forEach((category) => {
        categoryMap[category.id] = category;
    });

    const container = document.getElementById('categoryTable');
    container.innerHTML = `
        <button class="btn btn-primary" onclick="addCategory()" style="margin-bottom:15px;">新增分类</button>
        <table>
            <thead>
                <tr>
                    <th>ID</th><th>名称</th><th>描述</th><th>状态</th><th>操作</th>
                </tr>
            </thead>
            <tbody>
                ${categories.map(c => `
                    <tr>
                        <td>${c.id}</td>
                        <td>${escapeHtml(c.name)}</td>
                        <td>${escapeHtml(c.description || '-')}</td>
                        <td><span class="status-tag status-${c.status}">${statusText(c.status)}</span></td>
                        <td>
                            <button class="btn btn-small" onclick="editCategory(${c.id})">编辑</button>
                            ${c.status === 'enabled' ?
                                `<button class="btn btn-small btn-danger" onclick="disableCategory(${c.id})">禁用</button>` : ''
                            }
                        </td>
                    </tr>
                `).join('')}
            </tbody>
        </table>
    `;
}

async function addCategory() {
    const name = prompt('请输入分类名称:');
    if (name) {
        const res = await api.post('/admin/categories', { name });
        if (res.code === 200) { loadCategories(); } else { alert(res.message); }
    }
}

async function editCategory(id) {
    const category = categoryMap[id];
    if (!category) {
        alert('未找到分类信息，请刷新后重试');
        return;
    }

    const name = prompt('分类名称:', category.name);
    const description = prompt('分类描述:', category.description || '');
    if (name) {
        const res = await api.put(`/admin/categories/${id}`, { name, description });
        if (res.code === 200) { loadCategories(); } else { alert(res.message); }
    }
}

async function disableCategory(id) {
    const res = await api.put(`/admin/categories/${id}/disable`);
    if (res.code === 200) { loadCategories(); } else { alert(res.message); }
}
