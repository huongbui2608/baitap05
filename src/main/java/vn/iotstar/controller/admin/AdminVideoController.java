package vn.iotstar.controller.admin;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.User;
import vn.iotstar.entity.Video;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IVideoService;
import vn.iotstar.util.CloudinaryUtil;
import vn.iotstar.util.Constant;

import java.io.File;
import java.nio.file.Paths;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminVideoController {

    @Autowired
    private IVideoService videoService;

    @Autowired
    private ICategoryService categoryService;

    @GetMapping("/videos")
    public String listVideos(Model model) {
        List<Video> list = videoService.findAll();
        model.addAttribute("videoList", list);
        return "admin/video-list";
    }

    @GetMapping("/video/add")
    public String addVideoPage(Model model) {
        List<Category> categories = categoryService.findAll();
        model.addAttribute("categories", categories);
        return "admin/video-add";
    }

    @PostMapping({"/video/save", "/video/insert"})
    public String saveVideo(
            @RequestParam("videoId") String videoId,
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "videoUrl", required = false) String videoUrl,
            @RequestParam(value = "posterUrl", required = false) String posterUrl,
            @RequestParam(value = "categoryId", required = false) Integer categoryId,
            @RequestParam(value = "active", required = false, defaultValue = "false") boolean active,
            @RequestParam(value = "posterFile", required = false) MultipartFile posterFile,
            @RequestParam(value = "videoFile", required = false) MultipartFile videoFile,
            HttpSession session,
            RedirectAttributes ra,
            Model model) {

        if (videoId == null || videoId.trim().isEmpty()) {
            videoId = "v_" + System.currentTimeMillis();
        } else {
            videoId = videoId.trim();
            if (videoService.findById(videoId) != null) {
                model.addAttribute("alert", "Mã Video '" + videoId + "' đã tồn tại!");
                model.addAttribute("categories", categoryService.findAll());
                return "admin/video-add";
            }
        }

        if (title == null || title.trim().isEmpty()) {
            model.addAttribute("alert", "Tiêu đề video không được để trống!");
            model.addAttribute("categories", categoryService.findAll());
            return "admin/video-add";
        }

        Video video = new Video();
        video.setVideoId(videoId);
        video.setTitle(title.trim());
        video.setDescription(description != null ? description.trim() : "");
        video.setActive(active);
        video.setCreatedAt(new Date());

        if (categoryId != null) {
            Category category = categoryService.findById(categoryId);
            video.setCategory(category);
        }

        User currentUser = (session != null) ? (User) session.getAttribute("account") : null;
        if (currentUser != null) {
            video.setUser(currentUser);
        }

        // Xử lý Poster: Ưu tiên file upload -> Cloudinary / Local
        if (posterFile != null && !posterFile.isEmpty()) {
            try {
                String uploadedUrl = CloudinaryUtil.uploadImage(posterFile.getBytes(), posterFile.getOriginalFilename());
                video.setPoster(uploadedUrl);
            } catch (Exception e) {
                try {
                    String uploadPath = Constant.DIR;
                    File uploadDir = new File(uploadPath);
                    if (!uploadDir.exists()) uploadDir.mkdirs();
                    String fname = "poster_" + System.currentTimeMillis() + "_" + Paths.get(posterFile.getOriginalFilename()).getFileName().toString();
                    posterFile.transferTo(new File(uploadDir, fname));
                    video.setPoster(fname);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        } else if (posterUrl != null && !posterUrl.trim().isEmpty()) {
            video.setPoster(posterUrl.trim());
        }

        // Xử lý Video file / url
        if (videoFile != null && !videoFile.isEmpty()) {
            try {
                String uploadPath = Constant.DIR;
                File uploadDir = new File(uploadPath);
                if (!uploadDir.exists()) uploadDir.mkdirs();
                String fname = "vid_" + System.currentTimeMillis() + "_" + Paths.get(videoFile.getOriginalFilename()).getFileName().toString();
                videoFile.transferTo(new File(uploadDir, fname));
                video.setVideoUrl(fname);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (videoUrl != null && !videoUrl.trim().isEmpty()) {
            video.setVideoUrl(videoUrl.trim());
        }

        videoService.save(video);
        ra.addFlashAttribute("message", "Thêm video mới thành công!");
        return "redirect:/admin/videos";
    }

    @GetMapping({"/video/edit/{id}", "/video/edit"})
    public String editVideoPage(
            @PathVariable(value = "id", required = false) String pathId,
            @RequestParam(value = "id", required = false) String paramId,
            Model model, RedirectAttributes ra) {

        String id = pathId != null ? pathId : paramId;
        if (id == null) {
            ra.addFlashAttribute("alert", "Thiếu ID video!");
            return "redirect:/admin/videos";
        }

        Video video = videoService.findById(id);
        if (video == null) {
            ra.addFlashAttribute("alert", "Không tìm thấy video có ID: " + id);
            return "redirect:/admin/videos";
        }

        List<Category> categories = categoryService.findAll();
        model.addAttribute("video", video);
        model.addAttribute("categories", categories);
        return "admin/video-edit";
    }

    @PostMapping({"/video/update", "/video/edit"})
    public String updateVideo(
            @RequestParam("videoId") String videoId,
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "videoUrl", required = false) String videoUrl,
            @RequestParam(value = "posterUrl", required = false) String posterUrl,
            @RequestParam(value = "categoryId", required = false) Integer categoryId,
            @RequestParam(value = "active", required = false, defaultValue = "false") boolean active,
            @RequestParam(value = "posterFile", required = false) MultipartFile posterFile,
            @RequestParam(value = "videoFile", required = false) MultipartFile videoFile,
            RedirectAttributes ra,
            Model model) {

        Video video = videoService.findById(videoId);
        if (video == null) {
            ra.addFlashAttribute("alert", "Không tìm thấy video để cập nhật!");
            return "redirect:/admin/videos";
        }

        if (title == null || title.trim().isEmpty()) {
            model.addAttribute("alert", "Tiêu đề video không được để trống!");
            model.addAttribute("video", video);
            model.addAttribute("categories", categoryService.findAll());
            return "admin/video-edit";
        }

        video.setTitle(title.trim());
        video.setDescription(description != null ? description.trim() : "");
        video.setActive(active);

        if (categoryId != null) {
            Category category = categoryService.findById(categoryId);
            video.setCategory(category);
        }

        // Upload poster nếu có
        if (posterFile != null && !posterFile.isEmpty()) {
            try {
                String uploadedUrl = CloudinaryUtil.uploadImage(posterFile.getBytes(), posterFile.getOriginalFilename());
                video.setPoster(uploadedUrl);
            } catch (Exception e) {
                try {
                    String uploadPath = Constant.DIR;
                    File uploadDir = new File(uploadPath);
                    if (!uploadDir.exists()) uploadDir.mkdirs();
                    String fname = "poster_" + System.currentTimeMillis() + "_" + Paths.get(posterFile.getOriginalFilename()).getFileName().toString();
                    posterFile.transferTo(new File(uploadDir, fname));
                    video.setPoster(fname);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        } else if (posterUrl != null && !posterUrl.trim().isEmpty()) {
            video.setPoster(posterUrl.trim());
        }

        // Upload video nếu có
        if (videoFile != null && !videoFile.isEmpty()) {
            try {
                String uploadPath = Constant.DIR;
                File uploadDir = new File(uploadPath);
                if (!uploadDir.exists()) uploadDir.mkdirs();
                String fname = "vid_" + System.currentTimeMillis() + "_" + Paths.get(videoFile.getOriginalFilename()).getFileName().toString();
                videoFile.transferTo(new File(uploadDir, fname));
                video.setVideoUrl(fname);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (videoUrl != null && !videoUrl.trim().isEmpty()) {
            video.setVideoUrl(videoUrl.trim());
        }

        videoService.save(video);
        ra.addFlashAttribute("message", "Cập nhật video thành công!");
        return "redirect:/admin/videos";
    }

    @GetMapping({"/video/delete/{id}", "/video/delete"})
    public String deleteVideo(
            @PathVariable(value = "id", required = false) String pathId,
            @RequestParam(value = "id", required = false) String paramId,
            RedirectAttributes ra) {

        String id = pathId != null ? pathId : paramId;
        if (id == null) {
            ra.addFlashAttribute("alert", "Thiếu ID video để xóa!");
            return "redirect:/admin/videos";
        }

        try {
            videoService.deleteById(id);
            ra.addFlashAttribute("message", "Xóa video thành công!");
        } catch (Exception e) {
            ra.addFlashAttribute("alert", "Không thể xóa video!");
        }
        return "redirect:/admin/videos";
    }
}
