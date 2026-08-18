package com.bookstore.dto;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
@Data @Builder @NoArgsConstructor @AllArgsConstructor public class BookDTO {
    private Long id;
    @NotBlank(message = "Title is required") private String title;
    @NotBlank(message = "Author is required") private String author;
    @NotNull(message = "Price is required") @DecimalMin(value = "0.01", message = "Book price must be greater than 0") private BigDecimal price;
    @NotNull(message = "Stock is required") @Min(value = 0, message = "Stock must be greater than or equal to 0") private Integer stock;
    private String imageUrl;
    @NotNull(message = "Category ID is required") private Long categoryId;
    private String categoryName;
}