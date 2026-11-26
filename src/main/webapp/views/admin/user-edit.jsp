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
      <h4 class="fw-bold text-primary mb-0">
        <i class="bi bi-person-gear me-2"></i>Chỉnh Sửa Người Dùng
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

    <!-- FORM SỬA THÔNG TIN USER (Yêu cầu 2) -->
    <form action="<c:url value="/admin/user/update"/>" method="post" enctype="multipart/form-data" class="needs-validation" novalidate onsubmit="return validateEditUserForm(event)">
      <input type="hidden" name="id" value="${user.id}">

      <div class="row g-3">
        <!-- Tên đăng nhập (Readonly) -->
        <div class="col-md-6">
          <label class="form-label fw-semibold small">Tên đăng nhập (Username):</label>
          <div class="input-group">
            <span class="input-group-text"><i class="bi bi-lock-fill text-muted"></i></span>
            <input type="text" class="form-control bg-light" value="${user.userName}" readonly>
          </div>
          <div class="form-text small text-muted">Tên đăng nhập không thể thay đổi.</div>
        </div>

        <!-- Họ và tên -->
        <div class="col-md-6">
          <label for="fullname" class="form-label fw-semibold small">Họ và tên (Full Name) *</label>
          <input type="text" id="fullname" name="fullname" value="${user.fullName}" class="form-control" required minlength="2" autofocus>
          <div class="invalid-feedback small">Họ và tên tối thiểu 2 ký tự.</div>
        </div>

        <!-- Email -->
        <div class="col-md-6">
          <label for="email" class="form-label fw-semibold small">Email *</label>
          <div class="input-group">
            <span class="input-group-text"><i class="bi bi-envelope"></i></span>
            <input type="email" id="email" name="email" value="${user.email}" class="form-control" required>
          </div>
          <div class="invalid-feedback small">Vui lòng nhập email hợp lệ.</div>
        </div>

        <!-- Số điện thoại -->
        <div class="col-md-6">
          <label for="phone" class="form-label fw-semibold small">Số điện thoại:</label>
          <div class="input-group">
            <span class="input-group-text"><i class="bi bi-telephone"></i></span>
            <input type="tel" id="phone" name="phone" value="${user.phone}" class="form-control" placeholder="0912345678">
          </div>
        </div>

        <!-- Đổi mật khẩu mới (Tùy chọn) -->
        <div class="col-md-6">
          <label for="password" class="form-label fw-semibold small">Mật khẩu mới (Nếu muốn đổi):</label>
          <div class="input-group">
            <span class="input-group-text"><i class="bi bi-key"></i></span>
            <input type="password" id="password" name="password" class="form-control" placeholder="Để trống nếu giữ nguyên">
          </div>
          <div class="form-text small text-muted">Để trống nếu không muốn đổi mật khẩu.</div>
        </div>

        <!-- Phân quyền -->
        <div class="col-md-6">
          <label for="roleid" class="form-label fw-semibold small">Phân quyền (Role) *</label>
          <select id="roleid" name="roleid" class="form-select">
            <option value="5" ${user.roleid == 5 ? 'selected' : ''}>Người dùng (User - Role 5)</option>
            <option value="2" ${user.roleid == 2 ? 'selected' : ''}>Quản lý (Manager - Role 2)</option>
            <option value="1" ${user.roleid == 1 ? 'selected' : ''}>Quản trị viên (Admin - Role 1)</option>
          </select>
        </div>

        <!-- Ảnh đại diện hiện tại & Upload mới -->
        <div class="col-12">
          <label class="form-label fw-semibold small">Ảnh đại diện hiện tại:</label>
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
              <label for="avatarFile" class="form-label fw-semibold small mb-1">Tải ảnh đại diện mới (Cloudinary):</label>
              <input type="file" id="avatarFile" name="avatarFile" accept="image/*" class="form-control form-control-sm">
            </div>
          </div>
        </div>

        <!-- Trạng thái Active -->
        <div class="col-12">
          <label class="form-label fw-semibold small">Trạng thái tài khoản:</label>
          <div class="form-check form-switch mt-1">
            <input class="form-check-input" type="checkbox" id="active" name="active" value="true" ${user.active ? 'checked' : ''}>
            <label class="form-check-label fw-medium ${user.active ? 'text-success' : 'text-danger'}" for="active">
              ${user.active ? 'Tài khoản đang Hoạt động (Active)' : 'Tài khoản đang bị Khóa (Inactive)'}
            </label>
          </div>
        </div>
      </div>

      <div class="d-flex justify-content-end gap-2 mt-4 pt-3 border-top">
        <a href="<c:url value="/admin/users"/>" class="btn btn-secondary px-3">Hủy</a>
        <button type="submit" class="btn btn-primary px-4 fw-semibold">
          <i class="bi bi-check2-circle me-1"></i>Lưu Thay Đổi
        </button>
      </div>
    </form>
  </div>
</div>

<script>
function validateEditUserForm(event) {
  var form = event.target;
  var pass = document.getElementById('password').value;
  if (pass && pass.length > 0 && pass.length < 6) {
    alert('Mật khẩu mới phải có tối thiểu 6 ký tự!');
    event.preventDefault();
    return false;
  }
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
