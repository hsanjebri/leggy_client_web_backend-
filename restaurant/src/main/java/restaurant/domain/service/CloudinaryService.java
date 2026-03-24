package restaurant.domain.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CloudinaryService {

    private final Cloudinary cloudinary;

    public String uploadFile(MultipartFile file) throws IOException {
        Map uploadResult = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.emptyMap());
        return (String) uploadResult.get("secure_url");
    }
    public String uploadFileWithPublicId(MultipartFile file, String publicId) throws IOException {
        // Determine resource type based on file content type
        String resourceType = determineResourceType(file.getContentType());
        
        // Add file extension to publicId if it's a video
        String finalPublicId = publicId;
        if ("video".equals(resourceType)) {
            String extension = getFileExtension(file.getOriginalFilename());
            if (extension != null) {
                finalPublicId = publicId + "." + extension;
            }
        }
        
        Map uploadResult = cloudinary.uploader().upload(
                file.getBytes(),
                ObjectUtils.asMap(
                        "public_id", finalPublicId,
                        "resource_type", resourceType
                )
        );
        return (String) uploadResult.get("secure_url");
    }
    public void deleteFile(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) return;

        try {
            String publicId = extractPublicId(imageUrl);
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        } catch (Exception e) {
            System.err.println("❌ Failed to delete image from Cloudinary: " + e.getMessage());
        }
    }

    public void deleteByPublicIdAuto(String publicId) {
        if (publicId == null || publicId.isBlank()) return;
        try {
            // Try image first
            Map res = cloudinary.uploader().destroy(publicId, ObjectUtils.asMap("resource_type", "image"));
            Object result = res.get("result");
            if (result != null && "not found".equalsIgnoreCase(result.toString())) {
                // Try video
                cloudinary.uploader().destroy(publicId, ObjectUtils.asMap("resource_type", "video"));
            }
        } catch (Exception e) {
            System.err.println("❌ Failed to delete from Cloudinary (auto): " + e.getMessage());
        }
    }

    private String determineResourceType(String contentType) {
        if (contentType == null) return "auto";
        
        if (contentType.startsWith("video/")) {
            return "video";
        } else if (contentType.startsWith("image/")) {
            return "image";
        } else if (contentType.startsWith("audio/")) {
            return "video"; // Cloudinary treats audio as video
        } else {
            return "auto";
        }
    }
    
    private String getFileExtension(String filename) {
        if (filename == null || filename.isEmpty()) return null;
        
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < filename.length() - 1) {
            return filename.substring(lastDotIndex + 1).toLowerCase();
        }
        return null;
    }

    private String extractPublicId(String imageUrl) {
        String[] parts = imageUrl.split("/");
        String fileName = parts[parts.length - 1];
        String publicIdWithExt = parts[parts.length - 2] + "/" + fileName;

        return publicIdWithExt.replaceFirst("\\.[^.]+$", ""); // remove extension
    }
}
