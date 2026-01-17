package com.music.controller;

import com.music.entity.Music;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api")
public class MusicController {

    @Value("${music.file.path}")
    private String musicFilePath;

    @Value("${music.server.base-url}")
    private String serverBaseUrl;

    @GetMapping("/musicList")
    public ResponseEntity<List<Music>> getMusicList() {
        File root = new File(musicFilePath);
        List<Music> list = new ArrayList<>();

        if (root.exists() && root.isDirectory()) {
            File[] children = root.listFiles();
            if (children != null) {
                for (File child : children) {
                    // 根目录下的 mp3，沿用原来的逻辑
                    if (child.isFile() && child.getName().endsWith(".mp3")) {
                        Music m = new Music();
                        m.setMusicName(child.getName());
                        m.setDownloadUrl(serverBaseUrl + "/api/download/" + child.getName());
                        m.setArtist("");   // mp3 其他信息留空
                        m.setLyricUrl("");
                        list.add(m);
                    }
                    // 子目录下的 flac + desc.txt
                    if (child.isDirectory()) {
                        File[] flacs = child.listFiles((dir, name) -> name.endsWith(".flac"));
                        if (flacs != null) {
                            // desc.txt 的网络地址
                            String descUrl = serverBaseUrl + "/api/download/" + child.getName() + "/desc.txt";
                            for (File flac : flacs) {
                                Music m = new Music();
                                m.setMusicName(flac.getName());
                                m.setDownloadUrl(serverBaseUrl + "/api/download/" + child.getName() + "/" + flac.getName());
                                m.setArtist("未知艺术家");
                                m.setLyricUrl(descUrl);
                                list.add(m);
                            }
                        }
                    }
                }
            }
        }
        return ResponseEntity.ok(list);
    }

    // 支持子目录的下载
    @GetMapping("/download/**")
    public ResponseEntity<Resource> downloadMusic(HttpServletRequest request) throws UnsupportedEncodingException {
        // 去掉前缀，拿到实际的相对路径
        String uri = request.getRequestURI();
        String prefix = request.getContextPath() + "/api/download/";
        String rawPath = uri.substring(prefix.length());
        // 解码成中文路径
        String filePath = URLDecoder.decode(rawPath, StandardCharsets.UTF_8.name());
        File file = new File(musicFilePath, filePath);
        if (!file.exists() || !file.isFile()) {
            return ResponseEntity.notFound().build();
        }
        Resource resource = new FileSystemResource(file);
        String fileName = file.getName();
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition","attachment; filename*=UTF-8''"+ URLEncoder.encode(fileName,"UTF-8"));
        return ResponseEntity.ok().headers(headers).body(resource);
    }
}
