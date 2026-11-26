package vn.iotstar.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vn.iotstar.entity.User;
import vn.iotstar.service.IUserService;

@Controller
public class AuthController {

    @Autowired
    private IUserService userService;

    // ==================== ĐĂNG NHẬP (Yêu cầu 1) ====================
    @GetMapping("/login")
    public String loginPage(HttpServletRequest req, HttpSession session, Model model) {
        if (session != null && session.getAttribute("account") != null) {
            return "redirect:/waiting";
        }

        // Tự động đăng nhập nếu có Cookie "username"
        Cookie[] cookies = req.getCookies();
        if (cookies != null) {
            for (Cookie c : cookies) {
                if ("username".equals(c.getName())) {
                    User user = userService.findByUserName(c.getValue());
                    if (user != null && user.isActive()) {
                        session.setAttribute("account", user);
                        return "redirect:/waiting";
                    }
                }
            }
        }
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam(value = "username", required = false) String username,
                          @RequestParam(value = "password", required = false) String password,
                          @RequestParam(value = "remember", required = false) String remember,
                          HttpServletResponse resp,
                          HttpSession session,
                          Model model) {
        // VALIDATION SERVER-SIDE
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            model.addAttribute("alert", "Vui lòng nhập đầy đủ Tên đăng nhập và Mật khẩu!");
            model.addAttribute("username", username);
            return "login";
        }

