package com.coder_prathamesh.razorpay_payment_integration.service;

import com.coder_prathamesh.razorpay_payment_integration.entities.StudentOrder;
import com.coder_prathamesh.razorpay_payment_integration.repo.StudentOrderRepo;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentOrderRepo studentOrderRepo;

    @Value("${razorpay.key.id}")
    private String razorPayKey;

    @Value("${razorpay.secret.key}")
    private String razorPaySecret;

    public StudentOrder createOrder(StudentOrder studentOrder) {
        try {
            RazorpayClient razorpayClient = new RazorpayClient(razorPayKey, razorPaySecret);
            // Create an order in Razorpay
            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", studentOrder.getAmount() * 100); // Amount in paise
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt",studentOrder.getEmail());
            orderRequest.put("payment_capture", true);

            Order razorpayOrder = razorpayClient.orders.create(orderRequest);
            log.info("Razorpay Order created: {}", razorpayOrder.toString());
            studentOrder.setRazorpayOrderId(razorpayOrder.get("id"));
            studentOrder.setOrderStatus(razorpayOrder.get("status"));
            return studentOrderRepo.save(studentOrder);
        } catch (Exception e) {
            log.error("Error creating Razorpay order: {}", e.getMessage());
            throw new RuntimeException("Error creating Razorpay order: " + e.getMessage());
        }
    }

    public StudentOrder updateOrder(Map<String, String> responsePayload) {
        try {
            JSONObject callback = new JSONObject(responsePayload);
            if (!Utils.verifyPaymentSignature(callback, razorPaySecret)) {
                throw new RuntimeException("Invalid Razorpay payment signature");
            }
        } catch (Exception e) {
            log.error("Failed to verify Razorpay payment callback", e);
            throw new RuntimeException("Failed to verify Razorpay payment callback", e);
        }

        String razorpayOrderId = responsePayload.get("razorpay_order_id");
        StudentOrder existingOrder = studentOrderRepo.findByRazorpayOrderId(razorpayOrderId);
        if (existingOrder != null) {
            existingOrder.setOrderStatus("PAYMENT_SUCCESS");
            return studentOrderRepo.save(existingOrder);
        } else {
            log.error("Order not found with Razorpay Order ID: {}", razorpayOrderId);
            throw new RuntimeException("Order not found with Razorpay Order ID: " + razorpayOrderId);
        }
    }

}
