package it.uniroma3.siw.Service;


	import java.util.List;
	import java.util.Optional;

	import org.springframework.beans.factory.annotation.Autowired;
	import org.springframework.stereotype.Service;

	import it.uniroma3.siw.Model.Restaurant;
	import it.uniroma3.siw.Repository.RestaurantRepository;

	@Service
	public class RestaurantService {

	    @Autowired
	    private RestaurantRepository restaurantRepository;

	    public Restaurant createRestaurant(Restaurant restaurant) {
	        return restaurantRepository.save(restaurant);
	    }

	    public List<Restaurant> getAllRestaurants() {
	        return (List<Restaurant>) restaurantRepository.findAll();
	    }

	    public Optional<Restaurant> getRestaurantById(Long id) {
	        return restaurantRepository.findById(id);
	    }

	    public Restaurant updateRestaurant(Long id, Restaurant updatedRestaurant) {
	        Optional<Restaurant> restaurantOptional = restaurantRepository.findById(id);
	        if (restaurantOptional.isPresent()) {
	            Restaurant restaurant = restaurantOptional.get();
	            restaurant.setName(updatedRestaurant.getName());
	            restaurant.setAddress(updatedRestaurant.getAddress());
	            return restaurantRepository.save(restaurant);
	        }
	        return null;
	    }

	    public void deleteRestaurant(Long id) {
	        restaurantRepository.deleteById(id);
	    }
	}
