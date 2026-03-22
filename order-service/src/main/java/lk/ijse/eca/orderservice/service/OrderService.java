package lk.ijse.eca.orderservice.service;

import lk.ijse.eca.orderservice.dto.OrderDTO;

import java.util.List;

public interface OrderService {
    OrderDTO.Response createOrder(OrderDTO.Request request);
    OrderDTO.Response getOrderById(String id);
    List<OrderDTO.Response> getAllOrders();
    List<OrderDTO.Response> getOrdersByUserId(Long userId);
    List<OrderDTO.Response> getOrdersByStatus(String status);
    OrderDTO.Response updateOrderStatus(String id, OrderDTO.StatusUpdateRequest request);
    void deleteOrder(String id);
}
