package com.tedu.manager;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

/**
 * 简易音效管理器：预加载并播放 WAV 音效。
 */
public class SoundManager {

    private static final Map<String, Clip> clipMap = new HashMap<>();
    private static String baseDir = "music";

    public static void setBaseDir(String dir) {
        baseDir = dir;
    }

    /**
     * 预加载音效文件。
     */
    public static void loadSound(String name, String fileName) {
        try {
            String path = baseDir + "/" + fileName;
            File file = new File(path);
            if (!file.exists()) {
                System.out.println("音效文件不存在：" + path);
                return;
            }
            AudioInputStream ais = AudioSystem.getAudioInputStream(file);
            Clip clip = AudioSystem.getClip();
            clip.open(ais);
            clipMap.put(name, clip);
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("加载音效失败：" + fileName + " - " + e.getMessage());
        }
    }

    /**
     * 播放音效（从头播放）。
     */
    public static void play(String name) {
        Clip clip = clipMap.get(name);
        if (clip != null) {
            clip.setFramePosition(0);
            clip.start();
        }
    }

    /**
     * 循环播放音效。
     */
    public static void loop(String name) {
        Clip clip = clipMap.get(name);
        if (clip != null) {
            clip.setFramePosition(0);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    /**
     * 停止音效。
     */
    public static void stop(String name) {
        Clip clip = clipMap.get(name);
        if (clip != null && clip.isRunning()) {
            clip.stop();
        }
    }

    /**
     * 停止所有音效。
     */
    public static void stopAll() {
        for (Clip clip : clipMap.values()) {
            if (clip.isRunning()) clip.stop();
        }
    }
}
