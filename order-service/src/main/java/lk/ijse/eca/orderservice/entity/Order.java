package lk.ijse.eca.orderservice.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    private String id;

    @Field("user_id")
    private Long userId;

    @Field("user_email")
    private String userEmail;

    private List<OrderItem> items;

    @Field("total_amount")
    private BigDecimal totalAmount;

    private String status = "PENDING";

    @Field("shipping_address")
    private String shippingAddress;

    private String notes;

    @Field("created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Field("updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItem {
        @Field("product_id")
        private Long productId;

        @Field("product_name")
        private String productName;

        private Integer quantity;

        @Field("unit_price")
        private BigDecimal unitPrice;

        @Field("subtotal")
        private BigDecimal subtotal;
    }
}
