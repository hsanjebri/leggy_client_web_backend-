package restaurant.infrastructure.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import restaurant.application.dto.Story.StoryResponseDTO;
import restaurant.application.mapper.StoryMapper;
import restaurant.domain.model.Restaurant;
import restaurant.domain.model.Story;
import restaurant.domain.repository.RestaurantRepository;
import restaurant.domain.repository.StoryRepository;
import restaurant.domain.service.CloudinaryService;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class StoryReelService {

    private final CloudinaryService cloudinaryService;
    private final StoryRepository storyRepository;
    private final RestaurantRepository restaurantRepository;
    private final StoryMapper storyMapper;

    @Value("${cloudinary.folder-prefix:media}")
    private String baseFolder;

    public Story uploadMedia(String userId, MultipartFile file, String type) throws IOException {
        log.debug("🚀 Starting uploadMedia with userId={}, fileName={}, type={}", userId, file.getOriginalFilename(), type);

        if (!type.equals("stories") && !type.equals("reels")) {
            log.error("❌ Invalid media type: {}", type);
            throw new IllegalArgumentException("Invalid type. Must be 'stories' or 'reels'.");
        }

        String key = (type + "/" + UUID.randomUUID()).replaceAll("[^a-zA-Z0-9/_-]", "");
        String publicId = baseFolder + "/" + key;
        String url = cloudinaryService.uploadFileWithPublicId(file, publicId);
        log.debug("✅ File uploaded to Cloudinary. URL: {}", url);

        // Try to find restaurant by createdby first, then by managerId, then by any restaurant
        Restaurant restaurant = restaurantRepository
                .findAllByCreatedBy(userId)
                .stream()
                .findFirst()
                .orElseGet(() -> {
                    log.warn("⚠️ No restaurant found by createdby for userId={}, trying managerId", userId);
                    return restaurantRepository
                            .findByManagerId(userId)
                            .orElseGet(() -> {
                                log.warn("⚠️ No restaurant found by managerId for userId={}, using first available restaurant", userId);
                                return restaurantRepository.findAll().stream()
                                        .findFirst()
                                        .orElseThrow(() -> {
                                            log.error("❌ No restaurants found in database");
                                            return new RuntimeException("Aucun restaurant trouvé dans la base de données");
                                        });
                            });
                });

        log.debug("🏢 Associated restaurant found: {}", restaurant.getId());

        Story story = Story.builder()
                .id(UUID.randomUUID().toString())
                .userId(userId)
                .restaurantId(restaurant.getId())
                .s3Key(publicId)
                .url(url)
                .uploadedAt(Instant.now())
                .build();

        Story savedStory = storyRepository.save(story);
        log.debug("💾 Story saved in DB: {}", savedStory.getId());

        return savedStory;
    }

    public List<Story> getMediaByUser(String userId, String type) {
        log.debug("🔍 Fetching media for userId={} and type={}", userId, type);
        return storyRepository.findByUserId(userId).stream()
                .filter(story -> story.getS3Key().contains("/" + type + "/"))
                .collect(Collectors.toList());
    }

    public List<Story> getAllMedia(String type) {
        log.debug("📦 Fetching all media of type={}", type);
        return storyRepository.findAll().stream()
                .filter(story -> story.getS3Key().contains("/" + type + "/"))
                .collect(Collectors.toList());
    }

    public boolean deleteMediaById(String mediaId) {
        log.debug("🗑️ Attempting to delete media with ID={}", mediaId);
        Optional<Story> optionalStory = storyRepository.findById(mediaId);
        if (optionalStory.isPresent()) {
            Story story = optionalStory.get();
            log.debug("📄 Media found. S3 Key={}", story.getS3Key());

            cloudinaryService.deleteByPublicIdAuto(story.getS3Key());

            storyRepository.deleteById(story.getId());
            log.info("✅ Deleted media: {}", story.getId());
            return true;
        } else {
            log.warn("⚠️ Media not found: {}", mediaId);
            return false;
        }
    }

    public List<Story> getMediaByRestaurantIds(List<String> restaurantIds, String type) {
        log.debug("🔍 Fetching media for restaurantIds={} and type={}", restaurantIds, type);
        return storyRepository.findByUserIdIn(restaurantIds).stream()
                .filter(story -> story.getS3Key().contains("/" + type + "/"))
                .collect(Collectors.toList());
    }

    public List<Story> getStoriesOfFollowedRestaurants(Set<String> restaurantIds, String type) {
        log.debug("👥 Fetching stories for followed restaurants: {}, type={}", restaurantIds, type);
        return storyRepository.findByUserIdIn(List.copyOf(restaurantIds))
                .stream()
                .filter(story -> story.getS3Key().contains("/" + type + "/"))
                .collect(Collectors.toList());
    }

    public List<StoryResponseDTO> getStoriesByUser(String userId, String type) {
        log.debug("📄 Fetching StoryResponseDTOs for userId={}, type={}", userId, type);
        return storyRepository.findByUserId(userId).stream()
                .filter(story -> story.getS3Key().contains("/" + type + "/"))
                .map(storyMapper::toDTO)
                .collect(Collectors.toList());
    }

    public List<StoryResponseDTO> getAllStories(String type) {
        log.debug("🌍 Fetching all StoryResponseDTOs of type={}", type);
        return storyRepository.findAll().stream()
                .filter(story -> story.getS3Key().contains("/" + type + "/"))
                .map(storyMapper::toDTO)
                .collect(Collectors.toList());
    }



    public List<StoryResponseDTO> getReelsByUser(String userId, String type) {
        log.debug("📄 Fetching StoryResponseDTOs for userId={}, type={}", userId, type);
        return storyRepository.findByUserId(userId).stream()
                .filter(story -> story.getS3Key().contains("/" + type + "/"))
                .map(storyMapper::toDTO)
                .collect(Collectors.toList());
    }

    public List<StoryResponseDTO> getAllReels(String type) {
        log.debug("🌍 Fetching all StoryResponseDTOs of type={}", type);
        return storyRepository.findAll().stream()
                .filter(story -> story.getS3Key().contains("/" + type + "/"))
                .map(storyMapper::toDTO)
                .collect(Collectors.toList());
    }

    public StoryResponseDTO getStoryResponseDTO(Story story) {
        log.debug("📝 Mapping Story to StoryResponseDTO for story ID={}", story.getId());
        return storyMapper.toDTO(story);
    }
}
