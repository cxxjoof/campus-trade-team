document.addEventListener('DOMContentLoaded', () => {
    const loginForm = document.getElementById('loginForm');
    const registerForm = document.getElementById('registerForm');

    if (loginForm) {
        loginForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const data = {
                username: document.getElementById('username').value.trim(),
                password: document.getElementById('password').value
            };
            const res = await api.post('/users/login', data);
            if (res.code === 200) {
                setToken(res.data.token);
                setUser(res.data);
                if (res.data.role === 'admin') {
                    goTo('pages/admin/dashboard.html');
                    return;
                }
                goTo('index.html');
            } else {
                alert(res.message);
            }
        });
    }

    if (registerForm) {
        registerForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const password = document.getElementById('password').value;
            const confirmPassword = document.getElementById('confirmPassword').value;
            if (password !== confirmPassword) {
                alert('两次输入的密码不一致');
                return;
            }
            const data = {
                username: document.getElementById('username').value.trim(),
                password,
                studentNo: document.getElementById('studentNo').value.trim(),
                phone: document.getElementById('phone').value.trim(),
                email: document.getElementById('email').value.trim(),
                avatar: document.getElementById('avatar').value.trim()
            };
            const res = await api.post('/users/register', data);
            if (res.code === 200) {
                alert('注册成功，请登录');
                window.location.href = 'login.html';
            } else {
                alert(res.message);
            }
        });
    }
});
