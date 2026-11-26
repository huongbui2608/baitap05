<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Thêm Người Dùng - Admin</title>
</head>
<body>
<div class="container py-3" style="max-width: 700px;">
  <div class="card shadow-sm border-0 rounded-3 p-4">
    <div class="d-flex justify-content-between align-items-center mb-3 pb-2 border-bottom">
      <h4 class="fw-bold text-primary mb-0"><i class="bi bi-person-plus-fill me-2"></i>Thêm Người Dùng Mới</h4>
      <a href="<c:url value="/admin/users/searchpaginated"/>" class="btn btn-outline-secondary btn-sm">
        <i class="bi bi-arrow-left me-1"></i>Danh sách
      </a>
    </div>

    <c:if test="${not empty message}">
      <div class="alert alert-danger alert-dismissible fade show small" role="alert">
        <i class="bi bi-exclamation-triangle-fill me-1"></i>${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
      </div>
    </c:if>

    <form action="<c:url value="/admin/users/save"/>" method="post" enctype="multipart/form-data">
      <div class="row g-3">
        <div class="col-md-6">
          <label for="username" class="form-label fw-semibold small">Username *</label>
          <input type="text" id="username" name="username" value="${user.userName}" class="form-control" required minlength="3" placeholder="Nhập username" autofocus>
        </div>
        <div class="col-md-6">
          <label for="fullname" class="form-label fw-semibold small">Full name *</label>
          <input type="text" id="fullname" name="fullname" value="${user.fullName}" class="form-control" required minlength="2" placeholder="Nhập họ tên">
        </div>
        <div class="col-md-6">
          <label for="email" class="form-label fw-semibold small">Email *</label>
          <input type="email" id="email" name="email" value="${user.email}" class="form-control" required placeholder="email@example.com">
        </div>
        <div class="col-md-6">
          <label for="phone" class="form-label fw-semibold small">Phone:</label>
          <input type="tel" id="phone" name="phone" value="${user.phone}" class="form-control" placeholder="0912345678">
        </div>
        <div class="col-md-6">
          <label for="password" class="form-label fw-semibold small">Password *</label>
          <input type="password" id="password" name="password" class="form-control" required minlength="6" placeholder="Tối thiểu 6 ký tự">
        </div>
        <div class="col-md-6">
          <label for="roleid" class="form-label fw-semibold small">Role:</label>
          <select id="roleid" name="roleid" class="form-select">
            <option value="5">User</option>
            <option value="2">Manager</option>
            <option value="1">Admin</option>
          </select>
        </div>
        <div class="col-12">
          <label for="avatarFile" class="form-label fw-semibold small">Avatar (Cloudinary):</label>
          <input type="file" id="avatarFile" name="avatarFile" accept="image/*" class="form-control">
        </div>
        <div class="col-12">
          <div class="form-check form-switch mt-1">
            <input class="form-check-input" type="checkbox" id="active" name="active" value="true" checked>
            <label class="form-check-label fw-medium text-success" for="active">Kích hoạt tài khoản ngay</label>
          </div>
        </div>
      </div>

      <div class="d-flex justify-content-end gap-2 mt-4 pt-3 border-top">
        <a href="<c:url value="/admin/users/searchpaginated"/>" class="btn btn-secondary px-3">Hủy</a>
        <button type="submit" class="btn btn-primary px-4 fw-semibold">Thêm Người Dùng</button>
      </div>
    </form>
  </div>
</div>
</body>
</html>
