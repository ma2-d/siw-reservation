package it.uniroma3.siw.Repository;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import it.uniroma3.siw.Model.Customer;


@Repository

public interface CustomerRepository extends CrudRepository<Customer, Long> {
	Optional<Customer> findByEmailAndPassword(String email, String password);
	Customer findByEmail(String email);


}