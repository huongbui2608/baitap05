<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<div class="container-fluid py-3">
  <div class="card shadow-sm border-0 p-4">
    <div class="d-flex justify-content-between align-items-center mb-3">
      <h3 class="fw-bold text-primary mb-0">
        <i class="bi bi-people-fill me-2"></i>Quản lý Người dùng (User CRUD)
      </h3>
      <a href="<c:url value='/admin/users/add'/>" class="btn btn-primary fw-semibold">
        <i class="bi bi-person-plus-fill me-1"></i>Add user
      </a>
    </div>

    <!-- Hiển thông báo -->
    <c:if test="${message != null}">
      <div class="alert alert-info alert-dismissible fade show" role="alert">
        <i>${message}</i>
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
      </div>
    </c:if>

    <div class="row mb-3 align-items-center">
      <div class="col-md-6">
        <form action="<c:url value='/admin/users/searchpaginated'/>" method="get" class="d-flex gap-2">
          <div class="input-group">
            <input type="text" name="name" id="name" value="${name}" class="form-control" placeholder="Tìm theo username, họ tên, email, SĐT" />
            <button type="submit" class="btn btn-secondary px-3">Search</button>
          </div>
          <c:if test="${not empty name}">
            <a href="<c:url value='/admin/users/searchpaginated'/>" class="btn btn-outline-secondary" title="Reset">
              <i class="bi bi-x-lg"></i>
            </a>
          </c:if>
        </form>
      </div>
      <div class="col-md-6 text-end">
        <form action="<c:url value='/admin/users/searchpaginated'/>" method="get" class="d-inline-flex align-items-center gap-2">
          <input type="hidden" name="name" value="${name}">
          <span class="text-muted small">Page size:</span>
          <select name="size" id="size" class="form-select form-select-sm" style="width: 80px;" onchange="this.form.submit()">
            <option ${userPage.size == 3 ? 'selected':''} value="3">3</option>
            <option ${userPage.size == 5 ? 'selected':''} value="5">5</option>
            <option ${userPage.size == 10 ? 'selected':''} value="10">10</option>
            <option ${userPage.size == 15 ? 'selected':''} value="15">15</option>
            <option ${userPage.size == 20 ? 'selected':''} value="20">20</option>
          </select>
        </form>
      </div>
    </div>

    <c:if test="${!userPage.hasContent()}">
      <div class="text-center py-5 text-muted">
        <i class="bi bi-person-x fs-1 d-block mb-2"></i>
        No User Found
      </div>
    </c:if>

    <c:if test="${userPage.hasContent()}">
      <div class="table-responsive">
        <table class="table table-hover align-middle border">
          <thead class="table-dark">
            <tr>
              <th style="width: 50px;" class="text-center">STT</th>
              <th style="width: 70px;" class="text-center">ID</th>
              <th style="width: 80px;" class="text-center">Avatar</th>
              <th>Username / Họ tên</th>
              <th>Email</th>
              <th>Số điện thoại</th>
              <th style="width: 120px;" class="text-center">Role</th>
              <th style="width: 130px;" class="text-center">Status</th>
              <th style="width: 160px;" class="text-center">Action</th>
            </tr>
          </thead>
          <tbody>
            <c:forEach items="${userPage.content}" var="u" varStatus="STT">
              <tr>
                <td class="text-center text-muted fw-semibold">${(userPage.number * userPage.size) + STT.index + 1}</td>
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
                      <div class="rounded-circle bg-primary-subtle text-primary fw-bold d-flex align-items-center justify-content-center mx-auto" style="width: 45px; height: 45px;">
                        ${u.userName.substring(0, 1).toUpperCase()}
                      </div>
                    </c:otherwise>
                  </c:choose>
                </td>
                <td>
                  <div class="fw-bold">${u.userName}</div>
                  <div class="text-muted small">${not empty u.fullName ? u.fullName : ''}</div>
                </td>
                <td>${u.email}</td>
                <td>${not empty u.phone ? u.phone : '—'}</td>
                <td class="text-center">
                  <c:choose>
                    <c:when test="${u.roleid == 1}"><span class="badge bg-danger">Admin</span></c:when>
                    <c:when test="${u.roleid == 2}"><span class="badge bg-primary">Manager</span></c:when>
                    <c:otherwise><span class="badge bg-secondary">User</span></c:otherwise>
                  </c:choose>
                </td>
                <td class="text-center">
                  <c:choose>
                    <c:when test="${u.active}">
                      <a href="<c:url value="/admin/users/toggle-status/${u.id}"/>" class="badge bg-success text-decoration-none">Hoạt động</a>
                    </c:when>
                    <c:otherwise>
                      <a href="<c:url value="/admin/users/toggle-status/${u.id}"/>" class="badge bg-danger text-decoration-none">Đã khóa</a>
                    </c:otherwise>
                  </c:choose>
                </td>
                <td class="text-center">
                  <div class="btn-group btn-group-sm">
                    <a href="<c:url value='/admin/users/edit/${u.id}'/>" class="btn btn-outline-primary">Sửa</a>
                    <a href="<c:url value='/admin/users/delete/${u.id}'/>" class="btn btn-outline-danger" onclick="return confirm('Bạn có chắc chắn muốn xóa [${u.userName}] không?')">Xóa</a>
                  </div>
                </td>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </div>
    </c:if>

    <c:if test="${userPage.totalPages > 0}">
      <nav aria-label="Page navigation" class="mt-3">
        <ul class="pagination pagination-sm justify-content-center">
          <c:forEach items="${pageNumbers}" var="pageNumber">
            <c:if test="${userPage.totalPages > 1}">
              <li class="${pageNumber == userPage.number + 1 ? 'page-item active' : 'page-item'}">
                <a class="page-link" href="<c:url value='/admin/users/searchpaginated?name=${name}&size=${userPage.size}&page=${pageNumber}'/>">${pageNumber}</a>
              </li>
            </c:if>
          </c:forEach>
        </ul>
      </nav>
    </c:if>

  </div>
</div>
