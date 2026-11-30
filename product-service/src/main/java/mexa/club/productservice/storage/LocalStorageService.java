package mexa.club.productservice.storage;

import mexa.club.productservice.config.StorageProperties;
import mexa.club.productservice.image.ImageUploadService;
import mexa.club.productservice.image.ImageVariant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

public class LocalStorageService implements StorageService {

    private static final Logger log = LoggerFactory.getLogger(LocalStorageService.class);

    private final Path root;
    private final String publicUriPrefix;
    private final ImageUploadService imageUploadService;

    public LocalStorageService(StorageProperties properties, ImageUploadService imageUploadService) {
        this.root = Path.of(properties.getRoot()).toAbsolutePath().normalize();
        this.publicUriPrefix = properties.getPublicUriPrefix();
        this.imageUploadService = imageUploadService;
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            log.warn("Could not create storage root: {}", e.getMessage());
        }
    }

    @Override
    public String toPublicUrl(String relativePath) {
        if (relativePath == null) return null;
        return publicUriPrefix + "/" + relativePath;
    }

    @Override
    public String saveBrand(UUID brandId, MultipartFile file) throws IOException {
        Path dir = root.resolve("images").resolve("brands").resolve(String.valueOf(brandId));
        Files.createDirectories(dir);
        String ext = getExtension(file);
        String fileName = UUID.randomUUID() + ext;
        Path target = dir.resolve(fileName);
        file.transferTo(target.toFile());
        return "images/brands/" + brandId + "/" + fileName;
    }

    @Override
    public String saveCategoryImage(UUID categoryId, MultipartFile file) throws IOException {
        Path dir = root.resolve("images").resolve("categories").resolve(String.valueOf(categoryId));
        Files.createDirectories(dir);
        String ext = getExtension(file);
        String fileName = UUID.randomUUID() + ext;
        Path target = dir.resolve(fileName);
        file.transferTo(target.toFile());
        return "images/categories/" + categoryId + "/" + fileName;
    }

    @Override
    public Map<ImageVariant, String> saveWithVariants(UUID productId, MultipartFile file) throws IOException {
        return imageUploadService.uploadWithVariants(productId, file);
    }

    @Override
    public Optional<Resource> loadAsResource(UUID productId, String filename) {
        Path file = root.resolve("images").resolve("products").resolve(String.valueOf(productId)).resolve(filename);
        if (!isSafePath(file)) {
            return Optional.empty();
        }
        if (!Files.exists(file)) {
            return Optional.empty();
        }
        return Optional.of(new FileSystemResource(file.toFile()));
    }

    @Override
    public Optional<Resource> loadBrandAsResource(UUID brandId, String filename) {
        Path file = root.resolve("images").resolve("brands").resolve(String.valueOf(brandId)).resolve(filename);
        if (!isSafePath(file)) {
            return Optional.empty();
        }
        if (!Files.exists(file)) {
            return Optional.empty();
        }
        return Optional.of(new FileSystemResource(file.toFile()));
    }

    @Override
    public Optional<Resource> loadCategoryAsResource(UUID categoryId, String filename) {
        Path file = root.resolve("images").resolve("categories").resolve(String.valueOf(categoryId)).resolve(filename);
        if (!isSafePath(file)) {
            return Optional.empty();
        }
        if (!Files.exists(file)) {
            return Optional.empty();
        }
        return Optional.of(new FileSystemResource(file.toFile()));
    }

    /**
     * Path traversal himoya: fayl yo'li root ichida ekanligini tekshiradi.
     */
    private boolean isSafePath(Path file) {
        Path normalized = file.normalize().toAbsolutePath();
        Path rootNormalized = root.toAbsolutePath().normalize();
        return normalized.startsWith(rootNormalized);
    }

    @Override
    public void deleteRelativePath(String path) throws IOException {
        if (path == null || path.isBlank()) return;
        Path file = root.resolve(path).normalize();
        if (Files.exists(file)) {
            Files.deleteIfExists(file);
            log.debug("Deleted file: {}", path);
        }
    }

    @Override
    public void deleteAllForProduct(UUID productId) throws IOException {
        Path dir = root.resolve("images").resolve("products").resolve(String.valueOf(productId));
        if (!Files.exists(dir)) return;
        try (Stream<Path> paths = Files.walk(dir)) {
            paths.sorted((a, b) -> b.compareTo(a))
                    .forEach(p -> {
                        try {
                            Files.deleteIfExists(p);
                        } catch (IOException e) {
                            log.warn("Could not delete: {}", p, e);
                        }
                    });
        }
        log.info("Deleted all files for product {}", productId);
    }

    private String getExtension(MultipartFile file) {
        String original = file.getOriginalFilename();
        if (original != null && original.contains(".")) {
            return original.substring(original.lastIndexOf('.')).toLowerCase();
        }
        return ".bin";
    }
}
