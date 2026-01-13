package com.teleport.assessment.model.request;

import com.teleport.assessment.model.Order;
import com.teleport.assessment.model.Truck;

import java.util.List;

public record OptimizationRequest(Truck truck, List<Order> orders) {}