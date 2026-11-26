package vn.iotstar.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vn.iotstar.entity.User;
import vn.iotstar.entity.Video;
import vn.iotstar.service.IVideoService;

import java.util.List;

@Controller
public class VideoPlayerController {

    @Autowired
    private IVideoService videoService;

    @GetMapping("/video/detail")
    public String videoDetail(@RequestParam(value = "id", required = false) String videoId, Model model) {
        if (videoId == null || videoId.trim().isEmpty()) {
            return "redirect:/video";
        }

        // Tăng lượt view cho video
        videoService.increaseViews(videoId.trim());

        Video video = videoService.findById(videoId.trim());
        if (video == null) {
            return "redirect:/video";
        }

        List<Video> relatedVideos = videoService.findTop10Newest();
        model.addAttribute("video", video);
        model.addAttribute("relatedVideos", relatedVideos);
        return "video-detail";
    }

    @GetMapping("/video")
    public String listVideos(
            @RequestParam(value = "page", required = false, defaultValue = "1") int page,
            HttpSession session,
            Model model) {

        int pageSize = 6;
        if (page < 1) page = 1;
        int pageIndex = page - 1;

        Pageable pageable = PageRequest.of(pageIndex, pageSize, Sort.by("createdAt").descending());
        User currentUser = (session != null) ? (User) session.getAttribute("account") : null;

        Page<Video> videoPage;
        if (currentUser != null) {
            videoPage = videoService.findByUserId(currentUser.getId(), pageable);
            model.addAttribute("isUserVideos", true);
            model.addAttribute("currentUser", currentUser);
        } else {
            videoPage = videoService.findAll(pageable);
            model.addAttribute("isUserVideos", false);
        }

        model.addAttribute("videoList", videoPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", Math.max(1, videoPage.getTotalPages()));
        model.addAttribute("totalVideos", videoPage.getTotalElements());

        return "video-list";
    }
}
