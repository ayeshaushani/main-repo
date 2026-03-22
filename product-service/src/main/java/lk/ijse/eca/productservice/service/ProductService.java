package lk.ijse.eca.productservice.service;

import lk.ijse.eca.productservice.dto.ProductDTO;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface ProductService {
    ProductDTO.Response createProduct(ProductDTO.Request request);
    ProductDTO.Response createProductWithImage(ProductDTO.Request request, MultipartFile image) throws IOException;
    ProductDTO.Response getProductById(Long id);
    List<ProductDTO.Response> getAllProducts();
    List<ProductDTO.Response> getProductsByCategory(String category);
    List<ProductDTO.Response> searchProducts(String name);
    ProductDTO.Response updateProduct(Long id, ProductDTO.UpdateRequest request);
    void deleteProduct(Long id);
}
