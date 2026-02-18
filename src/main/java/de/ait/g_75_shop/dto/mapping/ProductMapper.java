package de.ait.g_75_shop.dto.mapping;

import de.ait.g_75_shop.domain.Product;
import de.ait.g_75_shop.dto.product.ProductDto;
import de.ait.g_75_shop.dto.product.ProductSaveDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    ProductDto mapEntityToDto(Product entity);
    Product mapDtoToEntity(ProductSaveDto dto);


}
