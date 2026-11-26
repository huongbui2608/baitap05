package vn.iotstar.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.iotstar.entity.Video;

import java.util.List;

public interface IVideoService {
    List<Video> findAll();
    Page<Video> findAll(Pageable pageable);
    List<Video> findTop10Newest();
    Video findById(String id);
    Video save(Video video);
    void deleteById(String id);
    long count();

    // Các hàm bổ trợ
    void insert(Video video);
    void update(Video video);
    void delete(String id);
    void increaseViews(String videoId);
    Page<Video> findByUserId(int userId, Pageable pageable);
    long countByUserId(int userId);
}
