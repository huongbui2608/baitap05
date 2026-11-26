<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Thêm Người Dùng Mới - Admin</title>
</head>
<body>
<div class="container py-3" style="max-width: 700px;">
  <div class="card shadow-sm border-0 rounded-3 p-4">
    <div class="d-flex justify-content-between align-items-center mb-3 pb-2 border-bottom">
      <h4 class="fw-bold text-primary mb-0">
        <i class="bi bi-person-plus-fill me-2"></i>Thêm Người Dùng Mới
      </h4>
      <a href="<c:url value="/admin/users"/>" class="btn btn-outline-secondary btn-sm">
        <i class="bi bi-arrow-left me-1"></i>Danh sách
      </a>
    </div>

    <!-- Alert cảnh báo nếu có lỗi từ Server -->
    <c:if test="${not empty alert}">
      <div class="alert alert-danger alert-dismissible fade show small" role="alert">
        <i class="bi bi-exclamation-triangle-fill me-2"></i>${alert}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
      </div>
    </c:if>

    <!-- FORM THÊM USER VỚI VALIDATION (Yêu cầu 2) -->
    <form action="<c:url value="/admin/user/save"/>" method="post" enctype="multipart/form-data" class="needs-validation" novalidate onsubmit="return validateUserForm(event)">
      
      <div class="row g-3">
        <div class="col-md-6">
          <label for="username" class="form-label fw-semibold small">Tên đăng nhập (Username) *</label>
          <div class="input-group">
            <span class="input-group-text"><i class="bi bi-person"></i></span>
            <input type="text" id="username" name="username" value="${user.userName}" class="form-control" required minlength="3" placeholder="VD: johndoe" autofocus>
          </div>
          <div class="invalid-feedback small">Tên đăng nhập tối thiểu 3 ký tự.</div>
        </div>

        <div class="col-md-6">
          <label for="fullname" class="form-label fw-semibold small">Họ và tên (Full Name) *</label>
          <input type="text" id="fullname" name="fullname" value="${user.fullName}" class="form-control" required minlength="2" placeholder="VD: Nguyễn Văn A">
          <div class="invalid-feedback small">Họ và tên tối thiểu 2 ký tự.</div>
        </div>

        <div class="col-md-6">
          <label for="email" class="form-label fw-semibold small">Email *</label>
          <div class="input-group">
            <span class="input-group-text"><i class="bi bi-envelope"></i></span>
            <input type="email" id="email" name="email" value="${user.email}" class="form-control" required placeholder="name@example.com">
          </div>
          <div class="invalid-feedback small">Vui lòng nhập định dạng email hợp lệ.</div>
        </div>

        <div class="col-md-6">
          <label for="phone" class="form-label fw-semibold small">Số điện thoại:</label>
          <div class="input-group">
            <span class="input-group-text"><i class="bi bi-telephone"></i></span>
            <input type="tel" id="phone" name="phone" value="${user.phone}" class="form-control" placeholder="VD: 0912345678">
          </div>
        </div>

        <div class="col-md-6">
          <label for="password" class="form-label fw-semibold small">Mật khẩu ban đầu *</label>
          <div class="input-group">
            <span class="input-group-text"><i class="bi bi-key"></i></span>
            <input type="password" id="password" name="password" class="form-control" required minlength="6" placeholder="Tối thiểu 6 ký tự">
          </div>
          <div class="invalid-feedback small">Mật khẩu tối thiểu 6 ký tự.</div>
        </div>

        <div class="col-md-6">
          <label for="roleid" class="form-label fw-semibold small">Phân quyền (Role) *</label>
          <select id="roleid" name="roleid" class="form-select">
            <option value="5" selected>Người dùng (User - Role 5)</option>
            <option value="2">Quản lý (Manager - Role 2)</option>
            <option value="1">Quản trị viên (Admin - Role 1)</option>
          </select>
        </div>

        <div class="col-12">
          <label for="avatarFile" class="form-label fw-semibold small">Ảnh đại diện (Avatar - Tải lên Cloudinary):</label>
          <input type="file" id="avatarFile" name="avatarFile" accept="image/*" class="form-control">
          <div class="form-text small text-muted">Hỗ trợ định dạng JPG, PNG, WEBP. Ảnh sẽ được tự động lưu trữ lên Cloudinary.</div>
        </div>

        <div class="col-12">
          <label class="form-label fw-semibold small">Trạng thái kích hoạt:</label>
          <div class="form-check form-switch mt-1">
            <input class="form-check-input" type="checkbox" id="active" name="active" value="true" checked>
            <label class="form-check-label fw-medium text-success" for="active">
              Kích hoạt tài khoản ngay (Cho phép đăng nhập)
            </label>
          </div>
        </div>
      </div>

      <div class="d-flex justify-content-end gap-2 mt-4 pt-3 border-top">
        <a href="<c:url value="/admin/users"/>" class="btn btn-secondary px-3">Hủy</a>
        <button type="submit" class="btn btn-primary px-4 fw-semibold">
          <i class="bi bi-person-check-fill me-1"></i>Thêm Người Dùng
        </button>
      </div>
    </form>
  </div>
</div>

<script>
function validateUserForm(event) {
  var form = event.target;
  if (!form.checkValidity()) {
    event.preventDefault();
    event.stopPropagation();
    form.classList.add('was-validated');
    return false;
  }
  return true;
}
</script>
</body>
</html>
