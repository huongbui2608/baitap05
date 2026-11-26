package vn.iotstar.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.entity.Video;
import vn.iotstar.repository.VideoRepository;
import vn.iotstar.service.IVideoService;

import java.util.List;

@Service
@Transactional
public class VideoServiceImpl implements IVideoService {

    @Autowired
    private VideoRepository videoRepo;

    @Override
    public List<Video> findAll() {
        return videoRepo.findAll();
    }

    @Override
    public Page<Video> findAll(Pageable pageable) {
        return videoRepo.findByActive(true, pageable);
    }

    @Override
    public List<Video> findTop10Newest() {
        return videoRepo.findTop10ByActiveOrderByCreatedAtDesc(true);
    }

    @Override
    public Video findById(String id) {
        return videoRepo.findById(id).orElse(null);
    }

    @Override
    public Video save(Video video) {
        return videoRepo.save(video);
    }

    @Override
    public void deleteById(String id) {
        videoRepo.deleteById(id);
    }

    @Override
    public long count() {
        return videoRepo.count();
    }

    @Override
    public void insert(Video video) {
        videoRepo.save(video);
    }

    @Override
    public void update(Video video) {
        videoRepo.save(video);
    }

    @Override
    public void delete(String id) {
        videoRepo.deleteById(id);
    }

    @Override
    public void increaseViews(String videoId) {
        try {
            videoRepo.increaseViews(videoId);
        } catch (Exception e) {
            Video v = findById(videoId);
            if (v != null) {
                v.setViews(v.getViews() + 1);
                videoRepo.save(v);
            }
        }
    }

    @Override
    public Page<Video> findByUserId(int userId, Pageable pageable) {
        return videoRepo.findByUser_Id(userId, pageable);
    }

    @Override
    public long countByUserId(int userId) {
        return videoRepo.countByUser_Id(userId);
    }
}
