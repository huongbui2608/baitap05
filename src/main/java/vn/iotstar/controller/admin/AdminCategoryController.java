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
import vn.iotstar.entity.Category;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.util.Constant;

import java.io.File;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Controller
@RequestMapping({"/admin/categories", "/admin/category"})
public class AdminCategoryController {

    @Autowired
    private ICategoryService categoryServive;

    // ==================== TÌM KIẾM VÀ PHÂN TRANG THEO ĐÚNG MẪU GIẢNG VIÊN ====================
    @RequestMapping({"", "/", "/searchpaginated", "/list"})
    public String search(ModelMap model,
                         @RequestParam(name = "name", required = false) String name,
                         @RequestParam("page") Optional<Integer> page,
                         @RequestParam("size") Optional<Integer> size) {

        int count = (int) categoryServive.count();
        int currentPage = page.orElse(1);
        int pageSize = size.orElse(3);

        Pageable pageable = PageRequest.of(currentPage - 1, pageSize, Sort.by("categoryname"));
        Page<Category> resultPage = null;

        if (StringUtils.hasText(name)) {
            resultPage = categoryServive.findByNameContaining(name.trim(), pageable);
            model.addAttribute("name", name.trim());
        } else {
            resultPage = categoryServive.findAll(pageable);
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

        model.addAttribute("categoryPage", resultPage);
        return "admin/category/list";
    }

    // ==================== THÊM CATEGORY ====================
    @GetMapping({"/add", "/insert"})
    public String addCategoryPage(Model model) {
        model.addAttribute("category", new Category());
        return "admin/category/add";
    }

    @PostMapping({"/save", "/insert"})
    public String saveCategory(
            @RequestParam("name") Optional<String> nameOpt,
            @RequestParam(value = "categoryname", required = false) String categoryname,
            @RequestParam(value = "images", required = false) String imagesUrl,
            @RequestParam(value = "images1", required = false) MultipartFile imageFile,
            @RequestParam(value = "status", required = false, defaultValue = "1") int status,
            RedirectAttributes ra,
            Model model) {

        String name = nameOpt.orElse(categoryname);

        // VALIDATION
        if (name == null || name.trim().length() < 2) {
            model.addAttribute("message", "Tên danh mục không được để trống và phải có ít nhất 2 ký tự!");
            model.addAttribute("category", new Category(0, name, imagesUrl, status));
            return "admin/category/add";
        }

        Category category = new Category();
        category.setCategoryname(name.trim());
        category.setStatus(status);

        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                String uploadPath = Constant.DIR;
                File uploadDir = new File(uploadPath);
                if (!uploadDir.exists()) uploadDir.mkdirs();

                String filename = Paths.get(imageFile.getOriginalFilename()).getFileName().toString();
                String ext = filename.contains(".") ? filename.substring(filename.lastIndexOf(".")) : ".jpg";
                String savedName = "cate_" + System.currentTimeMillis() + ext;
                imageFile.transferTo(new File(uploadDir, savedName));
                category.setImages(savedName);
            } catch (Exception e) {
                category.setImages("avatar.png");
            }
        } else if (imagesUrl != null && !imagesUrl.trim().isEmpty()) {
            category.setImages(imagesUrl.trim());
        } else {
            category.setImages("avatar.png");
        }

        categoryServive.save(category);
        ra.addFlashAttribute("message", "Thêm danh mục mới thành công!");
        return "redirect:/admin/categories/searchpaginated";
    }

    // ==================== CHỈNH SỬA CATEGORY ====================
    @GetMapping({"/edit/{id}", "/edit"})
    public String editCategoryPage(
            @PathVariable(value = "id", required = false) Integer pathId,
            @RequestParam(value = "id", required = false) Integer paramId,
            Model model, RedirectAttributes ra) {

        Integer id = pathId != null ? pathId : paramId;
        if (id == null) {
            ra.addFlashAttribute("message", "Thiếu ID danh mục để chỉnh sửa!");
            return "redirect:/admin/categories/searchpaginated";
        }

        Category category = categoryServive.findById(id);
        if (category == null) {
            ra.addFlashAttribute("message", "Không tìm thấy danh mục có ID: " + id);
            return "redirect:/admin/categories/searchpaginated";
        }
        model.addAttribute("cate", category);
        model.addAttribute("category", category);
        return "admin/category/edit";
    }

    @PostMapping({"/update", "/edit"})
    public String updateCategory(
            @RequestParam("id") Optional<Integer> idOpt,
            @RequestParam(value = "categoryid", required = false) Integer categoryid,
            @RequestParam("name") Optional<String> nameOpt,
            @RequestParam(value = "categoryname", required = false) String categoryname,
            @RequestParam(value = "images", required = false) String imagesUrl,
            @RequestParam(value = "images1", required = false) MultipartFile imageFile,
            @RequestParam(value = "status", required = false, defaultValue = "1") int status,
            RedirectAttributes ra,
            Model model) {

        int id = idOpt.orElse(categoryid != null ? categoryid : 0);
        String name = nameOpt.orElse(categoryname);

        Category category = categoryServive.findById(id);
        if (category == null) {
            ra.addFlashAttribute("message", "Không tìm thấy danh mục để cập nhật!");
            return "redirect:/admin/categories/searchpaginated";
        }

        if (name == null || name.trim().length() < 2) {
            model.addAttribute("message", "Tên danh mục không được để trống và phải có ít nhất 2 ký tự!");
            model.addAttribute("cate", category);
            model.addAttribute("category", category);
            return "admin/category/edit";
        }

        category.setCategoryname(name.trim());
        category.setStatus(status);

        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                String uploadPath = Constant.DIR;
                File uploadDir = new File(uploadPath);
                if (!uploadDir.exists()) uploadDir.mkdirs();

                String filename = Paths.get(imageFile.getOriginalFilename()).getFileName().toString();
                String ext = filename.contains(".") ? filename.substring(filename.lastIndexOf(".")) : ".jpg";
                String savedName = "cate_" + System.currentTimeMillis() + ext;
                imageFile.transferTo(new File(uploadDir, savedName));
                category.setImages(savedName);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (imagesUrl != null && !imagesUrl.trim().isEmpty()) {
            category.setImages(imagesUrl.trim());
        }

        categoryServive.save(category);
        ra.addFlashAttribute("message", "Cập nhật danh mục thành công!");
        return "redirect:/admin/categories/searchpaginated";
    }

    // ==================== XÓA CATEGORY ====================
    @GetMapping({"/delete/{id}", "/delete"})
    public String deleteCategory(
            @PathVariable(value = "id", required = false) Integer pathId,
            @RequestParam(value = "id", required = false) Integer paramId,
            RedirectAttributes ra) {

        Integer id = pathId != null ? pathId : paramId;
        if (id == null) {
            ra.addFlashAttribute("message", "Thiếu ID danh mục để xóa!");
            return "redirect:/admin/categories/searchpaginated";
        }

        try {
            categoryServive.deleteById(id);
            ra.addFlashAttribute("message", "Xóa danh mục thành công!");
        } catch (Exception e) {
            ra.addFlashAttribute("message", "Không thể xóa danh mục này do đang có liên kết dữ liệu!");
        }
        return "redirect:/admin/categories/searchpaginated";
    }
}
