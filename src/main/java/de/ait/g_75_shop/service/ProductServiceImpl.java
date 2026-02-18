package de.ait.g_75_shop.service;

import de.ait.g_75_shop.domain.Product;
import de.ait.g_75_shop.dto.mapping.ProductMapper;
import de.ait.g_75_shop.dto.product.ProductDto;
import de.ait.g_75_shop.dto.product.ProductSaveDto;
import de.ait.g_75_shop.dto.product.ProductUpdateDto;
import de.ait.g_75_shop.exceptions.types.EntityNotFoundException;
import de.ait.g_75_shop.repository.ProductRepository;
import de.ait.g_75_shop.service.interfaces.ProductService;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

@Service
public class ProductServiceImpl implements ProductService {

    private final Logger logger = LoggerFactory.getLogger(ProductServiceImpl.class);

    private final ProductRepository repository;
    private final ProductMapper mapper;

    public ProductServiceImpl(ProductRepository repository, ProductMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public ProductDto save(ProductSaveDto saveDto) {
        Objects.requireNonNull(saveDto, "ProductSaveDTO can't be null");


        Product entity = mapper.mapDtoToEntity(saveDto);
        entity.setActive(true);
        repository.save(entity);
// Не всегда стоит логировать объект целиком, т.к. он может быть очень большим
        // или этот объект может содержать секреты. Иногда стоит логировать
        //только определеные пераметры объекта либо вообще только один
        // идентификатор.
        logger.info("Product saved to the database: {}", entity);

        return mapper.mapEntityToDto(entity);
    }

    @Override
    public List<ProductDto> getAllActiveProducts() {

        return repository.findAllByActiveTrue()
                .stream()
                .map(mapper::mapEntityToDto)
                .toList();
    }

    @Override
    public Product getActiveEntityById(Long id) {
        Objects.requireNonNull(id, "Product id can't be null");

        return repository.findByIdAndActiveTrue(id)
                .orElseThrow(
                        () -> new EntityNotFoundException(Product.class, id)
                );
    }

    @Override
    public ProductDto getActiveProductById(Long id) {
        Objects.requireNonNull(id, "Product id can't be null");
        Objects.requireNonNull(id, "Product id can't be null");



        return mapper.mapEntityToDto(getActiveEntityById(id));
    }


    @Override
    @Transactional
    public void update(Long id, ProductUpdateDto updateDto) {
        Objects.requireNonNull(id, "Product id cannot be null");
        Objects.requireNonNull(updateDto, "ProductUpdateDto cannot be null");

        repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(Product.class, id))
                .setPrice(updateDto.getNewPrice());

        logger.info("Product id {} updated, new price: {}", id, updateDto.getNewPrice());
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        repository.findByIdAndActiveTrue(id)
                .ifPresent(x -> {
                    x.setActive(false);
                    logger.info("Product id {} marked as inactive: ", id);
                });
    }

    @Override
    @Transactional
    public void restoreById(Long id) {
        repository.findById(id)
                .ifPresent(x -> {
                    x.setActive(true);
                    logger.info("Product id {} marked as active: ", id);
                });
    }

    @Override
    public long getAllActiveProductsCount() {

        return repository.countByActiveTrue();
    }

    @Override
    public BigDecimal getAllActiveProductsTotalCost() {

        return repository.findAllByActiveTrue()
                .stream()
                .map(Product::getPrice)
                .reduce(BigDecimal::add)
                .orElse(BigDecimal.ZERO);
    }

    @Override
    public BigDecimal getAllActiveProductsAveragePrice() {

        long productsCount = getAllActiveProductsCount();

        if (productsCount == 0) {
            return BigDecimal.ZERO;
        }

        return getAllActiveProductsTotalCost().divide(
                BigDecimal.valueOf(productsCount),
                2,
                RoundingMode.HALF_UP

        );
    }
}
