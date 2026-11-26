package vn.iotstar.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.iotstar.entity.Category;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Integer> {

    // Phân trang và tìm kiếm theo đúng mẫu giảng viên
    @Query("SELECT c FROM Category c WHERE c.categoryname LIKE %:keyword%")
    Page<Category> findByNameContaining(@Param("keyword") String keyword, Pageable page);

    // Tìm kiếm theo tên category
    Page<Category> findByCategorynameContaining(String categoryname, Pageable pageable);

    List<Category> findByCategorynameContaining(String categoryname);
}
