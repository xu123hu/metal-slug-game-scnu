package com.tedu.manager;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.ImageIcon;

/**
 * 动画序列加载器。
 * 支持三种配置格式：
 * 1. 连续编号：prefix,start,end,digit 例如 plays/stand,0,1,1
 * 2. 前缀匹配（自动扫描目录）：prefix 例如 plays/run
 * 3. 方向过滤：prefix,dir=X 例如 plays/attack,dir=1（加载右边图片）
 *
 * 命名规则：最右边一位是方向（0=左，1=右），前面是帧序号
 * 例如：attack001.png → frame=00, dir=1(右)
 */
public class AnimationLoader {

    private static final Map<String, List<ImageIcon>> CACHE = new HashMap<>();
    private static final Map<String, ImageIcon> SINGLE_CACHE = new HashMap<>();
    private static String BASE_DIR = "image";

    /**
     * 设置图片资源的根目录。默认值为 "image"（相对当前工作目录）。
     * 例如：setBaseDir("D:/.../MVC游戏开发框架/image") 或 setBaseDir("MVC游戏开发框架/image")
     */
    public static void setBaseDir(String baseDir) {
        BASE_DIR = baseDir == null ? "image" : baseDir;
        clearCache();
    }

    public static String getBaseDir() {
        return BASE_DIR;
    }

    private static String resolveImagePath(String prefix) {
        return BASE_DIR + "/" + prefix;
    }
    public static List<ImageIcon> loadSequence(String prefix, int start, int end, int digit) {
        String key = prefix + "_" + start + "_" + end + "_" + digit;
        if (CACHE.containsKey(key)) {
            return CACHE.get(key);
        }
        List<ImageIcon> list = new ArrayList<>();
        String fullPrefix = resolveImagePath(prefix);
        for (int i = start; i <= end; i++) {
            String num = String.format("%0" + digit + "d", i);
            String path = fullPrefix + num + ".png";
            ImageIcon icon = loadSingle(path);
            if (icon.getIconWidth() <= 0 || icon.getIconHeight() <= 0) {
                System.err.println("动画帧加载失败或尺寸异常：" + path);
            }
            list.add(icon);
        }
        CACHE.put(key, list);
        return list;
    }

    public static List<ImageIcon> loadSequence(String prefix, int start, int end) {
        return loadSequence(prefix, start, end, 2);
    }

    /**
     * 按前缀自动扫描目录中的图片，按数字感知顺序排序。
     * prefix 示例：plays/run、Enemy/R/enemy_run0
     */
    public static List<ImageIcon> loadSequence(String prefix) {
        String key = "auto:" + prefix;
        if (CACHE.containsKey(key)) {
            return CACHE.get(key);
        }
        List<ImageIcon> list = new ArrayList<>();
        String fullPrefix = resolveImagePath(prefix);
        int lastSlash = fullPrefix.lastIndexOf('/');
        if (lastSlash < 0) {
            System.err.println("动画前缀缺少目录：" + prefix);
            return list;
        }
        String dirPath = fullPrefix.substring(0, lastSlash);
        String filePrefix = fullPrefix.substring(lastSlash + 1);
        File dir = new File(dirPath);
        if (!dir.isDirectory()) {
            System.err.println("动画目录不存在：" + dirPath);
            return list;
        }
        File[] files;
        if (filePrefix.isEmpty()) {
            files = dir.listFiles((d, name) -> {
                String lower = name.toLowerCase();
                return lower.endsWith(".png") || lower.endsWith(".gif");
            });
        } else {
            files = dir.listFiles((d, name) -> {
                String lower = name.toLowerCase();
                return name.startsWith(filePrefix) && (lower.endsWith(".png") || lower.endsWith(".gif"));
            });
        }
        if (files == null || files.length == 0) {
            System.err.println("未找到前缀为 " + filePrefix + " 的动画图片，目录：" + dirPath);
            return list;
        }
        Arrays.sort(files, new NumericFileNameComparator());
        for (File f : files) {
            String path = dirPath + "/" + f.getName();
            ImageIcon icon = loadSingle(path);
            if (icon.getIconWidth() > 0 && icon.getIconHeight() > 0) {
                list.add(icon);
            } else {
                System.err.println("动画帧加载失败：" + path);
            }
        }
        CACHE.put(key, list);
        return list;
    }

