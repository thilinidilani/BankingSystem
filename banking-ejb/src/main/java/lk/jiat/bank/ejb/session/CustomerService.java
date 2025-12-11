package lk.jiat.bank.ejb.session;

import jakarta.ejb.Remote;
import lk.jiat.bank.ejb.entity.Customer;

import java.util.List;

@Remote
public interface CustomerService {
    void register(Customer customer);

    Customer findByEmail(String email);

    // findByPassword(String password);

    List<Customer> getAllCustomers();
}

