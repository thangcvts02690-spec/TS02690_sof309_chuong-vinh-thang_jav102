<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8"/>
    <title>Đăng nhập — Pet Spa Mini</title>
    <style>
        body { font-family: system-ui, sans-serif; background: #f8fafc; margin: 0; padding: 40px 16px; color: #1e293b; }
        .card { max-width: 420px; margin: 0 auto; background: #fff; padding: 28px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.08); }
        h1 { margin-top: 0; font-size: 22px; text-align: center; }
        label { display: block; font-size: 13px; font-weight: 600; margin: 12px 0 4px; }
        input { width: 100%; padding: 9px 10px; box-sizing: border-box; border: 1px solid #cbd5e1; border-radius: 6px; }
        button { width: 100%; margin-top: 18px; padding: 10px; background: #2563eb; color: #fff; border: none; border-radius: 6px; font-weight: 600; cursor: pointer; }
        .alert-error { background: #fee2e2; color: #b91c1c; padding: 10px 12px; border-radius: 6px; margin-bottom: 12px; font-size: 14px; }
        .alert-success { background: #dcfce7; color: #15803d; padding: 10px 12px; border-radius: 6px; margin-bottom: 12px; font-size: 14px; }
        .link-row { margin-top: 14px; text-align: center; font-size: 14px; }
        a { color: #2563eb; text-decoration: none; }
    </style>
</head>
<body>
<div class="card">
    <h1>Pet Spa Mini</h1>

    <c:if test="${not empty error}">
        <div id="error-msg" class="alert-error">${error}</div>
    </c:if>
    <c:if test="${not empty success}">
        <div id="success-msg" class="alert-success">${success}</div>
    </c:if>

    <form id="login-form" method="post" action="${pageContext.request.contextPath}/login">
        <label for="username">Tên đăng nhập</label>
        <input id="username" name="username" type="text" placeholder="admin" required/>

        <label for="password">Mật khẩu</label>
        <input id="password" name="password" type="password" placeholder="••••••" required/>

        <button id="btn-login" type="submit">Đăng nhập</button>
    </form>

    <div class="link-row">
        Chưa có tài khoản? <a id="link-register" href="${pageContext.request.contextPath}/register">Đăng ký ngay</a>
    </div>
</div>
</body>
</html>
