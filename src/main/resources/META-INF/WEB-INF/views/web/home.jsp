<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Trang chủ - VideoHub</title>
</head>
<body>
<div class="container py-4">
  <div class="p-5 mb-4 bg-primary text-white rounded-3 shadow-sm">
    <div class="container-fluid py-3">
      <h1 class="display-5 fw-bold">Chào mừng đến với VideoHub</h1>
      <p class="col-md-8 fs-5">Nền tảng chia sẻ và xem video trực tuyến xây dựng trên Spring Boot 3 & Spring Data JPA.</p>
      <a href="<c:url value="/video"/>" class="btn btn-light btn-lg px-4 fw-semibold text-primary">Khám phá Video</a>
    </div>
  </div>

  <div class="mb-4">
    <h3 class="fw-bold text-dark border-bottom pb-2">
      <i class="bi bi-fire text-danger me-2"></i>Top 10 Video Mới Nhất
    </h3>
  </div>

  <div class="row row-cols-1 row-cols-md-2 row-cols-lg-3 g-4">
    <c:forEach items="${top10Videos}" var="video">
      <div class="col">
        <div class="card h-100 shadow-sm border-0 rounded-3 overflow-hidden">
          <c:choose>
            <c:when test="${not empty video.poster && (video.poster.startsWith('http://') || video.poster.startsWith('https://'))}">
              <img src="${video.poster}" class="card-img-top object-fit-cover" style="height: 190px;" alt="${video.title}">
            </c:when>
            <c:when test="${not empty video.poster}">
              <img src="<c:url value="/image?fname=${video.poster}" />" class="card-img-top object-fit-cover" style="height: 190px;" alt="${video.title}">
            </c:when>
            <c:otherwise>
              <div class="bg-secondary text-white d-flex align-items-center justify-content-center" style="height: 190px;">
                <i class="bi bi-play-circle fs-1"></i>
              </div>
            </c:otherwise>
          </c:choose>
          <div class="card-body">
            <h5 class="card-title fw-bold text-truncate" title="${video.title}">${video.title}</h5>
            <p class="card-text text-muted small text-truncate">${video.description}</p>
            <div class="d-flex justify-content-between align-items-center mt-3">
              <span class="badge bg-light text-dark border"><i class="bi bi-eye me-1"></i>${video.views} lượt xem</span>
              <a href="<c:url value="/video/detail?id=${video.videoId}"/>" class="btn btn-outline-primary btn-sm">Xem ngay</a>
            </div>
          </div>
        </div>
      </div>
    </c:forEach>
  </div>
</div>
</body>
</html>
