package com.bomt.SortingAlgo.mapper;

import com.bomt.SortingAlgo.dto.ProductDTO;
import com.bomt.SortingAlgo.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    ProductMapper INSTANCE = Mappers.getMapper(ProductMapper.class);


    @Mapping(target = "dateModified", ignore = true)
    @Mapping(target = "dateCreated", ignore = true)
    @Mapping(target = "id", ignore = true)
    Product toEntity(ProductDTO productDTO);

    ProductDTO toDto(Product product);

    @Mapping(target = "id", ignore = true)
    void updateEntityFromDto(ProductDTO productDTO, @MappingTarget Product product);
}
