package vn.iotstar.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.iotstar.entity.Category;

import java.util.List;

public interface ICategoryService {
    List<Category> findAll();
    Page<Category> findAll(Pageable pageable);

    // Phương thức theo đúng mẫu giảng viên
    Page<Category> findByNameContaining(String keyword, Pageable page);

    Page<Category> search(String keyword, Pageable pageable);
    Category findById(int id);
    Category save(Category category);
    void deleteById(int id);
    long count();
}
