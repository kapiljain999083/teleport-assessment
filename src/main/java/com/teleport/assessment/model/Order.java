package com.teleport.assessment.model;


public record Order(
        String id,
        long payoutCents,
        int weightLbs,
        int volumeCuft,
        String origin,
        String destination,
        String pickupDate,
        String deliveryDate,
        boolean isHazmat
) {}