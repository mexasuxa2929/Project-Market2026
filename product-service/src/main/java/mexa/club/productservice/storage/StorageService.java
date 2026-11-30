package mexa.club.productservice.storage;

import mexa.club.productservice.image.ImageVariant;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface StorageService {

    String toPublicUrl(String relativePath);

    String saveBrand(UUID brandId, MultipartFile file) throws IOException;

    String saveCategoryImage(UUID categoryId, MultipartFile file) throws IOException;

    Map<ImageVariant, String> saveWithVariants(UUID productId, MultipartFile file) throws IOException;

    Optional<Resource> loadAsResource(UUID productId, String filename);

    Optional<Resource> loadBrandAsResource(UUID brandId, String filename);

    Optional<Resource> loadCategoryAsResource(UUID categoryId, String filename);

    void deleteRelativePath(String path) throws IOException;

    void deleteAllForProduct(UUID productId) throws IOException;
}
