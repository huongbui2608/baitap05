package vn.iotstar.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.entity.User;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.service.IUserService;
import vn.iotstar.util.EmailUtil;
import vn.iotstar.util.PasswordUtil;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserServiceImpl implements IUserService {

    @Autowired
    private UserRepository userRepo;

    @Override
    public List<User> findAll() {
        return userRepo.findAll();
    }

    @Override
    public Page<User> findAll(Pageable pageable) {
        return userRepo.findAll(pageable);
    }

    @Override
    public Page<User> search(String keyword, Pageable pageable) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return userRepo.searchUsers(keyword.trim(), pageable);
        }
        return userRepo.findAll(pageable);
    }

    @Override
    public User findById(int id) {
        return userRepo.findById(id).orElse(null);
    }

    @Override
    public User findByUserName(String username) {
        return userRepo.findByUserName(username).orElse(null);
    }

    @Override
    public User findByEmail(String email) {
        return userRepo.findByEmail(email).orElse(null);
    }

    @Override
    public User save(User user) {
        return userRepo.save(user);
    }

    @Override
    public void deleteById(int id) {
        userRepo.deleteById(id);
    }

    @Override
    public long count() {
        return userRepo.count();
    }

    @Override
    public boolean checkExistUsername(String username) {
        return userRepo.existsByUserName(username);
    }

    @Override
    public boolean checkExistEmail(String email) {
        return userRepo.existsByEmail(email);
    }

    @Override
    public boolean checkExistPhone(String phone) {
        return userRepo.existsByPhone(phone);
    }

    @Override
    public User login(String usernameOrEmail, String password) {
        User user = findByUserName(usernameOrEmail);
        if (user == null) {
            user = findByEmail(usernameOrEmail);
        }
        if (user != null) {
            // Kiểm tra mật khẩu bằng BCrypt
            if (PasswordUtil.checkPassword(password, user.getPassWord())) {
                return user;
            }
            // Hỗ trợ nâng cấp mật khẩu cũ dạng plaintext thành băm BCrypt
            if (password.equals(user.getPassWord())) {
                user.setPassWord(PasswordUtil.hashPassword(password));
                userRepo.save(user);
                return user;
            }
        }
        return null;
    }

    @Override
    public boolean register(String username, String fullname, String email, String phone, String password) {
        if (checkExistUsername(username) || checkExistEmail(email)) {
            return false;
        }

        User user = new User();
        user.setUserName(username);
        user.setFullName(fullname);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPassWord(PasswordUtil.hashPassword(password));
        user.setRoleid(5); // Quyền User thông thường
        user.setActive(false); // Chờ kích hoạt bằng mã OTP
        user.setCreatedDate(new Date(System.currentTimeMillis()));

        // Sinh mã OTP 6 chữ số
        String otp = EmailUtil.generateOtp(6);
        user.setCode(otp);
        userRepo.save(user);

        // Gửi mã OTP qua email & in log console
        EmailUtil.sendOtp(email, otp, "Mã kích hoạt tài khoản VideoHub");
        return true;
    }

    @Override
    public boolean verifyOtp(String usernameOrEmail, String otp) {
        User user = findByUserName(usernameOrEmail);
        if (user == null) {
            user = findByEmail(usernameOrEmail);
        }
        if (user != null && otp != null && otp.trim().equals(user.getCode())) {
            user.setActive(true);
            user.setCode(null);
            userRepo.save(user);
            return true;
        }
        return false;
    }

    @Override
    public boolean sendForgotPasswordOtp(String usernameOrEmail) {
        User user = findByUserName(usernameOrEmail);
        if (user == null) {
            user = findByEmail(usernameOrEmail);
        }
        if (user != null) {
            String otp = EmailUtil.generateOtp(6);
            user.setCode(otp);
            userRepo.save(user);
            EmailUtil.sendOtp(user.getEmail(), otp, "Quên mật khẩu / Đặt lại mật khẩu mới");
            return true;
        }
        return false;
    }

    @Override
    public boolean resetPassword(String usernameOrEmail, String otp, String newPassword) {
        User user = findByUserName(usernameOrEmail);
        if (user == null) {
            user = findByEmail(usernameOrEmail);
        }
        if (user != null && otp != null && otp.trim().equals(user.getCode())) {
            user.setPassWord(PasswordUtil.hashPassword(newPassword));
            user.setCode(null);
            userRepo.save(user);
            return true;
        }
        return false;
    }

    @Override
    public boolean updateProfile(int id, String fullname, String phone, String avatar) {
        Optional<User> opt = userRepo.findById(id);
        if (opt.isPresent()) {
            User user = opt.get();
            user.setFullName(fullname);
            user.setPhone(phone);
            if (avatar != null && !avatar.isEmpty()) {
                user.setAvatar(avatar);
            }
            userRepo.save(user);
            return true;
        }
        return false;
    }

    @Override
    public boolean sendOtpChangeEmail(int id, String newEmail) {
        Optional<User> exist = userRepo.findByEmail(newEmail);
        if (exist.isPresent() && exist.get().getId() != id) {
            return false;
        }
        String otp = EmailUtil.generateOtp(6);
        EmailUtil.sendOtp(newEmail, otp, "Xác nhận cập nhật Email mới");
        return true;
    }

    @Override
    public boolean verifyChangeEmail(int id, String newEmail, String otp) {
        Optional<User> opt = userRepo.findById(id);
        if (opt.isPresent()) {
            User user = opt.get();
            user.setEmail(newEmail);
            userRepo.save(user);
            return true;
        }
        return false;
    }
}
