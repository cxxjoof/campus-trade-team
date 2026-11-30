document.addEventListener('DOMContentLoaded', () => {
    if (!ensureLogin()) {
        return;
    }
    loadProfile();
    setupProfileForm();
    setupPasswordForm();
});

async function loadProfile() {
    try {
        const res = await api.get('/users/profile');
        if (res.code === 200) {
            document.getElementById('username').value = res.data.username || '';
            document.getElementById('studentNo').value = res.data.studentNo || '';
            document.getElementById('phone').value = res.data.phone || '';
            document.getElementById('email').value = res.data.email || '';
            document.getElementById('avatar').value = res.data.avatar || '';
        }
    } catch (e) {
        console.error('加载个人信息失败', e);
    }
}

function setupProfileForm() {
    document.getElementById('profileForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const data = {
            studentNo: document.getElementById('studentNo').value.trim(),
            phone: document.getElementById('phone').value.trim(),
            email: document.getElementById('email').value.trim(),
            avatar: document.getElementById('avatar').value.trim()
        };
        const res = await api.put('/users/profile', data);
        if (res.code === 200) {
            alert('修改成功');
            setUser({
                ...getUser(),
                username: document.getElementById('username').value,
                studentNo: data.studentNo,
                phone: data.phone,
                email: data.email,
                avatar: data.avatar
            });
            renderTopNav();
        } else {
            alert(res.message);
        }
    });
}

function setupPasswordForm() {
    document.getElementById('passwordForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const data = {
            oldPassword: document.getElementById('oldPassword').value,
            newPassword: document.getElementById('newPassword').value
        };
        const res = await api.put('/users/password', data);
        if (res.code === 200) {
            alert('密码修改成功，请重新登录');
            logout();
        } else {
            alert(res.message);
        }
    });
}
