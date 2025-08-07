package bd.edu.seu.digitalhubpro.user.controller;

import bd.edu.seu.digitalhubpro.authentication.model.Member;
import bd.edu.seu.digitalhubpro.authentication.service.MemberService;
import bd.edu.seu.digitalhubpro.user.model.Video;
import bd.edu.seu.digitalhubpro.user.service.VideoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Controller
public class ShortsVideosController {
    private final VideoService videoService;
    private final MemberService memberService;

    public ShortsVideosController(VideoService videoService, MemberService memberService) {
        this.videoService = videoService;
        this.memberService = memberService;
    }

    @GetMapping({"/shorts/{id}"})
    public String showSpecificShortsVideo(@PathVariable("id") String id, @RequestParam String searchQuery, Model model) {
        Optional<Video> videoOptional = this.videoService.getVideoById(id);
        if (videoOptional.isPresent()) {
            Video videoItem = (Video)videoOptional.get();
            if (videoItem.getDurationSeconds() != null) {
                if (videoItem.getDurationSeconds() <= 200L) {
                    this.videoService.incrementViewCount(id);
                    model.addAttribute("videoItem", videoItem);
                } else {
                    model.addAttribute("videoItem", (Object)null);
                }
            } else {
                model.addAttribute("videoItem", (Object)null);
            }

            Member loggedInUser = this.memberService.getLoggedInUser();
            model.addAttribute("loggedInUser", loggedInUser);
            model.addAttribute("searchQuery", searchQuery);
        } else {
            model.addAttribute("videoItem", (Object)null);
        }

        return "user/shortsVideos";
    }

    @GetMapping({"/shorts"})
    public String showShortsFeed(Model model, @RequestParam(value = "query",required = false) String searchQuery) {
        List<Video> allShorts = this.videoService.getShortsVideos(200L);
        if (!allShorts.isEmpty()) {
            int randomIndex = ThreadLocalRandom.current().nextInt(0, allShorts.size());
            Video randomShort = (Video)allShorts.get(randomIndex);
            this.videoService.incrementViewCount(randomShort.getId());
            model.addAttribute("videoItem", randomShort);
        } else {
            model.addAttribute("videoItem", (Object)null);
        }

        Member loggedInUser = this.memberService.getLoggedInUser();
        model.addAttribute("loggedInUser", loggedInUser);
        model.addAttribute("searchQuery", searchQuery);
        return "user/shortsVideos";
    }
}
