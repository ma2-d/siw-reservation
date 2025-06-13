package it.uniroma3.siw.Repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import it.uniroma3.siw.Model.RestaurantTable;

@Repository
public interface TableRepository extends CrudRepository<RestaurantTable, Long> {
	 List<RestaurantTable> findByRestaurantId(Long restaurantId);
}
