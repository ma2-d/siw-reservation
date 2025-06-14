package it.uniroma3.siw.Repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import it.uniroma3.siw.Model.Customer;
import it.uniroma3.siw.Model.Reservation;

@Repository
public interface ReservationRepository extends CrudRepository<Reservation, Long> {
	List<Reservation> findByCustomerId(Long customerId);
	List<Reservation> findByCustomer(Customer customer);
	boolean existsByTablesIdAndDateAndTimeSlot(Long tableId, LocalDate date, String timeSlot);
	boolean existsByTablesIdAndDateAndTimeSlotAndIdNot(Long tableId, LocalDate date, String timeSlot, Long excludeId);
    @Query("SELECT r FROM Reservation r LEFT JOIN FETCH r.tables WHERE r.id = :id")
    Reservation findByIdWithTables(@Param("id") Long id);  
}
