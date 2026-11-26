<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Quản lý Người dùng (Users) - Admin</title>
</head>
<body>
<div class="container-fluid py-2">
  <div class="card shadow-sm border-0 rounded-3 p-4">
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-4 pb-2 border-bottom gap-2">
      <div>
        <h3 class="fw-bold text-primary mb-1">
          <i class="bi bi-people-fill me-2"></i>Quản lý Người dùng (User CRUD)
        </h3>
        <p class="text-muted small mb-0">Quản lý danh sách tài khoản, phân quyền, tìm kiếm và phân trang bằng Spring Boot & Spring Data JPA</p>
      </div>
      <div>
        <a href="<c:url value="/admin/user/add"/>" class="btn btn-primary fw-semibold shadow-sm">
          <i class="bi bi-person-plus-fill me-1"></i>+ Thêm Người Dùng Mới
        </a>
      </div>
    </div>

    <!-- Thông báo thao tác -->
    <c:if test="${not empty message}">
      <div class="alert alert-success alert-dismissible fade show small" role="alert">
        <i class="bi bi-check-circle-fill me-2"></i>${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
      </div>
    </c:if>
    <c:if test="${not empty alert}">
      <div class="alert alert-danger alert-dismissible fade show small" role="alert">
        <i class="bi bi-exclamation-triangle-fill me-2"></i>${alert}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
      </div>
    </c:if>

    <!-- THANH TÌM KIẾM USER (Yêu cầu 2: Tìm kiếm theo username, fullname, email, phone) -->
    <div class="row mb-3">
      <div class="col-md-6 col-lg-5">
        <form action="<c:url value="/admin/users"/>" method="get" class="d-flex gap-2">
          <div class="input-group">
            <span class="input-group-text bg-white"><i class="bi bi-search text-muted"></i></span>
            <input type="text" name="keyword" value="${keyword}" class="form-control" placeholder="Tìm theo tên đăng nhập, họ tên, email, SĐT...">
            <button type="submit" class="btn btn-secondary px-3">Tìm kiếm</button>
          </div>
          <c:if test="${not empty keyword}">
            <a href="<c:url value="/admin/users"/>" class="btn btn-outline-secondary" title="Đặt lại tìm kiếm">
              <i class="bi bi-x-lg"></i>
            </a>
          </c:if>
        </form>
      </div>
      <div class="col-md-6 col-lg-7 text-md-end text-muted small align-self-center mt-2 mt-md-0">
        Tìm thấy <strong>${totalItems}</strong> người dùng
        <c:if test="${not empty keyword}">
          với từ khóa: "<em>${keyword}</em>"
        </c:if>
      </div>
    </div>

    <!-- BẢNG DANH SÁCH USER -->
    <div class="table-responsive">
      <table class="table table-hover align-middle border">
        <thead class="table-dark">
          <tr>
            <th style="width: 50px;" class="text-center">STT</th>
            <th style="width: 70px;" class="text-center">ID</th>
            <th style="width: 80px;" class="text-center">Avatar</th>
            <th>Tên đăng nhập / Họ tên</th>
            <th>Email</th>
            <th>Số điện thoại</th>
            <th style="width: 120px;" class="text-center">Quyền hạn</th>
            <th style="width: 130px;" class="text-center">Trạng thái</th>
            <th style="width: 180px;" class="text-center">Thao tác</th>
          </tr>
        </thead>
        <tbody>
          <c:choose>
            <c:when test="${empty listUsers}">
              <tr>
                <td colspan="9" class="text-center py-5 text-muted">
                  <i class="bi bi-person-x fs-1 d-block mb-2 text-secondary"></i>
                  Chưa có người dùng nào phù hợp với yêu cầu tìm kiếm.
                </td>
              </tr>
            </c:when>
            <c:otherwise>
              <c:forEach items="${listUsers}" var="u" varStatus="stt">
                <tr>
                  <td class="text-center text-muted fw-semibold">${(currentPage * size) + stt.index + 1}</td>
                  <td class="text-center"><span class="badge bg-light text-dark border">#${u.id}</span></td>
                  <td class="text-center">
                    <c:choose>
                      <c:when test="${not empty u.avatar && (u.avatar.startsWith('http://') || u.avatar.startsWith('https://'))}">
                        <img src="${u.avatar}" class="rounded-circle shadow-sm object-fit-cover" width="45" height="45" alt="${u.userName}" />
                      </c:when>
                      <c:when test="${not empty u.avatar}">
                        <img src="<c:url value="/image?fname=${u.avatar}" />" class="rounded-circle shadow-sm object-fit-cover" width="45" height="45" alt="${u.userName}" />
                      </c:when>
                      <c:otherwise>
                        <div class="rounded-circle bg-primary-subtle text-primary fw-bold d-flex align-items-center justify-content-center mx-auto" style="width: 45px; height: 45px; font-size: 1.1rem;">
                          ${u.userName.substring(0, 1).toUpperCase()}
                        </div>
                      </c:otherwise>
                    </c:choose>
                  </td>
                  <td>
                    <div class="fw-bold text-dark">${u.userName}</div>
                    <div class="text-muted small">${not empty u.fullName ? u.fullName : '(Chưa cập nhật họ tên)'}</div>
                  </td>
                  <td>
                    <a href="mailto:${u.email}" class="text-decoration-none text-body">${u.email}</a>
                  </td>
                  <td>
                    <span class="text-muted">${not empty u.phone ? u.phone : '—'}</span>
                  </td>
                  <td class="text-center">
                    <c:choose>
                      <c:when test="${u.roleid == 1}">
                        <span class="badge bg-danger-subtle text-danger border border-danger-subtle px-2 py-1">
                          <i class="bi bi-shield-lock-fill me-1"></i>Admin
                        </span>
                      </c:when>
                      <c:when test="${u.roleid == 2}">
                        <span class="badge bg-primary-subtle text-primary border border-primary-subtle px-2 py-1">
                          <i class="bi bi-person-workspace me-1"></i>Manager
                        </span>
                      </c:when>
                      <c:otherwise>
                        <span class="badge bg-secondary-subtle text-secondary border border-secondary-subtle px-2 py-1">
                          <i class="bi bi-person me-1"></i>User
                        </span>
                      </c:otherwise>
                    </c:choose>
                  </td>
                  <td class="text-center">
                    <c:choose>
                      <c:when test="${u.active}">
                        <a href="<c:url value="/admin/user/toggle-status?id=${u.id}"/>" class="badge bg-success-subtle text-success border border-success-subtle px-2 py-1 text-decoration-none" title="Bấm để khóa tài khoản">
                          <i class="bi bi-check-circle-fill me-1"></i>Hoạt động
                        </a>
                      </c:when>
                      <c:otherwise>
                        <a href="<c:url value="/admin/user/toggle-status?id=${u.id}"/>" class="badge bg-danger-subtle text-danger border border-danger-subtle px-2 py-1 text-decoration-none" title="Bấm để kích hoạt tài khoản">
                          <i class="bi bi-lock-fill me-1"></i>Đã khóa
                        </a>
                      </c:otherwise>
                    </c:choose>
                  </td>
                  <td class="text-center">
                    <div class="btn-group btn-group-sm">
                      <a href="<c:url value='/admin/user/edit?id=${u.id}'/>" class="btn btn-outline-primary" title="Chỉnh sửa">
                        <i class="bi bi-pencil-square me-1"></i>Sửa
                      </a>
                      <a href="<c:url value='/admin/user/delete?id=${u.id}'/>" class="btn btn-outline-danger" onclick="return confirm('Bạn có chắc chắn muốn xóa tài khoản [${u.userName}] không?')" title="Xóa">
                        <i class="bi bi-trash me-1"></i>Xóa
                      </a>
                    </div>
                  </td>
                </tr>
              </c:forEach>
            </c:otherwise>
          </c:choose>
        </tbody>
      </table>
    </div>

    <!-- THANH PHÂN TRANG (Yêu cầu 2: Phân trang Pageable) -->
    <c:if test="${totalPages > 1}">
      <div class="d-flex flex-wrap justify-content-between align-items-center mt-3 pt-3 border-top">
        <div class="text-muted small mb-2 mb-md-0">
          Trang <strong>${currentPage + 1}</strong> / <strong>${totalPages}</strong> (Hiển thị ${listUsers.size()} / ${totalItems} người dùng)
        </div>
        <nav aria-label="Phân trang người dùng">
          <ul class="pagination pagination-sm mb-0">
            <!-- Nút Trước -->
            <li class="page-item ${currentPage <= 0 ? 'disabled' : ''}">
              <a class="page-link" href="<c:url value="/admin/users?keyword=${keyword}&page=${currentPage - 1}&size=${size}"/>">
                <i class="bi bi-chevron-left"></i> Trước
              </a>
            </li>

            <!-- Các trang số -->
            <c:forEach begin="0" end="${totalPages - 1}" var="p">
              <li class="page-item ${p == currentPage ? 'active' : ''}">
                <a class="page-link" href="<c:url value="/admin/users?keyword=${keyword}&page=${p}&size=${size}"/>">${p + 1}</a>
              </li>
            </c:forEach>

            <!-- Nút Sau -->
            <li class="page-item ${currentPage >= totalPages - 1 ? 'disabled' : ''}">
              <a class="page-link" href="<c:url value="/admin/users?keyword=${keyword}&page=${currentPage + 1}&size=${size}"/>">
                Sau <i class="bi bi-chevron-right"></i>
              </a>
            </li>
          </ul>
        </nav>
      </div>
    </c:if>

  </div>
</div>
</body>
</html>