    public static ImageIcon loadSingle(String path) {
        if (SINGLE_CACHE.containsKey(path)) {
            return SINGLE_CACHE.get(path);
        }
        ImageIcon icon = new ImageIcon(path);
        SINGLE_CACHE.put(path, icon);
        return icon;
    }

    /**
     * 按方向加载动画序列。
     * 命名规则：文件名最右边一位是方向（0=左，1=右），前面是帧序号。
     * 例如：prefix="plays/attack", direction=1 → 加载 attack001, attack011, attack021, ...
     *
     * @param prefix 路径前缀
     * @param direction 方向：0=左，1=右
     * @return 动画帧列表
     */
    public static List<ImageIcon> loadSequenceByDirection(String prefix, int direction) {
        String key = "dir:" + prefix + ":" + direction;
        if (CACHE.containsKey(key)) {
            return CACHE.get(key);
        }
        List<ImageIcon> list = new ArrayList<>();
        String fullPrefix = resolveImagePath(prefix);
        int lastSlash = fullPrefix.lastIndexOf('/');
        if (lastSlash < 0) {
            System.err.println("动画前缀缺少目录：" + prefix);
            return list;
        }
        String dirPath = fullPrefix.substring(0, lastSlash);
        String filePrefix = fullPrefix.substring(lastSlash + 1);
        File dir = new File(dirPath);
        if (!dir.isDirectory()) {
            System.err.println("动画目录不存在：" + dirPath);
            return list;
        }
        String dirStr = String.valueOf(direction);
        File[] files;
        if (filePrefix.isEmpty()) {
            files = dir.listFiles((d, name) -> {
                String lower = name.toLowerCase();
                return (lower.endsWith(".png") || lower.endsWith(".gif"))
                        && name.length() > 4
                        && name.charAt(name.length() - 4) == dirStr.charAt(0);
            });
        } else {
            files = dir.listFiles((d, name) -> {
                String lower = name.toLowerCase();
                return name.startsWith(filePrefix)
                        && (lower.endsWith(".png") || lower.endsWith(".gif"))
                        && name.length() > 4
                        && name.charAt(name.length() - 4) == dirStr.charAt(0);
            });
        }
        if (files == null || files.length == 0) {
            System.err.println("未找到方向为 " + direction + " 的动画图片，前缀：" + prefix);
            return list;
        }
        Arrays.sort(files, new NumericFileNameComparator());
        for (File f : files) {
            String path = dirPath + "/" + f.getName();
            ImageIcon icon = loadSingle(path);
            if (icon.getIconWidth() > 0 && icon.getIconHeight() > 0) {
                list.add(icon);
            } else {
                System.err.println("动画帧加载失败：" + path);
            }
        }
        CACHE.put(key, list);
        return list;
    }

    public static void clearCache() {
        CACHE.clear();
        SINGLE_CACHE.clear();
    }

    /**
     * 按文件名中的数字分段排序，保证 0,1,2,...,10 而不是 0,1,10,2。
     */
    private static class NumericFileNameComparator implements Comparator<File> {
        @Override
        public int compare(File o1, File o2) {
            return naturalCompare(o1.getName(), o2.getName());
        }

        private int naturalCompare(String a, String b) {
            int i = 0, j = 0;
            while (i < a.length() && j < b.length()) {
                char ca = a.charAt(i);
                char cb = b.charAt(j);
                if (Character.isDigit(ca) && Character.isDigit(cb)) {
                    int na = 0, nb = 0;
                    while (i < a.length() && Character.isDigit(a.charAt(i))) {
                        na = na * 10 + (a.charAt(i) - '0');
                        i++;
                    }
                    while (j < b.length() && Character.isDigit(b.charAt(j))) {
                        nb = nb * 10 + (b.charAt(j) - '0');
                        j++;
                    }
                    if (na != nb) return na - nb;
                } else {
                    if (ca != cb) return ca - cb;
                    i++;
                    j++;
                }
            }
            return a.length() - b.length();
        }
    }
}
