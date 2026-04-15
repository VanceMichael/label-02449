<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>登录 - 学生成绩管理系统</title>
    <link rel="stylesheet" href="css/style.css">
    <style>
        /* 登录页专用：浅色输入框+深色文字，确保可读性，避免被 .form-group 覆盖 */
        .login-container .form-group label {
            color: #fff !important;
        }
        .login-container .form-group input,
        #username, #password {
            background: #fff !important;
            color: #1f2937 !important;
            -webkit-text-fill-color: #1f2937 !important;
            border-color: rgba(255,255,255,0.5) !important;
            caret-color: #1f2937 !important;
            font-size: 16px !important;
        }
        #username::placeholder, #password::placeholder {
            color: #6b7280 !important;
            -webkit-text-fill-color: #6b7280 !important;
        }
        #username::-webkit-autofill, #password::-webkit-autofill,
        #username::-webkit-autofill:hover, #password::-webkit-autofill:hover,
        #username::-webkit-autofill:focus, #password::-webkit-autofill:focus {
            -webkit-text-fill-color: #1f2937 !important;
            -webkit-box-shadow: 0 0 0 1000px #fff inset !important;
        }
    </style>
</head>
<body>
    <div class="login-container">
        <div class="login-box">
            <div class="login-logo">🎓</div>
            <h2 class="login-title">学生成绩管理系统</h2>
            <p class="login-subtitle">Student Score Management System</p>
            <form class="login-form" id="loginForm" onsubmit="return handleLogin(event)">
                <div class="form-group login-field">
                    <label for="username">用户名</label>
                    <input type="text" id="username" name="username" placeholder="请输入用户名" required>
                </div>
                <div class="form-group login-field">
                    <label for="password">密码</label>
                    <input type="password" id="password" name="password" placeholder="请输入密码" required>
                </div>
                <button type="submit" class="btn-login" id="btnLogin">
                    <span>登 录</span>
                </button>
            </form>
        </div>
    </div>

    <script src="js/config.js"></script>
    <script src="js/common.js"></script>
    <script>
        async function handleLogin(e) {
            e.preventDefault();
            const username = document.getElementById('username').value.trim();
            const password = document.getElementById('password').value;
            if (!username || !password) {
                Toast.error('请输入用户名和密码');
                return false;
            }
            const btn = document.getElementById('btnLogin');
            btn.disabled = true;
            btn.innerHTML = '<span>登录中...</span>';
            try {
                const result = await Http.post(AppConfig.API.USER, { 
                    action: AppConfig.ACTION.LOGIN, 
                    username, 
                    password 
                });
                if (result && result.code === AppConfig.HTTP_STATUS.OK) {
                    Toast.success('登录成功，正在跳转...');
                    setTimeout(() => window.location.href = 'index.jsp', 1000);
                } else {
                    Toast.error(result ? result.message : '登录失败');
                    btn.disabled = false;
                    btn.innerHTML = '<span>登 录</span>';
                }
            } catch (error) {
                Toast.error(AppConfig.ERROR_MSG.NETWORK_ERROR);
                btn.disabled = false;
                btn.innerHTML = '<span>登 录</span>';
            }
            return false;
        }
    </script>
</body>
</html>
