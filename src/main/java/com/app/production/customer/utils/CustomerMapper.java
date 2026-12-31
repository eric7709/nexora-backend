package com.app.production.customer.utils;

import com.app.production.customer.Customer;
import com.app.production.customer.dto.*;
import org.springframework.stereotype.Component;
@Component
public class CustomerMapper {
    public CustomerResponseDTO response(Customer e) {
        return new CustomerResponseDTO(e.getId(), e.getTitle(), e.getFullName(), e.getPhone(),
            e.getEmail(), e.getBirthMonth(), e.getBirthDay());
    }
    public Customer entity(CustomerRequestDTO d) {
        com.app.production.common.Birthday.check(d.birthMonth(), d.birthDay());
        Customer e = new Customer();
        e.setTitle(d.title());
        e.setFullName(d.fullName());
        e.setPhone(d.phone());
        e.setEmail(d.email());
        e.setBirthMonth(d.birthMonth());
        e.setBirthDay(d.birthDay());
        return e;
    }
}
