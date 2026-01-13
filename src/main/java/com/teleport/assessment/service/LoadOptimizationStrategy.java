package com.teleport.assessment.service;

import com.teleport.assessment.model.Order;
import com.teleport.assessment.model.Truck;
import com.teleport.assessment.model.response.OptimizationResponse;

import java.util.List;

public interface LoadOptimizationStrategy {
    OptimizationResponse optimize(Truck truck, List<Order> orders);
}
