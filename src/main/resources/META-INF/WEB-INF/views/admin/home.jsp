<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Bảng Điều Khiển Quản Trị - Admin Dashboard</title>
</head>
<body>
<div class="container-fluid py-2">
  <div class="d-flex justify-content-between align-items-center mb-4 pb-2 border-bottom">
    <div>
      <h3 class="fw-bold text-primary mb-1">
        <i class="bi bi-speedometer2 me-2"></i>Bảng Điều Khiển (Admin Dashboard)
      </h3>
      <p class="text-muted small mb-0">Hệ thống Quản lý VideoHub — Spring Boot & Spring Data JPA</p>
    </div>
    <div>
      <span class="badge bg-danger px-3 py-2 fs-6">
        <i class="bi bi-shield-check me-1"></i>Role: Quản trị viên
      </span>
    </div>
  </div>

  <!-- Thống kê tổng quan -->
  <div class="row g-4 mb-4">
    <!-- Category Card -->
    <div class="col-md-4">
      <div class="card border-0 shadow-sm rounded-3 p-3 bg-primary text-white h-100">
        <div class="d-flex justify-content-between align-items-center">
          <div>
            <div class="text-white-50 text-uppercase fw-semibold small">Tổng Danh Mục</div>
            <h2 class="fw-bold my-2">${totalCategories}</h2>
            <a href="<c:url value="/admin/categories/searchpaginated"/>" class="text-white small text-decoration-none fw-semibold">
              Quản lý Danh mục <i class="bi bi-arrow-right"></i>
            </a>
          </div>
          <div class="bg-white bg-opacity-25 rounded-circle p-3 text-white fs-2">
            <i class="bi bi-folder2-open"></i>
          </div>
        </div>
      </div>
    </div>

    <!-- User Card -->
    <div class="col-md-4">
      <div class="card border-0 shadow-sm rounded-3 p-3 bg-success text-white h-100">
        <div class="d-flex justify-content-between align-items-center">
          <div>
            <div class="text-white-50 text-uppercase fw-semibold small">Tổng Người Dùng</div>
            <h2 class="fw-bold my-2">${totalUsers}</h2>
            <a href="<c:url value="/admin/users/searchpaginated"/>" class="text-white small text-decoration-none fw-semibold">
              Quản lý Người dùng <i class="bi bi-arrow-right"></i>
            </a>
          </div>
          <div class="bg-white bg-opacity-25 rounded-circle p-3 text-white fs-2">
            <i class="bi bi-people-fill"></i>
          </div>
        </div>
      </div>
    </div>

    <!-- Video Card -->
    <div class="col-md-4">
      <div class="card border-0 shadow-sm rounded-3 p-3 bg-info text-white h-100">
        <div class="d-flex justify-content-between align-items-center">
          <div>
            <div class="text-white-50 text-uppercase fw-semibold small">Tổng Video</div>
            <h2 class="fw-bold my-2">${totalVideos}</h2>
            <a href="<c:url value="/admin/videos"/>" class="text-white small text-decoration-none fw-semibold">
              Quản lý Video <i class="bi bi-arrow-right"></i>
            </a>
          </div>
          <div class="bg-white bg-opacity-25 rounded-circle p-3 text-white fs-2">
            <i class="bi bi-camera-reels-fill"></i>
          </div>
        </div>
      </div>
    </div>
  </div>

  <!-- Lối tắt nhanh -->
  <div class="card border-0 shadow-sm rounded-3 p-4">
    <h5 class="fw-bold text-dark mb-3"><i class="bi bi-lightning-charge me-2 text-warning"></i>Thao tác nhanh</h5>
    <div class="d-flex flex-wrap gap-2">
      <a href="<c:url value="/admin/categories/searchpaginated"/>" class="btn btn-outline-primary px-3">
        <i class="bi bi-folder2-open me-1"></i>Danh sách Category
      </a>
      <a href="<c:url value="/admin/categories/add"/>" class="btn btn-primary px-3">
        <i class="bi bi-folder-plus me-1"></i>+ Thêm Category mới
      </a>
      <a href="<c:url value="/admin/users/searchpaginated"/>" class="btn btn-outline-success px-3">
        <i class="bi bi-people me-1"></i>Danh sách Người dùng
      </a>
      <a href="<c:url value="/admin/users/add"/>" class="btn btn-success px-3">
        <i class="bi bi-person-plus me-1"></i>+ Thêm Người dùng mới
      </a>
      <a href="<c:url value="/admin/videos"/>" class="btn btn-outline-info px-3">
        <i class="bi bi-camera-reels me-1"></i>Danh sách Video
      </a>
      <a href="<c:url value="/home"/>" class="btn btn-outline-secondary px-3" target="_blank">
        <i class="bi bi-globe me-1"></i>Xem trang chủ Web
      </a>
    </div>
  </div>
</div>
</body>
</html>
