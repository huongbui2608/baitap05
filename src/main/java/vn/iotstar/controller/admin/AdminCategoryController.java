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
import vn.iotstar.entity.Category;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.util.Constant;

import java.io.File;
import java.nio.file.Paths;

@Controller
@RequestMapping("/admin")
public class AdminCategoryController {

    @Autowired
    private ICategoryService categoryService;

    // ==================== DANH SÁCH CATEGORY (TÌM KIẾM + PHÂN TRANG) ====================
    @GetMapping({"/categories", "/category/list"})
    public String listCategories(
            @RequestParam(name = "keyword", required = false, defaultValue = "") String keyword,
            @RequestParam(name = "page", required = false, defaultValue = "0") int page,
            @RequestParam(name = "size", required = false, defaultValue = "5") int size,
            Model model) {

        if (page < 0) page = 0;
        Pageable pageable = PageRequest.of(page, size, Sort.by("categoryId").descending());
        Page<Category> categoryPage = categoryService.search(keyword, pageable);

        model.addAttribute("categoryPage", categoryPage);
        model.addAttribute("listcate", categoryPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", categoryPage.getTotalPages());
        model.addAttribute("totalItems", categoryPage.getTotalElements());
        model.addAttribute("keyword", keyword);
        model.addAttribute("size", size);

        return "admin/category-list";
    }

    // ==================== THÊM CATEGORY ====================
    @GetMapping("/category/add")
    public String addCategoryPage(Model model) {
        model.addAttribute("category", new Category());
        return "admin/category-add";
    }

    @PostMapping({"/category/save", "/category/insert"})
    public String saveCategory(
            @RequestParam("categoryname") String categoryname,
            @RequestParam(value = "images", required = false) String imagesUrl,
            @RequestParam(value = "images1", required = false) MultipartFile imageFile,
            @RequestParam(value = "status", required = false, defaultValue = "1") int status,
            RedirectAttributes ra,
            Model model) {

        // VALIDATION SERVER-SIDE
        if (categoryname == null || categoryname.trim().length() < 2) {
            model.addAttribute("alert", "Tên danh mục không được để trống và phải có ít nhất 2 ký tự!");
            model.addAttribute("categoryname", categoryname);
            model.addAttribute("images", imagesUrl);
            model.addAttribute("status", status);
            return "admin/category-add";
        }

        Category category = new Category();
        category.setCategoryname(categoryname.trim());
        category.setStatus(status);

        // Xử lý upload file ảnh (Multipart)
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
                category.setImages("avatar.png");
            }
        } else if (imagesUrl != null && !imagesUrl.trim().isEmpty()) {
            category.setImages(imagesUrl.trim());
        } else {
            category.setImages("avatar.png");
        }

        categoryService.save(category);
        ra.addFlashAttribute("message", "Thêm danh mục mới thành công!");
        return "redirect:/admin/categories";
    }

    // ==================== CHỈNH SỬA CATEGORY ====================
    @GetMapping({"/category/edit/{id}", "/category/edit"})
    public String editCategoryPage(
            @PathVariable(value = "id", required = false) Integer pathId,
            @RequestParam(value = "id", required = false) Integer paramId,
            Model model, RedirectAttributes ra) {

        Integer id = pathId != null ? pathId : paramId;
        if (id == null) {
            ra.addFlashAttribute("alert", "Thiếu ID danh mục để chỉnh sửa!");
            return "redirect:/admin/categories";
        }

        Category category = categoryService.findById(id);
        if (category == null) {
            ra.addFlashAttribute("alert", "Không tìm thấy danh mục có ID: " + id);
            return "redirect:/admin/categories";
        }
        model.addAttribute("cate", category);
        return "admin/category-edit";
    }

    @PostMapping({"/category/update", "/category/edit"})
    public String updateCategory(
            @RequestParam("categoryid") int categoryId,
            @RequestParam("categoryname") String categoryname,
            @RequestParam(value = "images", required = false) String imagesUrl,
            @RequestParam(value = "images1", required = false) MultipartFile imageFile,
            @RequestParam(value = "status", required = false, defaultValue = "1") int status,
            RedirectAttributes ra,
            Model model) {

        Category category = categoryService.findById(categoryId);
        if (category == null) {
            ra.addFlashAttribute("alert", "Không tìm thấy danh mục để cập nhật!");
            return "redirect:/admin/categories";
        }

        // VALIDATION SERVER-SIDE
        if (categoryname == null || categoryname.trim().length() < 2) {
            model.addAttribute("alert", "Tên danh mục không được để trống và phải có ít nhất 2 ký tự!");
            model.addAttribute("cate", category);
            return "admin/category-edit";
        }

        category.setCategoryname(categoryname.trim());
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

        categoryService.save(category);
        ra.addFlashAttribute("message", "Cập nhật danh mục thành công!");
        return "redirect:/admin/categories";
    }

    // ==================== XÓA CATEGORY ====================
    @GetMapping({"/category/delete/{id}", "/category/delete"})
    public String deleteCategory(
            @PathVariable(value = "id", required = false) Integer pathId,
            @RequestParam(value = "id", required = false) Integer paramId,
            RedirectAttributes ra) {

        Integer id = pathId != null ? pathId : paramId;
        if (id == null) {
            ra.addFlashAttribute("alert", "Thiếu ID danh mục để xóa!");
            return "redirect:/admin/categories";
        }

        try {
            categoryService.deleteById(id);
            ra.addFlashAttribute("message", "Xóa danh mục thành công!");
        } catch (Exception e) {
            ra.addFlashAttribute("alert", "Không thể xóa danh mục này do đang có liên kết dữ liệu!");
        }
        return "redirect:/admin/categories";
    }
}
