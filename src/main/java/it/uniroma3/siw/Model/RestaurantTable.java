package it.uniroma3.siw.Model;

	import java.util.List;

	import jakarta.persistence.Column;
	import jakarta.persistence.Entity;
	import jakarta.persistence.GeneratedValue;
	import jakarta.persistence.GenerationType;
	import jakarta.persistence.Id;
	import jakarta.persistence.ManyToMany;
	import jakarta.persistence.ManyToOne;
	import jakarta.persistence.JoinColumn;

	@Entity
	public class RestaurantTable {

	    @Id
	    @GeneratedValue(strategy = GenerationType.AUTO)
	    private Long id;

	    @Column(nullable = false)
	    private int tableNumber;  
	    @Column(nullable = false)
	    private int capacity;   
	    @ManyToOne
	    @JoinColumn(name = "restaurant_id", nullable = false)
	    private Restaurant restaurant;  
	    @ManyToMany(mappedBy = "tables")
	    private List<Reservation> reservations;  
	    

	    public Long getId() {
	        return id;
	    }

	    public int getTableNumber() {
	        return tableNumber;
	    }

	    public void setTableNumber(int tableNumber) {
	        this.tableNumber = tableNumber;
	    }

	    public int getCapacity() {
	        return capacity;
	    }

	    public void setCapacity(int capacity) {
	        this.capacity = capacity;
	    }



	    public Restaurant getRestaurant() {
	        return restaurant;
	    }

	    public void setRestaurant(Restaurant restaurant) {
	        this.restaurant = restaurant;
	    }

	    public List<Reservation> getReservations() {
	        return reservations;
	    }

	    public void setReservations(List<Reservation> reservations) {
	        this.reservations = reservations;
	    }
	}


