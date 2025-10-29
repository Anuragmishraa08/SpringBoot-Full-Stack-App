package com.YouTubeTools.Controller;
import com.YouTubeTools.Model.VideoDetails;
import com.YouTubeTools.Service.ThumbnailService;
import com.YouTubeTools.Service.YouTubeService;

import lombok.RequiredArgsConstructor;
import org.springframework.ui.Model;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor


public class YouTubeVideoController {
    private final YouTubeService youTubeService;
    private final ThumbnailService service;

    @GetMapping("/youtube/videos-details")
    public String showVideosForm(){
        return "video-details";
    }
    @PostMapping("/youtube/video-details")
    public String fetchVideosDetails(@RequestParam String videoUrlOrId, Model model){
        String videoId = service.extractVideoId(videoUrlOrId);

        if (videoId==null){
            model.addAttribute("error","Invalid YouTube URL or ID.");
            return "video-details";

        }
        VideoDetails details =youTubeService.getVideosDetails(videoId);
        if(details == null){
            model.addAttribute("error", "video not found.");


        }else {
            model.addAttribute("videoDetails", details);
        }
        model.addAttribute("videoUrlOrId", videoUrlOrId);
        return "video-details";

    }
}
