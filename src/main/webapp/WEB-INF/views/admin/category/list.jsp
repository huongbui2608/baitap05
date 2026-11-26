<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<div class="container-fluid py-3">
  <div class="card shadow-sm border-0 p-4">
    <div class="d-flex justify-content-between align-items-center mb-3">
      <h3 class="fw-bold text-primary mb-0">
        <i class="bi bi-folder2-open me-2"></i>Quản lý Danh mục (Category CRUD)
      </h3>
      <a href="<c:url value='/admin/categories/add'/>" class="btn btn-primary fw-semibold">
        <i class="bi bi-plus-circle me-1"></i>Add category
      </a>
    </div>

    <!-- Hiển thông báo -->
    <c:if test="${message != null}">
      <div class="alert alert-info alert-dismissible fade show" role="alert">
        <i>${message}</i>
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
      </div>
    </c:if>
    <!-- Hết thông báo -->

    <div class="row mb-3 align-items-center">
      <div class="col-md-6">
        <form action="<c:url value='/admin/categories/searchpaginated'/>" method="get" class="d-flex gap-2">
          <div class="input-group">
            <input type="text" name="name" id="name" value="${name}" class="form-control" placeholder="Nhập từ khóa để tìm" />
            <button type="submit" class="btn btn-secondary px-3">Search</button>
          </div>
          <c:if test="${not empty name}">
            <a href="<c:url value='/admin/categories/searchpaginated'/>" class="btn btn-outline-secondary" title="Reset">
              <i class="bi bi-x-lg"></i>
            </a>
          </c:if>
        </form>
      </div>
      <div class="col-md-6 text-end">
        <form action="<c:url value='/admin/categories/searchpaginated'/>" method="get" class="d-inline-flex align-items-center gap-2">
          <input type="hidden" name="name" value="${name}">
          <span class="text-muted small">Page size:</span>
          <select name="size" id="size" class="form-select form-select-sm" style="width: 80px;" onchange="this.form.submit()">
            <option ${categoryPage.size == 3 ? 'selected':''} value="3">3</option>
            <option ${categoryPage.size == 5 ? 'selected':''} value="5">5</option>
            <option ${categoryPage.size == 10 ? 'selected':''} value="10">10</option>
            <option ${categoryPage.size == 15 ? 'selected':''} value="15">15</option>
            <option ${categoryPage.size == 20 ? 'selected':''} value="20">20</option>
          </select>
        </form>
      </div>
    </div>

    <c:if test="${!categoryPage.hasContent()}">
      <div class="text-center py-5 text-muted">
        <i class="bi bi-inbox fs-1 d-block mb-2"></i>
        No Category
      </div>
    </c:if>

    <c:if test="${categoryPage.hasContent()}">
      <div class="table-responsive">
        <table class="table table-hover align-middle border">
          <thead class="table-dark">
            <tr>
              <th style="width: 60px;" class="text-center">STT</th>
              <th style="width: 140px;" class="text-center">Images</th>
              <th>Category name</th>
              <th style="width: 130px;" class="text-center">Status</th>
              <th style="width: 160px;" class="text-center">Action</th>
            </tr>
          </thead>
          <tbody>
            <c:forEach items="${categoryPage.content}" var="cate" varStatus="STT">
              <tr>
                <td class="text-center text-muted fw-semibold">${(categoryPage.number * categoryPage.size) + STT.index + 1}</td>
                <td class="text-center">
                  <c:choose>
                    <c:when test="${not empty cate.images && (cate.images.startsWith('http://') || cate.images.startsWith('https://'))}">
                      <img height="60" width="90" src="${cate.images}" class="rounded shadow-sm object-fit-cover" alt="${cate.name}" />
                    </c:when>
                    <c:when test="${not empty cate.images}">
                      <img height="60" width="90" src="<c:url value="/image?fname=${cate.images}" />" class="rounded shadow-sm object-fit-cover" alt="${cate.name}" />
                    </c:when>
                    <c:otherwise>
                      <span class="text-muted small">${cate.images}</span>
                    </c:otherwise>
                  </c:choose>
                </td>
                <td><strong>${cate.name}</strong></td>
                <td class="text-center">
                  <c:choose>
                    <c:when test="${cate.status == 1}">
                      <span class="badge bg-success-subtle text-success border border-success-subtle px-2 py-1">Hoạt động</span>
                    </c:when>
                    <c:otherwise>
                      <span class="badge bg-danger-subtle text-danger border border-danger-subtle px-2 py-1">Khóa</span>
                    </c:otherwise>
                  </c:choose>
                </td>
                <td class="text-center">
                  <div class="btn-group btn-group-sm">
                    <a href="<c:url value='/admin/categories/edit/${cate.id}'/>" class="btn btn-outline-primary">Sửa</a>
                    <a href="<c:url value='/admin/categories/delete/${cate.id}'/>" class="btn btn-outline-danger" onclick="return confirm('Bạn có chắc chắn muốn xóa [${cate.name}] không?')">Xóa</a>
                  </div>
                </td>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </div>
    </c:if>

    <c:if test="${categoryPage.totalPages > 0}">
      <nav aria-label="Page navigation" class="mt-3">
        <ul class="pagination pagination-sm justify-content-center">
          <c:forEach items="${pageNumbers}" var="pageNumber">
            <c:if test="${categoryPage.totalPages > 1}">
              <li class="${pageNumber == categoryPage.number + 1 ? 'page-item active' : 'page-item'}">
                <a class="page-link" href="<c:url value='/admin/categories/searchpaginated?name=${name}&size=${categoryPage.size}&page=${pageNumber}'/>">${pageNumber}</a>
              </li>
            </c:if>
          </c:forEach>
        </ul>
      </nav>
    </c:if>

  </div>
</div>
