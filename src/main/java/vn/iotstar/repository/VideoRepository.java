package vn.iotstar.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.iotstar.entity.Video;

import java.util.List;

@Repository
public interface VideoRepository extends JpaRepository<Video, String> {

    // Lấy top 10 video mới nhất cho trang chủ
    List<Video> findTop10ByActiveOrderByCreatedAtDesc(boolean active);

    // Phân trang danh sách video
    Page<Video> findByActive(boolean active, Pageable pageable);

    // Phân trang video theo danh mục
    Page<Video> findByActiveAndCategory_CategoryId(boolean active, int categoryId, Pageable pageable);

    // Phân trang video theo User đăng tải
    Page<Video> findByUser_Id(int userId, Pageable pageable);

    // Đếm số video của 1 User
    long countByUser_Id(int userId);

    // Tăng lượt view
    @Modifying
    @Query("UPDATE Video v SET v.views = v.views + 1 WHERE v.videoId = :id")
    void increaseViews(@Param("id") String id);
}
