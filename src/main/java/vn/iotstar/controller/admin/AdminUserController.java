package vn.iotstar.controller.admin;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.iotstar.entity.User;
import vn.iotstar.service.IUserService;
import vn.iotstar.util.CloudinaryUtil;
import vn.iotstar.util.PasswordUtil;

import java.sql.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Controller
@RequestMapping({"/admin/users", "/admin/user"})
public class AdminUserController {

    @Autowired
    private IUserService userService;

    // ==================== TÌM KIẾM VÀ PHÂN TRANG USER ====================
    @RequestMapping({"", "/", "/searchpaginated", "/list"})
    public String search(ModelMap model,
                         @RequestParam(name = "name", required = false) String name,
                         @RequestParam(name = "keyword", required = false) String keyword,
                         @RequestParam("page") Optional<Integer> page,
                         @RequestParam("size") Optional<Integer> size) {

        String kw = StringUtils.hasText(name) ? name.trim() : (StringUtils.hasText(keyword) ? keyword.trim() : "");
        int count = (int) userService.count();
        int currentPage = page.orElse(1);
        int pageSize = size.orElse(5);

        Pageable pageable = PageRequest.of(currentPage - 1, pageSize, Sort.by("id").descending());
        Page<User> resultPage = null;

        if (StringUtils.hasText(kw)) {
            resultPage = userService.search(kw, pageable);
            model.addAttribute("name", kw);
            model.addAttribute("keyword", kw);
        } else {
            resultPage = userService.findAll(pageable);
        }

        int totalPages = resultPage.getTotalPages();
        if (totalPages > 0) {
            int start = Math.max(1, currentPage - 2);
            int end = Math.min(currentPage + 2, totalPages);
            if (totalPages > count) {
                if (end == totalPages) start = end - count;
                else if (start == 1) end = start + count;
            }
            List<Integer> pageNumbers = IntStream.rangeClosed(start, end)
                    .boxed()
                    .collect(Collectors.toList());
            model.addAttribute("pageNumbers", pageNumbers);
        }

        model.addAttribute("userPage", resultPage);
        return "admin/user/list";
    }

    // ==================== THÊM USER MỚI ====================
    @GetMapping({"/add", "/insert"})
    public String addUserPage(Model model) {
        model.addAttribute("user", new User());
        return "admin/user/add";
    }

    @PostMapping({"/save", "/insert"})
    public String saveUser(
            @RequestParam("username") String username,
            @RequestParam("fullname") String fullname,
            @RequestParam("email") String email,
            @RequestParam(value = "phone", required = false, defaultValue = "") String phone,
            @RequestParam("password") String password,
            @RequestParam(value = "roleid", required = false, defaultValue = "5") int roleid,
            @RequestParam(value = "active", required = false, defaultValue = "false") boolean active,
            @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile,
            RedirectAttributes ra,
            Model model) {

        if (username == null || username.trim().length() < 3) {
            model.addAttribute("message", "Tên đăng nhập không được để trống (tối thiểu 3 ký tự)!");
            return "admin/user/add";
        }
        if (userService.checkExistUsername(username.trim())) {
            model.addAttribute("message", "Tên đăng nhập '" + username + "' đã tồn tại!");
            return "admin/user/add";
        }
        if (email == null || !email.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
            model.addAttribute("message", "Định dạng email không hợp lệ!");
            return "admin/user/add";
        }
        if (userService.checkExistEmail(email.trim())) {
            model.addAttribute("message", "Email '" + email + "' đã được sử dụng!");
            return "admin/user/add";
        }
        if (password == null || password.length() < 6) {
            model.addAttribute("message", "Mật khẩu phải có tối thiểu 6 ký tự!");
            return "admin/user/add";
        }

        User user = new User();
        user.setUserName(username.trim());
        user.setFullName(fullname != null ? fullname.trim() : "");
        user.setEmail(email.trim());
        user.setPhone(phone.trim());
        user.setPassWord(PasswordUtil.hashPassword(password));
        user.setRoleid(roleid);
        user.setActive(active);
        user.setCreatedDate(new Date(System.currentTimeMillis()));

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
        return "redirect:/admin/users/searchpaginated";
    }

