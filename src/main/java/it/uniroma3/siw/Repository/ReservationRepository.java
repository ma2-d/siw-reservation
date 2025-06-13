package it.uniroma3.siw.Repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import it.uniroma3.siw.Model.Customer;
import it.uniroma3.siw.Model.Reservation;

@Repository
public interface ReservationRepository extends CrudRepository<Reservation, Long> {
	List<Reservation> findByCustomerId(Long customerId);
	List<Reservation> findByCustomer(Customer customer);
	boolean existsByTablesIdAndDateAndTimeSlot(Long tableId, LocalDate date, String timeSlot);
	boolean existsByTablesIdAndDateAndTimeSlotAndIdNot(Long tableId, LocalDate date, String timeSlot, Long excludeId);

}
