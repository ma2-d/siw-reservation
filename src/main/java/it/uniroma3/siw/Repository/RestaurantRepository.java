package it.uniroma3.siw.Repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import it.uniroma3.siw.Model.Restaurant;

@Repository
public interface RestaurantRepository extends CrudRepository<Restaurant, Long> {
}
