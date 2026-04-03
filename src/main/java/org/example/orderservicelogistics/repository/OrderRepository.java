package org.example.orderservicelogistics.repository;

import lombok.NonNull;
import org.example.orderservicelogistics.model.Order;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;

public interface OrderRepository extends MongoRepository<Order, String> {

    @Query(value = "{'orderState' : 'DRAFT'}", sort = "{'assignedAt' : 1}")
    List<Order> findDraftOrders();
}
