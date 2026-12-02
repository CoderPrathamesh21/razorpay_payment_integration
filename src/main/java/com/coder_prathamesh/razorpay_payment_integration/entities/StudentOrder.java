package com.coder_prathamesh.razorpay_payment_integration.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "student_orders")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class StudentOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderId;
    private String name;
    private String email;
    private String phone;
    private String course;
    private Double amount;
    private String orderStatus;
    private String razorpayOrderId;

}
