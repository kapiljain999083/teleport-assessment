package com.teleport.assessment.service.impl;

import com.teleport.assessment.model.Order;
import com.teleport.assessment.model.request.OptimizationRequest;
import com.teleport.assessment.model.response.OptimizationResponse;
import com.teleport.assessment.service.LoadOptimizationStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LoadOptimizerService {

    @Autowired
    private LoadOptimizationStrategy strategy;

    public OptimizationResponse process(OptimizationRequest request) {
        validateRequest(request);
        List<Order> allOrders = request.orders();
        if (CollectionUtils.isEmpty(allOrders)) {
            return emptyResponse(request.truck().id());
        }
        // All orders must be compatible (Same origin -> destination)
        // We group orders by a composite key of Origin + Destination
        Map<String, List<Order>> ordersByLane = allOrders
                .stream()
                .collect(Collectors.groupingBy(o -> o.origin() + "->" + o.destination()));
        // Optimize each lane independently and find the one with the highest payout
        return ordersByLane.values().stream()
                .map(laneOrders -> strategy.optimize(request.truck(), laneOrders))
                .max(Comparator.comparingLong(OptimizationResponse::totalPayoutCents))
                .orElseGet(() -> emptyResponse(request.truck().id()));
    }

    private void validateRequest(OptimizationRequest request) {
        if (request == null || request.truck() == null) {
            throw new IllegalArgumentException("Truck and Request body cannot be null");
        }
        // Safety check for Bitmask complexity (2^22 is the limit for performance)
        if (!CollectionUtils.isEmpty(request.orders()) && request.orders().size() > 22) {
            throw new IllegalArgumentException("High order count detected");
        }
    }

    private OptimizationResponse emptyResponse(String truckId) {
        return new OptimizationResponse(
                truckId,
                Collections.emptyList(),
                0L, 0, 0, 0.0, 0.0
        );
    }
}