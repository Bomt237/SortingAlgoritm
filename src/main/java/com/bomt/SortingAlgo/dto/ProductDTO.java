package com.bomt.SortingAlgo.dto;

import com.bomt.SortingAlgo.enums.Category;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ProductDTO {

    private Long id;

    private String name;

    private String description;

    private BigDecimal price;

    private Integer quantity;

    private Category category;

    private String dateCreated;

}
