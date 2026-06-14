package com.karrecy.common.core.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 轮播图管理（支持文件持久化，避免重启丢失）
 */
@Slf4j
@Service
public class CarouselImageService {

    @Value("${fuu.carousel.data-path:./data/carousel-images.json}")
    private String dataPath;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // 存放轮播图 Base64 字符串
    private final List<String> carouselImages = new CopyOnWriteArrayList<>();

    // 预置默认轮播图（使用公网可访问的 URL）
    private static final List<String> DEFAULT_CAROUSEL_IMAGES = java.util.Arrays.asList(
        "https://images.unsplash.com/photo-1556742049-0cfed4f6a45d?w=750&h=300&fit=crop",
        "https://images.unsplash.com/photo-1526304640581-d334cdbbf45e?w=750&h=300&fit=crop",
        "https://images.unsplash.com/photo-1517245386807-bb43f82c33c4?w=750&h=300&fit=crop"
    );

    @PostConstruct
    public void init() {
        loadFromFile();
    }

    /**
     * 从文件加载轮播图数据
     */
    private void loadFromFile() {
        try {
            Path path = Paths.get(dataPath);
            File file = path.toFile();
            if (!file.exists()) {
                // 目录不存在则创建
                File parentDir = file.getParentFile();
                if (parentDir != null && !parentDir.exists()) {
                    parentDir.mkdirs();
                }
                // 文件不存在时，预置默认轮播图
                log.info("轮播图数据文件不存在，预置默认轮播图");
                carouselImages.clear();
                carouselImages.addAll(DEFAULT_CAROUSEL_IMAGES);
                saveToFile();
                return;
            }
            String content = new String(Files.readAllBytes(path));
            if (content.trim().isEmpty()) {
                // 文件为空时，预置默认轮播图
                carouselImages.clear();
                carouselImages.addAll(DEFAULT_CAROUSEL_IMAGES);
                saveToFile();
                return;
            }
            List<String> loaded = objectMapper.readValue(content, new TypeReference<List<String>>() {});
            carouselImages.clear();
            carouselImages.addAll(loaded);
            log.info("成功从文件加载 {} 张轮播图", carouselImages.size());
        } catch (IOException e) {
            log.error("加载轮播图数据文件失败：{}", dataPath, e);
        }
    }

    /**
     * 保存轮播图数据到文件
     */
    private void saveToFile() {
        try {
            Path path = Paths.get(dataPath);
            File parentDir = path.getParent().toFile();
            if (!parentDir.exists()) {
                parentDir.mkdirs();
            }
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(path.toFile(), new ArrayList<>(carouselImages));
            log.debug("轮播图数据已持久化到文件：{}", dataPath);
        } catch (IOException e) {
            log.error("保存轮播图数据文件失败：{}", dataPath, e);
        }
    }

    /**
     * 添加一张新的轮播图图片（不限制 base64 字符串长度）
     * @param base64Content 不带 data URL 前缀的 Base64 编码字符串
     */
    public void addCarouselImage(String base64Content) {
        String image = "data:image/jpeg;base64," + base64Content;
        carouselImages.add(image);
        saveToFile();
    }

    /**
     * 删除指定索引处的轮播图图片
     * @param index 要删除的图片索引（从 0 开始）
     * @throws IllegalArgumentException 如果索引不合法
     */
    public void deleteCarouselImage(int index) {
        if (index < 0 || index >= carouselImages.size()) {
            throw new IllegalArgumentException("图片索引不合法");
        }
        carouselImages.remove(index);
        saveToFile();
    }

    /**
     * 修改指定索引处的轮播图图片
     * @param index 要修改的图片索引，从0开始
     * @param base64Content 不带 data URL 前缀的 Base64 编码字符串（例如 "xxxx"）
     */
    public void updateCarouselImage(int index, String base64Content) {
        if (index < 0 || index >= carouselImages.size()) {
            throw new IllegalArgumentException("图片索引不合法");
        }
        String newImage = "data:image/jpeg;base64," + base64Content;
        carouselImages.set(index, newImage);
        saveToFile();
    }

    public List<String> getCarouselImages() {
        return new ArrayList<>(carouselImages);
    }
}