    // ==================== SỬA USER ====================
    @GetMapping({"/edit/{id}", "/edit"})
    public String editUserPage(
            @PathVariable(value = "id", required = false) Integer pathId,
            @RequestParam(value = "id", required = false) Integer paramId,
            Model model, RedirectAttributes ra) {

        Integer id = pathId != null ? pathId : paramId;
        if (id == null) {
            ra.addFlashAttribute("message", "Thiếu ID người dùng!");
            return "redirect:/admin/users/searchpaginated";
        }

        User user = userService.findById(id);
        if (user == null) {
            ra.addFlashAttribute("message", "Không tìm thấy người dùng có ID: " + id);
            return "redirect:/admin/users/searchpaginated";
        }
        model.addAttribute("user", user);
        return "admin/user/edit";
    }

    @PostMapping({"/update", "/edit"})
    public String updateUser(
            @RequestParam("id") int id,
            @RequestParam("fullname") String fullname,
            @RequestParam("email") String email,
            @RequestParam(value = "phone", required = false, defaultValue = "") String phone,
            @RequestParam(value = "password", required = false) String newPassword,
            @RequestParam("roleid") int roleid,
            @RequestParam(value = "active", required = false, defaultValue = "false") boolean active,
            @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile,
            RedirectAttributes ra,
            Model model) {

        User user = userService.findById(id);
        if (user == null) {
            ra.addFlashAttribute("message", "Không tìm thấy người dùng để cập nhật!");
            return "redirect:/admin/users/searchpaginated";
        }

        if (fullname == null || fullname.trim().length() < 2) {
            model.addAttribute("message", "Họ và tên tối thiểu 2 ký tự!");
            model.addAttribute("user", user);
            return "admin/user/edit";
        }

        if (!email.trim().equalsIgnoreCase(user.getEmail()) && userService.checkExistEmail(email.trim())) {
            model.addAttribute("message", "Email '" + email + "' đã được sử dụng bởi tài khoản khác!");
            model.addAttribute("user", user);
            return "admin/user/edit";
        }

        user.setFullName(fullname.trim());
        user.setEmail(email.trim());
        user.setPhone(phone.trim());
        user.setRoleid(roleid);
        user.setActive(active);

        if (newPassword != null && !newPassword.trim().isEmpty()) {
            if (newPassword.trim().length() < 6) {
                model.addAttribute("message", "Mật khẩu mới phải có tối thiểu 6 ký tự!");
                model.addAttribute("user", user);
                return "admin/user/edit";
            }
            user.setPassWord(PasswordUtil.hashPassword(newPassword.trim()));
        }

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
        return "redirect:/admin/users/searchpaginated";
    }

    // ==================== BẬT / TẮT TRẠNG THÁI ACTIVE ====================
    @GetMapping({"/toggle-status/{id}", "/toggle-status"})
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
        return "redirect:/admin/users/searchpaginated";
    }

    // ==================== XÓA USER ====================
    @GetMapping({"/delete/{id}", "/delete"})
    public String deleteUser(
            @PathVariable(value = "id", required = false) Integer pathId,
            @RequestParam(value = "id", required = false) Integer paramId,
            RedirectAttributes ra) {

        Integer id = pathId != null ? pathId : paramId;
        if (id == null) {
            ra.addFlashAttribute("message", "Thiếu ID người dùng để xóa!");
            return "redirect:/admin/users/searchpaginated";
        }

        try {
            userService.deleteById(id);
            ra.addFlashAttribute("message", "Xóa tài khoản người dùng thành công!");
        } catch (Exception e) {
            ra.addFlashAttribute("message", "Không thể xóa tài khoản này do có ràng buộc dữ liệu!");
        }
        return "redirect:/admin/users/searchpaginated";
    }
}
