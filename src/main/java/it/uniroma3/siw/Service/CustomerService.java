package it.uniroma3.siw.Service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import it.uniroma3.siw.Model.Customer;
import it.uniroma3.siw.Model.Reservation;
import it.uniroma3.siw.Repository.CustomerRepository;
import it.uniroma3.siw.Repository.ReservationRepository;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private ReservationRepository reservationRepository;

    public Customer createCustomer(Customer customer) {
        return customerRepository.save(customer);
    }

    public List<Customer> getAllCustomers() {
        return (List<Customer>) customerRepository.findAll();
    }
    public Customer findByEmail(String email) {
        return customerRepository.findByEmail(email);
    }


    public Optional<Customer> getCustomerById(Long id) {
        return customerRepository.findById(id);
    }
    public Customer findById(Long id) {
        return customerRepository.findById(id).orElse(null);
    }

    public Customer updateCustomer(Long id, Customer updatedCustomer) {
        Optional<Customer> customerOptional = customerRepository.findById(id);
        if (customerOptional.isPresent()) {
            Customer customer = customerOptional.get();
            customer.setFirstName(updatedCustomer.getFirstName());
            customer.setLastName(updatedCustomer.getLastName());
            customer.setEmail(updatedCustomer.getEmail());
            customer.setPhone(updatedCustomer.getPhone());
                        return customerRepository.save(customer);
        }
        return null;     }

    public void deleteCustomer(Long id) {
        customerRepository.deleteById(id);
    }
    public Optional<Customer> findByEmailAndPassword(String email, String password) {
        return customerRepository.findByEmailAndPassword(email, password);
    }
    public Customer save(Customer customer) {
        return customerRepository.save(customer);
    }
    public List<Reservation> findByCustomer(Customer customer) {
        return reservationRepository.findByCustomer(customer);
    }

}
