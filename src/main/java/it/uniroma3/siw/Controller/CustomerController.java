package it.uniroma3.siw.Controller;

import it.uniroma3.siw.Model.Customer;
import it.uniroma3.siw.Model.Reservation;
import it.uniroma3.siw.Model.RestaurantTable;
import it.uniroma3.siw.Service.CustomerService;
import it.uniroma3.siw.Service.ReservationService;
import jakarta.servlet.http.HttpSession;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;
    @Autowired
    private ReservationService reservationService;



    @GetMapping("/login")
    public String showLoginForm(Model model) {
        model.addAttribute("customer", new Customer());
        return "login";
    }
    @PostMapping("/login")
    public String loginCustomer(@ModelAttribute Customer customer, Model model, HttpSession session) {
        Optional<Customer> found = customerService.findByEmailAndPassword(customer.getEmail(), customer.getPassword());
        if (found.isPresent()) {
            Customer loggedInCustomer = found.get();
            session.setAttribute("loggedInCustomerId", loggedInCustomer.getId());  // فقط id
            // یا session.setAttribute("loggedInCustomer", loggedInCustomer);  // کل شیء کاربر
            return "redirect:/customers/dashboard/" + loggedInCustomer.getId();
        } else {
            model.addAttribute("error", "Invalid email or password");
            return "login";
        }
        
    }




    @GetMapping("/dashboard/{id}")
    public String showDashboard(@PathVariable Long id,HttpSession session, Model model) {
    	Long customerId = (Long) session.getAttribute("loggedInCustomerId");
    	if (customerId == null) {
    	    return "redirect:/customers/login";
    	}
    	if (!customerId.equals(id)) {
            return "redirect:/access-denied";  // یا هر صفحه خطایی که تعریف کردی
    	}
    	Customer customer = customerService.findById(customerId);
        model.addAttribute("firstName", customer.getFirstName());
        return "dashboard";
    }


    @GetMapping("/signup")
    public String showSignupForm(Model model) {
        model.addAttribute("customer", new Customer());
        return "signup";
    }

    @PostMapping("/signup")
    public String signupCustomer(@ModelAttribute Customer customer, Model model) {
    	   Customer existing = customerService.findByEmail(customer.getEmail());

    	    if (existing != null) {
    	        model.addAttribute("error","the Email exists");
    	    	return "signup";
    	    }

    	    
  
   
    	
    	customerService.createCustomer(customer);
        return "redirect:/customers/login";
    }


    @GetMapping("/reservations/{customerId}")
    public String showCustomerReservations(@PathVariable Long customerId,HttpSession session, Model model) {
    	Long loggedInCustomerId = (Long) session.getAttribute("loggedInCustomerId");
    	if (loggedInCustomerId == null ||  !loggedInCustomerId.equals(customerId)) {
    	    return "redirect:/customers/login";
    	}
        List<Reservation> reservations = reservationService.findByCustomerId(customerId);
        model.addAttribute("reservations", reservations);
        session.setAttribute("reservationFormAllowed", true);

        return "customer_reservations";
    }

   
    @PostMapping("/reservations/delete/{customerId}/{reservationId}")
    public String deleteReservation( @PathVariable Long customerId,
    	    @PathVariable Long reservationId, HttpSession session) {
    	Long loggedInCustomerId = (Long) session.getAttribute("loggedInCustomerId");
    	if (loggedInCustomerId == null ||  !loggedInCustomerId.equals(customerId)) {
    	    return "redirect:/customers/login";
    	}
    	
        Boolean allowed = (Boolean) session.getAttribute("reservationFormAllowed");
        if (allowed == null || !allowed) {

            return "edition_expired";  
        }
        Reservation reservation = reservationService.findById(reservationId);
        if (reservation != null && reservation.getCustomer().getId().equals(customerId)) {
            reservationService.deleteReservation(reservationId);
        } else {
            System.out.println("Reservation not found or user mismatch");
        }
        session.removeAttribute("reservationFormAllowed");

        return "redirect:/customers/reservations/" + customerId;

    }
    @GetMapping("/reservations/{customerId}/details/{reservationId}")
    public String showReservationDetails(@PathVariable Long customerId,
                                         @PathVariable Long reservationId,
                                         HttpSession session, Model model) {
        Long loggedInCustomerId = (Long) session.getAttribute("loggedInCustomerId");
        if (loggedInCustomerId == null || !loggedInCustomerId.equals(customerId)) {
            return "redirect:/customers/login";
        }
        
        Reservation reservation = reservationService.findById(reservationId);
        if (reservation == null || !reservation.getCustomer().getId().equals(customerId)) {
            return "error";
        }
        
        model.addAttribute("reservation", reservation);
        return "reservation_details";
    }



    @GetMapping("/reservations/edit/{customerId}/{reservationId}")
    public String showEditReservationForm(
            @PathVariable Long customerId,
            @PathVariable Long reservationId,
            HttpSession session,
            Model model) {

        Long loggedInCustomerId = (Long) session.getAttribute("loggedInCustomerId");
        if (loggedInCustomerId == null) {
            return "redirect:/customers/login";
        }
        if (!loggedInCustomerId.equals(customerId)) {
            return "redirect:/access-denied";  // صفحه خطا یا دسترسی ممنوع
        }

        Reservation reservation = reservationService.findById(reservationId);
        if (reservation == null) {
            System.out.println("Reservation not found for id: " + reservationId);
            return "redirect:/customers/reservations";
        }

        if (!reservation.getCustomer().getId().equals(customerId)) {
            System.out.println("IDs not matching!");
            return "redirect:/customers/reservations";
        }

        if (reservation.getEditCount() >= 1) {
            System.out.println("Reservation already edited once.");
            return "redirect:/customers/reservations/" + customerId;
        }

        if (reservation.getDate().isBefore(LocalDate.now())) {
            return "reservation_error";  // صفحه خطا برای رزروهای گذشته
        }

        model.addAttribute("reservation", reservation);
        return "edit_reservation_form";  // صفحه فرم ویرایش رزرو
    }



    @PostMapping("/reservations/edit/{customerId}/{reservationId}")
    public String updateReservation(
            @PathVariable Long customerId,
            @PathVariable Long reservationId,
            @ModelAttribute("reservation") Reservation updatedReservation,
            HttpSession session) {

        Long loggedInCustomerId = (Long) session.getAttribute("loggedInCustomerId");
        if (loggedInCustomerId == null) {
            return "redirect:/customers/login";
        }

        // چک کردن اینکه مشتری در آدرس URL با مشتری وارد شده در سشن یکی باشه
        if (!loggedInCustomerId.equals(customerId)) {
            return "redirect:/access-denied";  // یا صفحه خطای مناسب
        }

        Reservation existingReservation = reservationService.findByIdWithTables(reservationId);
        if (existingReservation == null || !existingReservation.getCustomer().getId().equals(customerId)) {
            return "error";  // یا صفحه خطای مناسب
        }

        // اجازه فقط یک‌بار ویرایش
        if (existingReservation.getEditCount() >= 1) {
        	return "redirect:/customers/reservations/" + customerId;
        }

        List<RestaurantTable> tables = existingReservation.getTables();
        if (tables == null || tables.isEmpty()) {
            return "reservation_error3";
        }

        int totalCapacity = tables.stream().mapToInt(RestaurantTable::getCapacity).sum();
        if (updatedReservation.getNumberOfPeople() > totalCapacity) {
            return "reservation_error2";
        }

        if (updatedReservation.getDate().isBefore(LocalDate.now())) {
            return "reservation_error";
        }

        for (RestaurantTable table : tables) {
            if (reservationService.isTableReservedForAnotherReservation(
                    table.getId(),
                    updatedReservation.getDate(),
                    updatedReservation.getTimeSlot(),
                    existingReservation.getId())) {
                return "reservation_error_conf";  // صفحه خطای مناسب
            }
        }

        // بروز رسانی اطلاعات رزرو
        existingReservation.setDate(updatedReservation.getDate());
        existingReservation.setTimeSlot(updatedReservation.getTimeSlot());
        existingReservation.setNumberOfPeople(updatedReservation.getNumberOfPeople());
        existingReservation.setEditCount(existingReservation.getEditCount() + 1); // افزایش شمارنده

        reservationService.save(existingReservation);

        return "redirect:/customers/reservations/" + customerId;

    }


    }
    

