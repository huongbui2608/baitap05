package vn.iotstar.controller.admin;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.iotstar.entity.User;
import vn.iotstar.service.IUserService;
import vn.iotstar.util.CloudinaryUtil;
import vn.iotstar.util.PasswordUtil;

import java.sql.Date;

@Controller
@RequestMapping("/admin")
public class AdminUserController {

    @Autowired
    private IUserService userService;

    // ==================== DANH SÁCH USER (TÌM KIẾM + PHÂN TRANG) ====================
    @GetMapping({"/users", "/user/list"})
    public String listUsers(
            @RequestParam(name = "keyword", required = false, defaultValue = "") String keyword,
            @RequestParam(name = "page", required = false, defaultValue = "0") int page,
            @RequestParam(name = "size", required = false, defaultValue = "5") int size,
            Model model) {

        if (page < 0) page = 0;
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<User> userPage = userService.search(keyword, pageable);

        model.addAttribute("userPage", userPage);
        model.addAttribute("listUsers", userPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", userPage.getTotalPages());
        model.addAttribute("totalItems", userPage.getTotalElements());
        model.addAttribute("keyword", keyword);
        model.addAttribute("size", size);

        return "admin/user-list";
    }

    // ==================== THÊM USER MỚI (VALIDATION) ====================
    @GetMapping("/user/add")
    public String addUserPage(Model model) {
        model.addAttribute("user", new User());
        return "admin/user-add";
    }

    @PostMapping({"/user/save", "/user/insert"})
    public String saveUser(
            @RequestParam("username") String username,
            @RequestParam("fullname") String fullname,
            @RequestParam("email") String email,
            @RequestParam("phone") String phone,
            @RequestParam("password") String password,
            @RequestParam(value = "roleid", required = false, defaultValue = "5") int roleid,
            @RequestParam(value = "active", required = false, defaultValue = "false") boolean active,
            @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile,
            RedirectAttributes ra,
            Model model) {

        // VALIDATION SERVER-SIDE
        if (username == null || username.trim().length() < 3) {
            model.addAttribute("alert", "Tên đăng nhập không được để trống (tối thiểu 3 ký tự)!");
            return "admin/user-add";
        }
        if (userService.checkExistUsername(username.trim())) {
            model.addAttribute("alert", "Tên đăng nhập '" + username + "' đã tồn tại!");
            return "admin/user-add";
        }
        if (email == null || !email.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
            model.addAttribute("alert", "Định dạng email không hợp lệ!");
            return "admin/user-add";
        }
        if (userService.checkExistEmail(email.trim())) {
            model.addAttribute("alert", "Email '" + email + "' đã được sử dụng!");
            return "admin/user-add";
        }
        if (password == null || password.length() < 6) {
            model.addAttribute("alert", "Mật khẩu phải có tối thiểu 6 ký tự!");
            return "admin/user-add";
        }

        User user = new User();
        user.setUserName(username.trim());
        user.setFullName(fullname != null ? fullname.trim() : "");
        user.setEmail(email.trim());
        user.setPhone(phone != null ? phone.trim() : "");
        user.setPassWord(PasswordUtil.hashPassword(password));
        user.setRoleid(roleid);
        user.setActive(active);
        user.setCreatedDate(new Date(System.currentTimeMillis()));

        // Upload avatar Cloudinary nếu có chọn ảnh
        if (avatarFile != null && !avatarFile.isEmpty()) {
            try {
                String uploadedUrl = CloudinaryUtil.uploadImage(avatarFile.getBytes(), avatarFile.getOriginalFilename());
                user.setAvatar(uploadedUrl);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        userService.save(user);
        ra.addFlashAttribute("message", "Thêm người dùng mới thành công!");
        return "redirect:/admin/users";
    }

    // ==================== SỬA THÔNG TIN USER ====================
    @GetMapping({"/user/edit/{id}", "/user/edit"})
    public String editUserPage(
            @PathVariable(value = "id", required = false) Integer pathId,
            @RequestParam(value = "id", required = false) Integer paramId,
            Model model, RedirectAttributes ra) {

        Integer id = pathId != null ? pathId : paramId;
        if (id == null) {
            ra.addFlashAttribute("alert", "Thiếu ID người dùng để chỉnh sửa!");
            return "redirect:/admin/users";
        }

        User user = userService.findById(id);
        if (user == null) {
            ra.addFlashAttribute("alert", "Không tìm thấy người dùng có ID: " + id);
            return "redirect:/admin/users";
        }
        model.addAttribute("user", user);
        return "admin/user-edit";
    }

    @PostMapping({"/user/update", "/user/edit"})
    public String updateUser(
            @RequestParam("id") int id,
            @RequestParam("fullname") String fullname,
            @RequestParam("email") String email,
            @RequestParam("phone") String phone,
            @RequestParam(value = "password", required = false) String newPassword,
            @RequestParam("roleid") int roleid,
            @RequestParam(value = "active", required = false, defaultValue = "false") boolean active,
            @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile,
            RedirectAttributes ra,
            Model model) {

        User user = userService.findById(id);
        if (user == null) {
            ra.addFlashAttribute("alert", "Không tìm thấy người dùng để cập nhật!");
            return "redirect:/admin/users";
        }

        // VALIDATION
        if (fullname == null || fullname.trim().length() < 2) {
            model.addAttribute("alert", "Họ và tên tối thiểu 2 ký tự!");
            model.addAttribute("user", user);
            return "admin/user-edit";
        }

        // Kiểm tra email nếu đổi
        if (!email.trim().equalsIgnoreCase(user.getEmail()) && userService.checkExistEmail(email.trim())) {
            model.addAttribute("alert", "Email '" + email + "' đã được sử dụng bởi tài khoản khác!");
            model.addAttribute("user", user);
            return "admin/user-edit";
        }

        user.setFullName(fullname.trim());
        user.setEmail(email.trim());
        user.setPhone(phone != null ? phone.trim() : "");
        user.setRoleid(roleid);
        user.setActive(active);

        // Đổi mật khẩu nếu người dùng nhập mật khẩu mới
        if (newPassword != null && !newPassword.trim().isEmpty()) {
            if (newPassword.trim().length() < 6) {
                model.addAttribute("alert", "Mật khẩu mới phải có tối thiểu 6 ký tự!");
                model.addAttribute("user", user);
                return "admin/user-edit";
            }
            user.setPassWord(PasswordUtil.hashPassword(newPassword.trim()));
        }

        // Upload avatar Cloudinary nếu có tải ảnh mới
        if (avatarFile != null && !avatarFile.isEmpty()) {
            try {
                String uploadedUrl = CloudinaryUtil.uploadImage(avatarFile.getBytes(), avatarFile.getOriginalFilename());
                user.setAvatar(uploadedUrl);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        userService.save(user);
        ra.addFlashAttribute("message", "Cập nhật thông tin người dùng thành công!");
        return "redirect:/admin/users";
    }

    // ==================== BẬT / TẮT TRẠNG THÁI ACTIVE NHANH ====================
    @GetMapping({"/user/toggle-status/{id}", "/user/toggle-status"})
    public String toggleUserStatus(
            @PathVariable(value = "id", required = false) Integer pathId,
            @RequestParam(value = "id", required = false) Integer paramId,
            RedirectAttributes ra) {

        Integer id = pathId != null ? pathId : paramId;
        if (id != null) {
            User user = userService.findById(id);
            if (user != null) {
                user.setActive(!user.isActive());
                userService.save(user);
                ra.addFlashAttribute("message", "Đã cập nhật trạng thái hoạt động của tài khoản '" + user.getUserName() + "'!");
            }
        }
        return "redirect:/admin/users";
    }

    // ==================== XÓA USER ====================
    @GetMapping({"/user/delete/{id}", "/user/delete"})
    public String deleteUser(
            @PathVariable(value = "id", required = false) Integer pathId,
            @RequestParam(value = "id", required = false) Integer paramId,
            RedirectAttributes ra) {

        Integer id = pathId != null ? pathId : paramId;
        if (id == null) {
            ra.addFlashAttribute("alert", "Thiếu ID người dùng để xóa!");
            return "redirect:/admin/users";
        }

        try {
            userService.deleteById(id);
            ra.addFlashAttribute("message", "Xóa tài khoản người dùng thành công!");
        } catch (Exception e) {
            ra.addFlashAttribute("alert", "Không thể xóa tài khoản này do có ràng buộc dữ liệu!");
        }
        return "redirect:/admin/users";
    }
}
