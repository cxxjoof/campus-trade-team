document.addEventListener('DOMContentLoaded', () => {
    if (!ensureAdmin()) {
        return;
    }
    loadUsers();
});

async function loadUsers() {
    try {
        const res = await api.get('/admin/users');
        if (res.code === 200) {
            renderUsers(res.data);
        }
    } catch (e) {
        console.error('加载用户列表失败', e);
    }
}

function renderUsers(users) {
    const container = document.getElementById('userTable');
    container.innerHTML = `
        <table>
            <thead>
                <tr>
                    <th>ID</th><th>用户名</th><th>学号</th><th>手机号</th><th>角色</th><th>状态</th><th>操作</th>
                </tr>
            </thead>
            <tbody>
                ${users.map(u => `
                    <tr>
                        <td>${u.id}</td>
                        <td>${escapeHtml(u.username)}</td>
                        <td>${escapeHtml(u.studentNo || '-')}</td>
                        <td>${escapeHtml(u.phone || '-')}</td>
                        <td>${escapeHtml(u.role)}</td>
                        <td><span class="status-tag status-${u.status}">${statusText(u.status)}</span></td>
                        <td>
                            ${u.status === 'normal' ?
                                `<button class="btn btn-small btn-danger" onclick="disableUser(${u.id})">禁用</button>` :
                                `<button class="btn btn-small" onclick="enableUser(${u.id})">启用</button>`
                            }
                        </td>
                    </tr>
                `).join('')}
            </tbody>
        </table>
    `;
}

async function disableUser(id) {
    const res = await api.put(`/admin/users/${id}/disable`);
    if (res.code === 200) { loadUsers(); } else { alert(res.message); }
}

async function enableUser(id) {
    const res = await api.put(`/admin/users/${id}/enable`);
    if (res.code === 200) { loadUsers(); } else { alert(res.message); }
}
