document.addEventListener('DOMContentLoaded', () => {
    if (!ensureAdmin()) {
        return;
    }
    loadReports();
});

async function loadReports() {
    try {
        const res = await api.get('/admin/reports');
        if (res.code === 200) {
            renderReports(res.data);
        }
    } catch (e) {
        console.error('加载举报失败', e);
    }
}

function renderReports(reports) {
    const container = document.getElementById('reportTable');
    container.innerHTML = `
        <table>
            <thead>
                <tr>
                    <th>ID</th><th>举报人</th><th>类型</th><th>原因</th><th>状态</th><th>操作</th>
                </tr>
            </thead>
            <tbody>
                ${reports.map(r => `
                    <tr>
                        <td>${r.id}</td>
                        <td>${escapeHtml(r.reporterName || '-')}</td>
                        <td>${escapeHtml(r.targetType)}</td>
                        <td>${escapeHtml(r.reason)}</td>
                        <td><span class="status-tag status-${r.status}">${statusText(r.status)}</span></td>
                        <td>
                            ${r.status === 'pending' ? `
                                <button class="btn btn-small" onclick="handleReport(${r.id})">处理</button>
                                <button class="btn btn-small btn-danger" onclick="rejectReport(${r.id})">驳回</button>
                            ` : '-'}
                        </td>
                    </tr>
                `).join('')}
            </tbody>
        </table>
    `;
}

async function handleReport(id) {
    const result = prompt('请输入处理结果:');
    if (result) {
        const res = await api.put(`/admin/reports/${id}/handle`, { handleResult: result });
        if (res.code === 200) { loadReports(); } else { alert(res.message); }
    }
}

async function rejectReport(id) {
    const res = await api.put(`/admin/reports/${id}/reject`);
    if (res.code === 200) { loadReports(); } else { alert(res.message); }
}
