package com.coder_prathamesh.razorpay_payment_integration.repo;

import com.coder_prathamesh.razorpay_payment_integration.entities.StudentOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentOrderRepo extends JpaRepository<StudentOrder, Long> {

    StudentOrder findByRazorpayOrderId(String razorpayOrderId);
}
