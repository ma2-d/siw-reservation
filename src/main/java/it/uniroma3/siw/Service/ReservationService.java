package it.uniroma3.siw.Service;

import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import it.uniroma3.siw.Model.Customer;
import it.uniroma3.siw.Model.Reservation;
import it.uniroma3.siw.Repository.ReservationRepository;
import jakarta.transaction.Transactional;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    public boolean isTableReserved(Long tableId, String timeSlot, java.time.LocalDate date) {
        return reservationRepository.existsByTablesIdAndDateAndTimeSlot(tableId, date, timeSlot);
    }
    public Reservation updateReservation(Long id, Reservation updatedReservation) {
        Reservation existingReservation = this.findById(id);
        if (existingReservation == null) {
            return null;
        }

        // فقط در صورتی که هنوز اجازه‌ی ویرایش داره
        if (existingReservation.getEditCount() >= 1) {
            return null; // یا می‌تونی exception بندازی
        }
        

        existingReservation.setNumberOfPeople(updatedReservation.getNumberOfPeople());
        existingReservation.setDate(updatedReservation.getDate());
        existingReservation.setTimeSlot(updatedReservation.getTimeSlot());
        existingReservation.setEditCount(existingReservation.getEditCount() + 1);
        
        existingReservation.setTables(updatedReservation.getTables());



        
       

        return reservationRepository.save(existingReservation);
    }
    public boolean isTableReservedForAnotherReservation(Long tableId, LocalDate date, String timeSlot, Long reservationId) {
        return reservationRepository.existsByTablesIdAndDateAndTimeSlotAndIdNot(tableId, date, timeSlot, reservationId);
    }

    @Transactional
    public Reservation save(Reservation reservation) {
        return reservationRepository.save(reservation);
    }

    public Reservation findById(Long id) {
        return reservationRepository.findById(id).orElse(null);
    }

    public List<Reservation> findByCustomer(Customer customer) {
        return reservationRepository.findByCustomer(customer);
    }

    public void delete(Reservation reservation) {
        reservationRepository.delete(reservation);
    }

    @Transactional
    public void deleteReservation(Long id) {
        reservationRepository.deleteById(id);
    }
    public Reservation findByIdWithTables(Long id) {
        return reservationRepository.findByIdWithTables(id);
    }
}
