package com.coder_prathamesh.razorpay_payment_integration.controller;

import com.coder_prathamesh.razorpay_payment_integration.entities.StudentOrder;
import com.coder_prathamesh.razorpay_payment_integration.service.StudentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.beans.factory.annotation.Value;

import java.util.Map;

@Slf4j
@Controller
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @Value("${razorpay.key.id}")
    private String razorpayKeyId;

    @GetMapping("/")
    public String init(Model model) {
        model.addAttribute("razorpayKeyId", razorpayKeyId);
        return "index";
    }

    @PostMapping(value = "/create-order", consumes = "application/json", produces = "application/json")
    @ResponseBody
    public ResponseEntity<StudentOrder> createOrder(@RequestBody StudentOrder studentOrder) {
        StudentOrder createdOrder = studentService.createOrder(studentOrder);
        return ResponseEntity.ok(createdOrder);
    }

    @PostMapping("/payment-callback")
    public String handlePaymentCallback(@RequestParam Map<String, String> responsePayload) {
        log.info("Razorpay payment callback received for order: {}",
                responsePayload.get("razorpay_order_id"));
        try {
            StudentOrder updatedOrder = studentService.updateOrder(responsePayload);
            log.info("Order updated successfully: {}", updatedOrder.getRazorpayOrderId());
            return "success";
        } catch (RuntimeException e) {
            log.error("Error updating order: {}", e.getMessage());
            return "Order not found: " + e.getMessage();
        } catch (Exception e) {
            log.error("Unexpected error occurred: {}", e.getMessage());
            return "Payment failed: " + e.getMessage();
        }
    }
}
