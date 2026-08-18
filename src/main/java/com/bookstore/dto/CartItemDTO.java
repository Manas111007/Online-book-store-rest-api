package com.bookstore.dto;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
@Data @Builder @NoArgsConstructor @AllArgsConstructor public class CartItemDTO {
    private Long id;
    @NotNull(message = "Book ID is required") private Long bookId;
    private String bookTitle;
    private String author;
    private BigDecimal price;
    @NotNull(message = "Quantity is required") @Min(value = 1, message = "Quantity in cart must be at least 1") private Integer quantity;
    private BigDecimal subTotal;
}