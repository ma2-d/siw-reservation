package it.uniroma3.siw.Controller;

import it.uniroma3.siw.Model.Customer;
import it.uniroma3.siw.Model.RestaurantTable;
import it.uniroma3.siw.Model.Reservation;
import it.uniroma3.siw.Service.CustomerService;
import it.uniroma3.siw.Service.ReservationService;
import it.uniroma3.siw.Service.RestaurantTableService;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
@Controller
@RequestMapping("/customers/{customerId}/reservations")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;
    @Autowired
    private CustomerService customerService;


    @Autowired
    private RestaurantTableService tableService;
 


    @GetMapping("/new")
    public String showReservationForm(@PathVariable Long customerId,@RequestParam(required = false) List<Long> tableIds,HttpSession session, Model model) {
        
        Long loggedInCustomerId = (Long) session.getAttribute("loggedInCustomerId");
        if (loggedInCustomerId == null || !loggedInCustomerId.equals(customerId)) {
            return "redirect:/customers/login";
        }

    	if (tableIds != null && !tableIds.isEmpty()) {
            model.addAttribute("selectedTableIds", tableIds);
        }
    	session.setAttribute("reservationFormAllowed", true);

        return "reservation_form";
        
    }

    @PostMapping("/new")
    public String createReservation(@RequestParam List<Long> tableIds,
                                    @RequestParam LocalDate date,
                                    @RequestParam String timeSlot,
                                    @RequestParam int numberOfPeople,
                                    HttpSession session,
                                    Model model,@PathVariable Long customerId) {

        Long loggedInCustomerId = (Long) session.getAttribute("loggedInCustomerId");
        if (loggedInCustomerId == null || !loggedInCustomerId.equals(customerId)) {
            return "redirect:/customers/login";
        }

    	// اینجا می‌تونی با customerId از دیتابیس اطلاعات کامل مشتری رو بگیری
    	Customer customer = customerService.findById(customerId);

        if (date.isBefore(LocalDate.now())) {
            
        	return "reservation_error";
        }
        
        Boolean allowed = (Boolean) session.getAttribute("reservationFormAllowed");
        if (allowed == null || !allowed) {
            return "reservation_expired";  // صفحه HTML جدا
        }


        for (Long tableId : tableIds) {
            if (reservationService.isTableReserved(tableId, timeSlot, date)) {
                model.addAttribute("error", "Selected table(s) already reserved for that time slot.");
                model.addAttribute("selectedTableIds", tableIds);
                return "reservation_form";
            }
        }
        

        List<RestaurantTable> tables = tableService.getTablesByIds(tableIds);

        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setDate(date);
        reservation.setTimeSlot(timeSlot);
        reservation.setNumberOfPeople(numberOfPeople);
        reservation.setTables(tables);
        int totalCapacity = reservation.getTables()
                .stream()
                .mapToInt(RestaurantTable::getCapacity)
                .sum();
        if (reservation.getNumberOfPeople() > totalCapacity) {
           
            return "reservation_error2";
        }
        

        reservationService.save(reservation);
        session.removeAttribute("reservationFormAllowed");
        System.out.println("Saved reservation ID: " + reservation.getId());

        return "redirect:/customers/" + customerId + "/reservations/success/" + reservation.getId();
    }

    @GetMapping("/success/{reservationId}")
    public String showSuccessPage(@PathVariable("reservationId") Long reservationId,HttpSession session, Model model,@PathVariable Long customerId) {
        Long loggedInCustomerId = (Long) session.getAttribute("loggedInCustomerId");
        if (loggedInCustomerId == null || !loggedInCustomerId.equals(customerId)) {
            return "redirect:/customers/login";
        }
    	
    	Reservation reservation = reservationService.findById(reservationId);
        if (reservation == null) {
            return "error";
        }
        model.addAttribute("reservation", reservation);
        return "reservation_success";
    }



}
