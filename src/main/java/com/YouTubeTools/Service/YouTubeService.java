package com.YouTubeTools.Service;


import com.YouTubeTools.Model.SearchVideo;
//import jdk.jshell.Snippet;
import com.YouTubeTools.Model.Video;
import com.YouTubeTools.Model.VideoDetails;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriBuilder;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class YouTubeService {
    private final WebClient.Builder webclientBuilder;
    @Value("${youtube.api.key}")
    private String apikey;

    @Value("${youtube.api.base.url}")
    private String baseUrl;

    @Value("${youtube.api.max.related.videos}")
    private int maxRelatedVideos;

    public SearchVideo searchVideos(String videoTitle){
        List<String> videoIds=searchForVideosIds(videoTitle);

        if(videoIds.isEmpty()){
            return SearchVideo.builder()
                    .primaryVideo(null)
                    .relatedVideos(Collections.emptyList())
                    .build();
        }
        String primaryVideId=videoIds.get(0);

        List<String>relatedVideoIds=videoIds.subList(1,Math.min(videoIds.size(), maxRelatedVideos));

        Video primaryVideo=getVideoById(primaryVideId);
        List<Video> relatedVideos=new ArrayList<>();

        for (String id: relatedVideoIds){
            Video video=getVideoById(id);

            if(video!=null){
                relatedVideos.add(video);

            }
        }
        return SearchVideo.builder()
                .primaryVideo(primaryVideo)
                .relatedVideos(relatedVideos)
                .build();

    }
    private List<String> searchForVideosIds(String videoTitle){
        SearchApiResponse response =webclientBuilder.baseUrl(baseUrl).build()
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/search")
                        .queryParam("part","snippet")
                        .queryParam("q", videoTitle)
                        .queryParam("type","video")
                        .queryParam("maxResult",maxRelatedVideos)
                        .queryParam("key", apikey)
                        .build())
                .retrieve()
                .bodyToMono(SearchApiResponse.class)
                .block();
        if(response==null || response.items==null){
            return Collections.emptyList();
        }
        List<String> videosIds=new ArrayList<>();

        for (SearchItem item: response.items){
            videosIds.add(item.id.videoId);
        }
        return videosIds;
    }

    public VideoDetails getVideoDetails (String videoId){
        VideoApiResponse response= webclientBuilder.baseUrl(baseUrl).build()
                .get()
                .uri(UriBuilder uriBuilder -> uriBuilder
                        .path("/Videos")
                        .queryParam("part","snippet")
                        .queryParam("id",videoId)
                        .queryParam("key",apikey)
                        .build())
                .retrieve()
                .bodyToMono(VideoApiResponse.class)
                .block();
        if(response==null || response.items==null){
            return null;
        }
        Snippet snippet=response.items.get(0).snippet;
        String ThumbnailUrl= snippet.thumbnails.getBestThumbnailUrl();
        return Video.builder()
                .id(videoId)
                .description(snippet.description)
                .published(snippet.publishedAt)
                .thumbnailUrl(thumbnailUrl)
                .channelTitle(snippet.channelTitle)
                .title(snippet.title)
                .tags(snippet.tags==null? Collections.emptyList():snippet.tags)
                .build();

    }
    private Video getVideoById(String videoId){
        VideoApiResponse response= webclientBuilder.baseUrl(baseUrl).build()
                .get()
                .uri(UriBuilder uriBuilder -> uriBuilder
                        .path("/Videos")
                        .queryParam("part","snippet")
                        .queryParam("id",videoId)
                        .queryParam("key",apikey)
                        .build())
                .retrieve()
                .bodyToMono(VideoApiResponse.class)
                .block();
        if(response==null || response.items==null){
            return null;
        }
        Snippet snippet=response.items.get(0).snippet;
        return Video.builder()
                .id(videoId)
                .channelTitle(snippet.channelTitle)
                .title(snippet.title)
                .tags(snippet.tags==null? Collections.emptyList():snippet.tags)
                .build();




    }



    }
    @Data
    class SearchApiResponse{
        List<SearchItem> items;
    }
    @Data
    class SearchItem{ //static kar lenge agar koi error aya toh
        Id id;

    }
    @Data
    class Id{  //static kar lenge agar koi error aya toh
        String videoId;
    }
    @Data
    class VideoApiResponse{ //static kar lenge agar koi error aya toh
        List<VideoItem> items;
    }
    @Data
    class VideoItem{ //static kar lenge agar koi error aya toh
        Snippet snippet;
    }
    @Data
    class Snippet{  //static kar lenge agar koi error aya toh
        String title;
        String description;
        String channelTitle;
        String publishedAt;
        List<String> tags;
        Thumbnails thumbnails;
    }
    @Data
    class Thumbnails{ //static kar lenge agar koi error aya toh
        Thumbnails maxres;
        Thumbnails high;
        Thumbnails medium;
        Thumbnails _default;
        private String url;


        String getBestThumbnailUrl(){
            if(maxres!= null) return maxres.url;
            if(high != null) return high.url;
            if (medium != null)   return medium.url;
            return _default != null ? _default.url : "";
        }
    @Data
    static class Thumbnail{
        String url;

    }






}
