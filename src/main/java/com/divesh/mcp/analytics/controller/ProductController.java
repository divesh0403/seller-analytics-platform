package com.divesh.mcp.analytics.controller;

import com.divesh.mcp.analytics.dto.ProductDto;
import com.divesh.mcp.analytics.dto.ProductRequest;
import com.divesh.mcp.analytics.entity.Dimensions;
import com.divesh.mcp.analytics.entity.Product;
import com.divesh.mcp.analytics.enums.ProductStatus;
import com.divesh.mcp.analytics.mapper.ProductMapper;
import com.divesh.mcp.analytics.repository.BrandRepository;
import com.divesh.mcp.analytics.repository.CategoryRepository;
import com.divesh.mcp.analytics.repository.SellerRepository;
import com.divesh.mcp.analytics.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/products")
@Tag(name = "Products", description = "Product catalog CRUD, filtering, paging and sorting")
public class ProductController {

    private final ProductService productService;
    private final ProductMapper productMapper;
    private final SellerRepository sellerRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;

    public ProductController(ProductService productService,
                             ProductMapper productMapper,
                             SellerRepository sellerRepository,
                             CategoryRepository categoryRepository,
                             BrandRepository brandRepository) {
        this.productService = productService;
        this.productMapper = productMapper;
        this.sellerRepository = sellerRepository;
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a product by id")
    @Cacheable(cacheNames = "productDetails", key = "#id")
    public ProductDto get(@PathVariable UUID id) {
        return productMapper.toDto(productService.getById(id));
    }

    @GetMapping
    @Operation(summary = "List products with optional filters, paging and sorting")
    public Page<ProductDto> list(@RequestParam(required = false) ProductStatus status,
                                 @RequestParam(required = false) UUID sellerId,
                                 @RequestParam(required = false) UUID categoryId,
                                 @RequestParam(required = false) UUID brandId,
                                 @PageableDefault(size = 20) Pageable pageable) {
        Specification<Product> spec = (root, query, cb) -> cb.conjunction();
        if (status != null) {
            spec = spec.and((r, q, cb) -> cb.equal(r.get("status"), status));
        }
        if (sellerId != null) {
            spec = spec.and((r, q, cb) -> cb.equal(r.get("seller").get("id"), sellerId));
        }
        if (categoryId != null) {
            spec = spec.and((r, q, cb) -> cb.equal(r.get("category").get("id"), categoryId));
        }
        if (brandId != null) {
            spec = spec.and((r, q, cb) -> cb.equal(r.get("brand").get("id"), brandId));
        }
        return productService.search(spec, pageable).map(productMapper::toDto);
    }

    @PostMapping
    @Operation(summary = "Create a product")
    public ResponseEntity<ProductDto> create(@Valid @RequestBody ProductRequest request) {
        Product saved = productService.save(apply(new Product(), request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(productMapper.toDto(saved));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace a product")
    @CachePut(cacheNames = "productDetails", key = "#id")
    public ProductDto update(@PathVariable UUID id, @Valid @RequestBody ProductRequest request) {
        return productMapper.toDto(productService.save(apply(productService.getById(id), request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a product")
    @CacheEvict(cacheNames = "productDetails", key = "#id")
    public void delete(@PathVariable UUID id) {
        productService.deleteById(id);
    }

    private Product apply(Product p, ProductRequest r) {
        p.setName(r.name());
        p.setSku(r.sku());
        p.setUpc(r.upc());
        p.setEan(r.ean());
        p.setDescription(r.description());
        if (r.dimensions() != null) {
            p.setDimensions(new Dimensions(
                    r.dimensions().length(), r.dimensions().width(), r.dimensions().height()));
        }
        p.setWeight(r.weight());
        p.setHsn(r.hsn());
        p.setGst(r.gst());
        p.setMrp(r.mrp());
        p.setSellingPrice(r.sellingPrice());
        p.setStatus(r.status());
        p.setSeller(sellerRepository.getReferenceById(r.sellerId()));
        p.setCategory(categoryRepository.getReferenceById(r.categoryId()));
        p.setSubCategory(r.subCategoryId() != null
                ? categoryRepository.getReferenceById(r.subCategoryId()) : null);
        p.setBrand(brandRepository.getReferenceById(r.brandId()));
        return p;
    }
}
