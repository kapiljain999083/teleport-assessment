package com.teleport.assessment.service.impl;

import com.teleport.assessment.model.Order;
import com.teleport.assessment.model.Truck;
import com.teleport.assessment.model.response.OptimizationResponse;
import com.teleport.assessment.service.LoadOptimizationStrategy;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class BitmaskOptimizationStrategy implements LoadOptimizationStrategy {

    @Override
    public OptimizationResponse optimize(Truck truck, List<Order> orders) {
        int totalOrders = orders.size();
        long maxPayout = -1;
        int bestMask = 0;
        long totalCombinations = 1L << totalOrders;
        for (int mask = 0; mask < totalCombinations; mask++) {
            long currentWeight = 0;
            long currentVolume = 0;
            long currentPayout = 0;
            boolean isValid = true;

            for (int i = 0; i < totalOrders; i++) {
                if ((mask & (1 << i)) != 0) {
                    Order order = orders.get(i);
                    currentWeight += order.weightLbs();
                    currentVolume += order.volumeCuft();
                    currentPayout += order.payoutCents();

                    // Prune if truck limits exceeded
                    if (currentWeight > truck.maxWeightLbs() || currentVolume > truck.maxVolumeCuft()) {
                        isValid = false;
                        break;
                    }
                }
            }

            if (isValid && currentPayout > maxPayout) {
                maxPayout = currentPayout;
                bestMask = mask;
            }
        }
        return buildResponse(truck, orders, bestMask);
    }

    private OptimizationResponse buildResponse(Truck truck, List<Order> orders, int bestMask) {
        List<String> selectedIds = new ArrayList<>();
        long totalPayout = 0;
        int totalWeight = 0;
        int totalVolume = 0;
        for (int i = 0; i < orders.size(); i++) {
            if ((bestMask & (1 << i)) != 0) {
                Order order = orders.get(i);
                selectedIds.add(order.id());
                totalPayout += order.payoutCents();
                totalWeight += order.weightLbs();
                totalVolume += order.volumeCuft();
            }
        }

        return new OptimizationResponse(
                truck.id(),
                selectedIds,
                totalPayout,
                totalWeight,
                totalVolume,
                calculatePercentage(totalWeight, truck.maxWeightLbs()),
                calculatePercentage(totalVolume, truck.maxVolumeCuft())
        );
    }

    private double calculatePercentage(int used, int max) {
        return Math.round((used / (double) max) * 10000.0) / 100.0;
    }

}