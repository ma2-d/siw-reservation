package it.uniroma3.siw.Model;


import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;

@Entity
public class Reservation {

	    @Id
	    @GeneratedValue(strategy = GenerationType.AUTO)
	    private Long id;



	    @Column(nullable = false)
	    private int numberOfPeople;       
	    private LocalDate date;
	    private String timeSlot;
	    @Column(nullable = false)
	    private int editCount = 0;         
	    @ManyToOne
	    @JoinColumn(name = "customer_id", nullable = false)
	    private Customer customer;  
	    @ManyToMany
	    @JoinTable(
	        name = "reservation_table",
	        joinColumns = @JoinColumn(name = "reservation_id"),
	        inverseJoinColumns = @JoinColumn(name = "table_id")
	    )
	    private List<RestaurantTable> tables;
	    
        public List<RestaurantTable> getTables() {
			return tables;
		}
		public void setTables(List<RestaurantTable> tables) {
			this.tables = tables;
		}
		public Long getId() {
	        return id;
	    }

		public int getNumberOfPeople() {
			return numberOfPeople;
		}
		public void setNumberOfPeople(int numberOfPeople) {
			this.numberOfPeople = numberOfPeople;
		}
		public int getEditCount() {
			return editCount;
		}
		public void setEditCount(int editCount) {
			this.editCount = editCount;
		}

		public LocalDate getDate() {
			return date;
		}
		public void setDate(LocalDate date) {
			this.date = date;
		}
		public String getTimeSlot() {
			return timeSlot;
		}
		public void setTimeSlot(String timeSlot) {
			this.timeSlot = timeSlot;
		}
		public void setId(Long id) {
			this.id = id;
		}
		public Customer getCustomer() {
			return customer;
		}
		public void setCustomer(Customer customer) {
			this.customer = customer;
		}
}
