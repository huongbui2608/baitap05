<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Thêm Category Mới - Admin</title>
</head>
<body>
<div class="container py-3" style="max-width: 650px;">
  <div class="card shadow-sm border-0 rounded-3 p-4">
    <div class="d-flex justify-content-between align-items-center mb-3 pb-2 border-bottom">
      <h4 class="fw-bold text-primary mb-0"><i class="bi bi-folder-plus me-2"></i>Thêm Danh Mục Mới</h4>
      <a href="<c:url value="/admin/categories/searchpaginated"/>" class="btn btn-outline-secondary btn-sm">
        <i class="bi bi-arrow-left me-1"></i>Danh sách
      </a>
    </div>

    <c:if test="${not empty message}">
      <div class="alert alert-danger alert-dismissible fade show small" role="alert">
        <i class="bi bi-exclamation-triangle-fill me-1"></i>${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
      </div>
    </c:if>

    <form action="<c:url value="/admin/categories/save"/>" method="post" enctype="multipart/form-data" class="needs-validation" novalidate>
      <div class="mb-3">
        <label for="name" class="form-label fw-semibold small">Category name *</label>
        <input type="text" id="name" name="name" value="${category.name}" class="form-control" required minlength="2" placeholder="Nhập tên danh mục" autofocus>
      </div>

      <div class="mb-3">
        <label for="images" class="form-label fw-semibold small">Đường dẫn ảnh Online (URL):</label>
        <input type="text" id="images" name="images" value="${category.images}" class="form-control" placeholder="https://example.com/image.jpg">
      </div>

      <div class="mb-3">
        <label for="images1" class="form-label fw-semibold small">Hoặc tải ảnh từ máy tính (Multipart Upload):</label>
        <input type="file" id="images1" name="images1" accept="image/*" class="form-control">
      </div>

      <div class="mb-3">
        <label class="form-label fw-semibold small">Status:</label>
        <div class="d-flex gap-3 mt-1">
          <div class="form-check">
            <input class="form-check-input" type="radio" id="ston" name="status" value="1" ${empty category.status || category.status == 1 ? 'checked' : ''}>
            <label class="form-check-label text-success fw-medium" for="ston">Hoạt động</label>
          </div>
          <div class="form-check">
            <input class="form-check-input" type="radio" id="stoff" name="status" value="0" ${category.status == 0 ? 'checked' : ''}>
            <label class="form-check-label text-secondary fw-medium" for="stoff">Khóa</label>
          </div>
        </div>
      </div>

      <div class="d-flex justify-content-end gap-2 mt-4 pt-3 border-top">
        <a href="<c:url value="/admin/categories/searchpaginated"/>" class="btn btn-secondary px-3">Hủy</a>
        <button type="submit" class="btn btn-primary px-4 fw-semibold">Thêm Mới</button>
      </div>
    </form>
  </div>
</div>
</body>
</html>
