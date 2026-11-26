package vn.iotstar.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.iotstar.entity.User;

import java.util.List;

public interface IUserService {
    List<User> findAll();
    Page<User> findAll(Pageable pageable);
    Page<User> search(String keyword, Pageable pageable);
    User findById(int id);
    User findByUserName(String username);
    User findByEmail(String email);
    User save(User user);
    void deleteById(int id);
    long count();

    // Xác thực tài khoản & Phân quyền (Yêu cầu 1)
    User login(String usernameOrEmail, String password);
    boolean register(String username, String fullname, String email, String phone, String password);
    boolean verifyOtp(String usernameOrEmail, String otp);
    boolean sendForgotPasswordOtp(String usernameOrEmail);
    boolean resetPassword(String usernameOrEmail, String otp, String newPassword);

    // Hồ sơ người dùng
    boolean updateProfile(int id, String fullname, String phone, String avatar);
    boolean sendOtpChangeEmail(int id, String newEmail);
    boolean verifyChangeEmail(int id, String newEmail, String otp);

    boolean checkExistUsername(String username);
    boolean checkExistEmail(String email);
    boolean checkExistPhone(String phone);
}
