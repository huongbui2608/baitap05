package vn.iotstar.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.iotstar.entity.User;
import vn.iotstar.service.IUserService;
import vn.iotstar.util.CloudinaryUtil;

@Controller
public class ProfileController {

    @Autowired
    private IUserService userService;

    @GetMapping("/profile")
    public String profilePage(HttpSession session, Model model) {
        User account = (session != null) ? (User) session.getAttribute("account") : null;
        if (account == null) {
            return "redirect:/login";
        }

        User freshUser = userService.findById(account.getId());
        if (freshUser != null) {
            session.setAttribute("account", freshUser);
            model.addAttribute("user", freshUser);
        } else {
            model.addAttribute("user", account);
        }
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(
            @RequestParam(value = "fullname", required = false) String fullname,
            @RequestParam(value = "phone", required = false) String phone,
            @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile,
            HttpSession session,
            Model model) {

        User account = (session != null) ? (User) session.getAttribute("account") : null;
        if (account == null) {
            return "redirect:/login";
        }

        String avatarUrl = account.getAvatar();
        if (avatarFile != null && !avatarFile.isEmpty()) {
            try {
                avatarUrl = CloudinaryUtil.uploadImage(avatarFile.getBytes(), avatarFile.getOriginalFilename());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        boolean updated = userService.updateProfile(account.getId(), fullname, phone, avatarUrl);
        if (updated) {
            User freshUser = userService.findById(account.getId());
            session.setAttribute("account", freshUser);
            model.addAttribute("user", freshUser);
            model.addAttribute("message", "Cập nhật thông tin hồ sơ thành công!");
        } else {
            model.addAttribute("user", account);
            model.addAttribute("alert", "Không thể cập nhật hồ sơ, vui lòng thử lại!");
        }

        return "profile";
    }

    @GetMapping("/profile/verify-email")
    public String verifyEmailPage(HttpSession session) {
        User account = (session != null) ? (User) session.getAttribute("account") : null;
        if (account == null) {
            return "redirect:/login";
        }
        return "verify-email";
    }

    @PostMapping("/profile/verify-email")
    public String doVerifyEmail(
            @RequestParam(value = "otp", required = false) String otp,
            HttpSession session,
            Model model) {

        User account = (session != null) ? (User) session.getAttribute("account") : null;
        if (account == null) {
            return "redirect:/login";
        }

        String sessionOtp = (String) session.getAttribute("pendingEmailOtp");
        String newEmail = (String) session.getAttribute("pendingNewEmail");

        if (otp == null || otp.trim().isEmpty() || sessionOtp == null) {
            model.addAttribute("alert", "Vui lòng nhập mã OTP xác thực!");
            return "verify-email";
        }

        if (otp.trim().equals(sessionOtp)) {
            userService.verifyChangeEmail(account.getId(), newEmail, otp.trim());
            account.setEmail(newEmail);
            session.setAttribute("account", account);
            session.removeAttribute("pendingEmailOtp");
            session.removeAttribute("pendingNewEmail");

            model.addAttribute("message", "Xác thực OTP thành công! Email của bạn đã được cập nhật: " + newEmail);
            model.addAttribute("user", account);
            return "profile";
        } else {
            model.addAttribute("alert", "Mã xác thực OTP không chính xác hoặc đã hết hạn!");
            return "verify-email";
        }
    }
}
