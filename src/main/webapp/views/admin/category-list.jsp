<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Quản lý Danh mục (Categories) - Admin</title>
</head>
<body>
<div class="container-fluid py-2">
  <div class="card shadow-sm border-0 rounded-3 p-4">
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-4 pb-2 border-bottom gap-2">
      <div>
        <h3 class="fw-bold text-primary mb-1">
          <i class="bi bi-folder2-open me-2"></i>Quản lý Danh mục (Category CRUD)
        </h3>
        <p class="text-muted small mb-0">Quản lý danh sách danh mục video, hỗ trợ tìm kiếm và phân trang bằng Spring Boot & Spring Data JPA</p>
      </div>
      <div>
        <a href="<c:url value="/admin/category/add"/>" class="btn btn-primary fw-semibold shadow-sm">
          <i class="bi bi-plus-circle me-1"></i>+ Thêm Danh Mục Mới
        </a>
      </div>
    </div>

    <!-- Thông báo kết quả thao tác -->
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

    <!-- THANH TÌM KIẾM CATEGORY (Yêu cầu 2) -->
    <div class="row mb-3">
      <div class="col-md-6 col-lg-5">
        <form action="<c:url value="/admin/categories"/>" method="get" class="d-flex gap-2">
          <div class="input-group">
            <span class="input-group-text bg-white"><i class="bi bi-search text-muted"></i></span>
            <input type="text" name="keyword" value="${keyword}" class="form-control" placeholder="Tìm kiếm theo tên danh mục...">
            <button type="submit" class="btn btn-secondary px-3">Tìm kiếm</button>
          </div>
          <c:if test="${not empty keyword}">
            <a href="<c:url value="/admin/categories"/>" class="btn btn-outline-secondary" title="Đặt lại tìm kiếm">
              <i class="bi bi-x-lg"></i>
            </a>
          </c:if>
        </form>
      </div>
      <div class="col-md-6 col-lg-7 text-md-end text-muted small align-self-center mt-2 mt-md-0">
        Tìm thấy <strong>${totalItems}</strong> danh mục
        <c:if test="${not empty keyword}">
          với từ khóa: "<em>${keyword}</em>"
        </c:if>
      </div>
    </div>

    <!-- BẢNG DANH SÁCH CATEGORY -->
    <div class="table-responsive">
      <table class="table table-hover align-middle border">
        <thead class="table-dark">
          <tr>
            <th style="width: 60px;" class="text-center">STT</th>
            <th style="width: 80px;" class="text-center">ID</th>
            <th style="width: 140px;" class="text-center">Hình ảnh</th>
            <th>Tên danh mục</th>
            <th style="width: 150px;" class="text-center">Trạng thái</th>
            <th style="width: 160px;" class="text-center">Thao tác</th>
          </tr>
        </thead>
        <tbody>
          <c:choose>
            <c:when test="${empty listcate}">
              <tr>
                <td colspan="6" class="text-center py-5 text-muted">
                  <i class="bi bi-inbox fs-1 d-block mb-2 text-secondary"></i>
                  Chưa có danh mục nào phù hợp với yêu cầu tìm kiếm.
                </td>
              </tr>
            </c:when>
            <c:otherwise>
              <c:forEach items="${listcate}" var="cate" varStatus="stt">
                <tr>
                  <td class="text-center text-muted fw-semibold">${(currentPage * size) + stt.index + 1}</td>
                  <td class="text-center"><span class="badge bg-light text-dark border">#${cate.categoryId}</span></td>
                  <td class="text-center">
                    <c:choose>
                      <c:when test="${not empty cate.images && (cate.images.startsWith('http://') || cate.images.startsWith('https://'))}">
                        <img height="60" width="90" src="${cate.images}" class="rounded shadow-sm object-fit-cover" alt="${cate.categoryname}" />
                      </c:when>
                      <c:when test="${not empty cate.images}">
                        <img height="60" width="90" src="<c:url value="/image?fname=${cate.images}" />" class="rounded shadow-sm object-fit-cover" alt="${cate.categoryname}" />
                      </c:when>
                      <c:otherwise>
                        <div class="bg-light rounded text-muted small d-flex align-items-center justify-content-center mx-auto" style="width: 90px; height: 60px;">No image</div>
                      </c:otherwise>
                    </c:choose>
                  </td>
                  <td>
                    <div class="fw-bold text-dark">${cate.categoryname}</div>
                  </td>
                  <td class="text-center">
                    <c:choose>
                      <c:when test="${cate.status == 1}">
                        <span class="badge bg-success-subtle text-success border border-success-subtle px-2 py-1">
                          <i class="bi bi-check-circle me-1"></i>Hoạt động
                        </span>
                      </c:when>
                      <c:otherwise>
                        <span class="badge bg-danger-subtle text-danger border border-danger-subtle px-2 py-1">
                          <i class="bi bi-lock me-1"></i>Khóa
                        </span>
                      </c:otherwise>
                    </c:choose>
                  </td>
                  <td class="text-center">
                    <div class="btn-group btn-group-sm">
                      <a href="<c:url value='/admin/category/edit?id=${cate.categoryId}'/>" class="btn btn-outline-primary" title="Chỉnh sửa">
                        <i class="bi bi-pencil-square me-1"></i>Sửa
                      </a>
                      <a href="<c:url value='/admin/category/delete?id=${cate.categoryId}'/>" class="btn btn-outline-danger" onclick="return confirm('Bạn có chắc chắn muốn xóa danh mục [${cate.categoryname}] không?')" title="Xóa">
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

    <!-- THANH PHÂN TRANG (Yêu cầu 2) -->
    <c:if test="${totalPages > 1}">
      <div class="d-flex flex-wrap justify-content-between align-items-center mt-3 pt-3 border-top">
        <div class="text-muted small mb-2 mb-md-0">
          Trang <strong>${currentPage + 1}</strong> / <strong>${totalPages}</strong> (Hiển thị ${listcate.size()} / ${totalItems} danh mục)
        </div>
        <nav aria-label="Phân trang danh mục">
          <ul class="pagination pagination-sm mb-0">
            <!-- Nút Trước -->
            <li class="page-item ${currentPage <= 0 ? 'disabled' : ''}">
              <a class="page-link" href="<c:url value="/admin/categories?keyword=${keyword}&page=${currentPage - 1}&size=${size}"/>">
                <i class="bi bi-chevron-left"></i> Trước
              </a>
            </li>

            <!-- Các trang số -->
            <c:forEach begin="0" end="${totalPages - 1}" var="p">
              <li class="page-item ${p == currentPage ? 'active' : ''}">
                <a class="page-link" href="<c:url value="/admin/categories?keyword=${keyword}&page=${p}&size=${size}"/>">${p + 1}</a>
              </li>
            </c:forEach>

            <!-- Nút Sau -->
            <li class="page-item ${currentPage >= totalPages - 1 ? 'disabled' : ''}">
              <a class="page-link" href="<c:url value="/admin/categories?keyword=${keyword}&page=${currentPage + 1}&size=${size}"/>">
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
