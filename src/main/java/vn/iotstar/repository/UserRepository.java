package vn.iotstar.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.iotstar.entity.User;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByUserName(String userName);

    Optional<User> findByEmail(String email);

    boolean existsByUserName(String userName);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    // Tìm kiếm đa năng (theo Tên đăng nhập, Họ tên, Email, SĐT) có phân trang (Yêu cầu 2)
    @Query("SELECT u FROM User u WHERE " +
           "LOWER(u.userName) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(u.fullName) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "u.phone LIKE CONCAT('%', :kw, '%')")
    Page<User> searchUsers(@Param("kw") String keyword, Pageable pageable);
}
