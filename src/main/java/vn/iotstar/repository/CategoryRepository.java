package vn.iotstar.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.iotstar.entity.Category;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Integer> {
    
    // Tìm kiếm theo tên có phân trang (Yêu cầu 2)
    Page<Category> findByCategorynameContaining(String categoryname, Pageable pageable);

    List<Category> findByStatus(int status);
}
