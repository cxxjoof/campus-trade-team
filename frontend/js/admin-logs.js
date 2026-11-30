document.addEventListener('DOMContentLoaded', () => {
    if (!ensureAdmin()) {
        return;
    }
    loadLogs();
});

async function loadLogs() {
    try {
        const res = await api.get('/admin/logs');
        if (res.code === 200) {
            renderLogs(res.data);
        }
    } catch (e) {
        console.error('加载日志失败', e);
    }
}

function renderLogs(logs) {
    const container = document.getElementById('logTable');
    container.innerHTML = `
        <table>
            <thead>
                <tr>
                    <th>ID</th><th>管理员</th><th>操作</th><th>目标类型</th><th>详情</th><th>时间</th>
                </tr>
            </thead>
            <tbody>
                ${logs.map(l => `
                    <tr>
                        <td>${l.id}</td>
                        <td>${escapeHtml(l.adminName || '-')}</td>
                        <td>${escapeHtml(l.action || '-')}</td>
                        <td>${escapeHtml(l.targetType || '-')}</td>
                        <td>${escapeHtml(l.detail || '-')}</td>
                        <td>${escapeHtml(l.createdAt || '-')}</td>
                    </tr>
                `).join('')}
            </tbody>
        </table>
    `;
}
