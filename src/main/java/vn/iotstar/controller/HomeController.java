package vn.iotstar.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import vn.iotstar.entity.Video;
import vn.iotstar.service.IVideoService;

import java.util.List;

@Controller
public class HomeController {

    @Autowired
    private IVideoService videoService;

    @GetMapping({"", "/", "/home"})
    public String home(Model model) {
        List<Video> top10Videos = videoService.findTop10Newest();
        model.addAttribute("top10Videos", top10Videos);
        return "web/home";
    }
}
