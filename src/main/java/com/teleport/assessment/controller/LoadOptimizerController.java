package com.teleport.assessment.controller;

import com.teleport.assessment.model.request.OptimizationRequest;
import com.teleport.assessment.model.response.OptimizationResponse;
import com.teleport.assessment.service.impl.LoadOptimizerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/load-optimizer")
public class LoadOptimizerController {

    @Autowired
    private LoadOptimizerService service;

    @PostMapping("/optimize")
    public ResponseEntity<OptimizationResponse> optimize(@RequestBody OptimizationRequest request) {
        if (!CollectionUtils.isEmpty(request.orders()) && request.orders().size() > 24) {
            return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).build();
        }
        return ResponseEntity.ok(service.process(request));
    }
}
