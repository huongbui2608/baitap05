<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Chỉnh Sửa Người Dùng - Admin</title>
</head>
<body>
<div class="container py-3" style="max-width: 700px;">
  <div class="card shadow-sm border-0 rounded-3 p-4">
    <div class="d-flex justify-content-between align-items-center mb-3 pb-2 border-bottom">
      <h4 class="fw-bold text-primary mb-0"><i class="bi bi-person-gear me-2"></i>Chỉnh Sửa Người Dùng</h4>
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

    <form action="<c:url value="/admin/users/update"/>" method="post" enctype="multipart/form-data">
      <input type="hidden" name="id" value="${user.id}">

      <div class="row g-3">
        <div class="col-md-6">
          <label class="form-label fw-semibold small">Username:</label>
          <input type="text" class="form-control bg-light" value="${user.userName}" readonly>
        </div>

        <div class="col-md-6">
          <label for="fullname" class="form-label fw-semibold small">Full name *</label>
          <input type="text" id="fullname" name="fullname" value="${user.fullName}" class="form-control" required minlength="2">
        </div>

        <div class="col-md-6">
          <label for="email" class="form-label fw-semibold small">Email *</label>
          <input type="email" id="email" name="email" value="${user.email}" class="form-control" required>
        </div>

        <div class="col-md-6">
          <label for="phone" class="form-label fw-semibold small">Phone:</label>
          <input type="tel" id="phone" name="phone" value="${user.phone}" class="form-control">
        </div>

        <div class="col-md-6">
          <label for="password" class="form-label fw-semibold small">Mật khẩu mới (Nếu đổi):</label>
          <input type="password" id="password" name="password" class="form-control" placeholder="Để trống nếu giữ nguyên">
        </div>

        <div class="col-md-6">
          <label for="roleid" class="form-label fw-semibold small">Role:</label>
          <select id="roleid" name="roleid" class="form-select">
            <option value="5" ${user.roleid == 5 ? 'selected' : ''}>User</option>
            <option value="2" ${user.roleid == 2 ? 'selected' : ''}>Manager</option>
            <option value="1" ${user.roleid == 1 ? 'selected' : ''}>Admin</option>
          </select>
        </div>

        <div class="col-12">
          <label class="form-label fw-semibold small">Avatar hiện tại:</label>
          <div class="d-flex align-items-center gap-3 p-3 bg-light rounded border mb-2">
            <c:choose>
              <c:when test="${not empty user.avatar && (user.avatar.startsWith('http://') || user.avatar.startsWith('https://'))}">
                <img src="${user.avatar}" class="rounded-circle shadow-sm object-fit-cover" width="60" height="60" alt="${user.userName}" />
              </c:when>
              <c:when test="${not empty user.avatar}">
                <img src="<c:url value="/image?fname=${user.avatar}" />" class="rounded-circle shadow-sm object-fit-cover" width="60" height="60" alt="${user.userName}" />
              </c:when>
              <c:otherwise>
                <div class="rounded-circle bg-primary-subtle text-primary fw-bold d-flex align-items-center justify-content-center" style="width: 60px; height: 60px; font-size: 1.5rem;">
                  ${user.userName.substring(0, 1).toUpperCase()}
                </div>
              </c:otherwise>
            </c:choose>
            <div class="flex-grow-1">
              <label for="avatarFile" class="form-label fw-semibold small mb-1">Tải ảnh avatar mới (Cloudinary):</label>
              <input type="file" id="avatarFile" name="avatarFile" accept="image/*" class="form-control form-control-sm">
            </div>
          </div>
        </div>

        <div class="col-12">
          <div class="form-check form-switch mt-1">
            <input class="form-check-input" type="checkbox" id="active" name="active" value="true" ${user.active ? 'checked' : ''}>
            <label class="form-check-label fw-medium ${user.active ? 'text-success' : 'text-danger'}" for="active">
              ${user.active ? 'Tài khoản đang Hoạt động' : 'Tài khoản đang bị Khóa'}
            </label>
          </div>
        </div>
      </div>

      <div class="d-flex justify-content-end gap-2 mt-4 pt-3 border-top">
        <a href="<c:url value="/admin/users/searchpaginated"/>" class="btn btn-secondary px-3">Hủy</a>
        <button type="submit" class="btn btn-primary px-4 fw-semibold">Lưu Thay Đổi</button>
      </div>
    </form>
  </div>
</div>
</body>
</html>
