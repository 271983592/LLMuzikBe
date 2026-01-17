package com.music.entity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Music {
    private String musicName; // 歌曲名称
    private String downloadUrl; // 下载地址，例如：http://云端IP:8080/download/七里香.mp3
    private String artist;
    private String lyricUrl;
}