        User user = userService.login(username.trim(), password);
        if (user != null) {
            // Kiểm tra trạng thái kích hoạt tài khoản
            if (!user.isActive()) {
                model.addAttribute("alert", "Tài khoản của bạn chưa được kích hoạt OTP!");
                model.addAttribute("pendingUsername", user.getUserName());
                return "login";
            }

            session.setAttribute("account", user);

            // Ghi nhớ đăng nhập
            if ("on".equals(remember)) {
                Cookie cookie = new Cookie("username", user.getUserName());
                cookie.setMaxAge(30 * 60); // 30 phút
                cookie.setPath("/");
                resp.addCookie(cookie);
            }

            return "redirect:/waiting";
        } else {
            model.addAttribute("alert", "Tên đăng nhập hoặc mật khẩu không chính xác!");
            model.addAttribute("username", username);
            return "login";
        }
    }

    // ==================== ĐIỀU HƯỚNG PHÂN QUYỀN ====================
    @GetMapping("/waiting")
    public String waiting(HttpSession session) {
        User account = (User) session.getAttribute("account");
        if (account == null) {
            return "redirect:/login";
        }
        if (account.getRoleid() == 1) {
            return "redirect:/admin/home";
        } else if (account.getRoleid() == 2) {
            return "redirect:/manager/home";
        }
        return "redirect:/home";
    }

    // ==================== ĐĂNG XUẤT (Yêu cầu 1) ====================
    @GetMapping("/logout")
    public String logout(HttpServletRequest req, HttpServletResponse resp, HttpSession session) {
        if (session != null) {
            session.removeAttribute("account");
            session.invalidate();
        }

        // Xóa cookie nhớ đăng nhập
        Cookie cookie = new Cookie("username", "");
        cookie.setMaxAge(0);
        cookie.setPath("/");
        resp.addCookie(cookie);

        return "redirect:/login";
    }

    // ==================== ĐĂNG KÝ (Yêu cầu 1) ====================
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(@RequestParam("username") String username,
                             @RequestParam("fullname") String fullname,
                             @RequestParam("email") String email,
                             @RequestParam("phone") String phone,
                             @RequestParam("password") String password,
                             @RequestParam("repassword") String repassword,
                             Model model) {
        // VALIDATION SERVER-SIDE
        if (!password.equals(repassword)) {
            model.addAttribute("alert", "Mật khẩu xác nhận không khớp!");
            model.addAttribute("username", username);
            model.addAttribute("fullname", fullname);
            model.addAttribute("email", email);
            model.addAttribute("phone", phone);
            return "register";
        }

        if (userService.checkExistUsername(username.trim())) {
            model.addAttribute("alert", "Tên đăng nhập '" + username + "' đã được sử dụng!");
            model.addAttribute("fullname", fullname);
            model.addAttribute("email", email);
            model.addAttribute("phone", phone);
            return "register";
        }

        if (userService.checkExistEmail(email.trim())) {
            model.addAttribute("alert", "Email '" + email + "' đã được sử dụng!");
            model.addAttribute("username", username);
            model.addAttribute("fullname", fullname);
            model.addAttribute("phone", phone);
            return "register";
        }

        boolean success = userService.register(username.trim(), fullname.trim(), email.trim(), phone.trim(), password);
        if (success) {
            return "redirect:/verify-otp?username=" + username.trim();
        } else {
            model.addAttribute("alert", "Đăng ký thất bại, vui lòng thử lại!");
            return "register";
        }
    }

    // ==================== XÁC THỰC OTP ====================
    @GetMapping("/verify-otp")
    public String verifyOtpPage(@RequestParam(value = "username", required = false) String username,
                                @RequestParam(value = "action", required = false) String action,
                                Model model) {
        if ("resend".equals(action) && username != null) {
            userService.sendForgotPasswordOtp(username);
            model.addAttribute("message", "Đã gửi lại mã OTP mới đến email của bạn!");
        }
        model.addAttribute("username", username);
        return "verify-otp";
    }

    @PostMapping("/verify-otp")
    public String doVerifyOtp(@RequestParam("username") String username,
                              @RequestParam("otp") String otp,
                              Model model) {
        boolean verified = userService.verifyOtp(username.trim(), otp.trim());
        if (verified) {
            model.addAttribute("message", "Kích hoạt tài khoản thành công! Bạn có thể đăng nhập ngay.");
            return "login";
        } else {
            model.addAttribute("alert", "Mã OTP không chính xác hoặc đã hết hạn!");
            model.addAttribute("username", username);
            return "verify-otp";
        }
    }

    // ==================== QUÊN MẬT KHẨU & ĐẶT LẠI MẬT KHẨU ====================
    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String doForgotPassword(@RequestParam("emailOrUsername") String emailOrUsername,
                                   HttpSession session,
                                   Model model) {
        if (emailOrUsername == null || emailOrUsername.trim().length() < 3) {
            model.addAttribute("alert", "Vui lòng nhập Email hoặc Tên đăng nhập (tối thiểu 3 ký tự)!");
            return "forgot-password";
        }

        boolean sent = userService.sendForgotPasswordOtp(emailOrUsername.trim());
        if (sent) {
            session.setAttribute("resetUser", emailOrUsername.trim());
            return "redirect:/reset-password";
        } else {
            model.addAttribute("alert", "Không tìm thấy tài khoản nào khớp với thông tin này!");
            model.addAttribute("emailOrUsername", emailOrUsername);
            return "forgot-password";
        }
    }

    @GetMapping("/reset-password")
    public String resetPasswordPage(HttpSession session, Model model) {
        String resetUser = (String) session.getAttribute("resetUser");
        model.addAttribute("resetUser", resetUser);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String doResetPassword(@RequestParam("emailOrUsername") String emailOrUsername,
                                  @RequestParam("otp") String otp,
                                  @RequestParam("newPassword") String newPassword,
                                  @RequestParam("rePassword") String rePassword,
                                  HttpSession session,
                                  Model model) {
        if (!newPassword.equals(rePassword)) {
            model.addAttribute("alert", "Mật khẩu xác nhận không khớp!");
            model.addAttribute("resetUser", emailOrUsername);
            return "reset-password";
        }

        boolean reset = userService.resetPassword(emailOrUsername.trim(), otp.trim(), newPassword);
        if (reset) {
            session.removeAttribute("resetUser");
            model.addAttribute("message", "Đặt lại mật khẩu thành công! Bạn có thể đăng nhập bằng mật khẩu mới.");
            return "login";
        } else {
            model.addAttribute("alert", "Mã xác thực OTP không chính xác!");
            model.addAttribute("resetUser", emailOrUsername);
            return "reset-password";
        }
    }
}
