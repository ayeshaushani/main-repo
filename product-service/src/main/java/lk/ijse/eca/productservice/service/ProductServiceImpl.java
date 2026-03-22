package lk.ijse.eca.productservice.service;

import lk.ijse.eca.productservice.dto.ProductDTO;
import lk.ijse.eca.productservice.entity.Product;
import lk.ijse.eca.productservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final StorageService storageService;
    private final ModelMapper modelMapper;

    @Override
    public ProductDTO.Response createProduct(ProductDTO.Request request) {
        Product product = modelMapper.map(request, Product.class);
        if (product.getStockQuantity() == null) product.setStockQuantity(0);
        return toResponse(productRepository.save(product));
    }

    @Override
    public ProductDTO.Response createProductWithImage(ProductDTO.Request request, MultipartFile image) throws IOException {
        Product product = modelMapper.map(request, Product.class);
        if (product.getStockQuantity() == null) product.setStockQuantity(0);

        if (image != null && !image.isEmpty()) {
            String imageUrl = storageService.uploadFile(image);
            product.setImageUrl(imageUrl);
            product.setImageFilename(image.getOriginalFilename());
            log.info("Product image uploaded: {}", imageUrl);
        }

        return toResponse(productRepository.save(product));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDTO.Response getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        return toResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO.Response> getAllProducts() {
        return productRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO.Response> getProductsByCategory(String category) {
        return productRepository.findByCategory(category).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO.Response> searchProducts(String name) {
        return productRepository.findByNameContainingIgnoreCase(name).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ProductDTO.Response updateProduct(Long id, ProductDTO.UpdateRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        if (request.getName() != null) product.setName(request.getName());
        if (request.getDescription() != null) product.setDescription(request.getDescription());
        if (request.getPrice() != null) product.setPrice(request.getPrice());
        if (request.getStockQuantity() != null) product.setStockQuantity(request.getStockQuantity());
        if (request.getCategory() != null) product.setCategory(request.getCategory());
        return toResponse(productRepository.save(product));
    }

    @Override
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        if (product.getImageFilename() != null) {
            storageService.deleteFile(product.getImageFilename());
        }
        productRepository.deleteById(id);
    }

    private ProductDTO.Response toResponse(Product product) {
        ProductDTO.Response response = modelMapper.map(product, ProductDTO.Response.class);
        response.setStatus(product.getStatus().name());
        return response;
    }
}
