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
            session.setAttribute("loggedInCustomer", found.get());
            return "redirect:/customers/dashboard";
        } else {
            model.addAttribute("error", "Invalid email or password");
            return "login";
        }
    }

    @GetMapping("/dashboard")
    public String showDashboard(HttpSession session, Model model) {
        Customer customer = (Customer) session.getAttribute("loggedInCustomer");
        if (customer == null) {
            return "redirect:/customers/login";
        }
        model.addAttribute("firstName", customer.getFirstName());
        return "dashboard";
    }


    @GetMapping("/signup")
    public String showSignupForm(Model model) {
        model.addAttribute("customer", new Customer());
        return "signup";
    }

    @PostMapping("/signup")
    public String signupCustomer(@ModelAttribute Customer customer) {
    	   Customer existing = customerService.findByEmail(customer.getEmail());

    	    if (existing != null) {
    	        
    	        return "signup_error";  
    	    }
    	
    	
    	customerService.createCustomer(customer);
        return "redirect:/customers/login";
    }


    @GetMapping("/reservations")
    public String showCustomerReservations(HttpSession session, Model model) {
        Customer customer = (Customer) session.getAttribute("loggedInCustomer");
        if (customer == null) {
            return "redirect:/customers/login";
        }
        List<Reservation> reservations = reservationService.findByCustomer(customer);
        model.addAttribute("reservations", reservations);
        session.setAttribute("reservationFormAllowed", true);

        return "customer_reservations";
    }

   
  
    @PostMapping("/reservations/delete/{id}")
    public String deleteReservation(@PathVariable Long id, HttpSession session) {
        Customer customer = (Customer) session.getAttribute("loggedInCustomer");
        if (customer == null) {
            return "redirect:/customers/login";
        }
        Boolean allowed = (Boolean) session.getAttribute("reservationFormAllowed");
        if (allowed == null || !allowed) {

            return "edition_expired";  
        }
        Reservation reservation = reservationService.findById(id);
        if (reservation != null && reservation.getCustomer().getId().equals(customer.getId())) {
            System.out.println("Deleting reservation with ID: " + id);
            reservationService.deleteReservation(id);
        } else {
            System.out.println("Reservation not found or user mismatch");
        }
        session.removeAttribute("reservationFormAllowed");

        return "redirect:/customers/reservations";
    }



    // نمایش فرم ویرایش
    @GetMapping("/reservations/edit/{id}")
    public String showEditReservationForm(@PathVariable Long id, HttpSession session, Model model) {
        Customer customer = (Customer) session.getAttribute("loggedInCustomer");
        if (customer == null) {
            System.out.println("Customer not logged in. Redirecting to login.");
            return "redirect:/customers/login";
        }

        Reservation reservation = reservationService.findById(id);
        if (reservation == null) {
            System.out.println("Reservation not found for id: " + id);
            return "redirect:/customers/reservations";
        }

        if (!reservation.getCustomer().getId().equals(customer.getId())) {
            System.out.println("IDs not matching!");
            return "redirect:/customers/reservations";
        }


        if (reservation.getEditCount() >= 1) {
            System.out.println("Reservation already edited once.");
            return "redirect:/customers/reservations";
        }
        if (reservation.getDate().isBefore(LocalDate.now())) {
            
        	return "reservation_error";
        }

        System.out.println("Reservation found and ready for editing.");
        model.addAttribute("reservation", reservation);
        return "edit_reservation_form";  // صفحه فرم ویرایش
    }



    @PostMapping("/reservations/edit/{id}")
    public String updateReservation(@PathVariable Long id,
                                    @ModelAttribute("reservation") Reservation updatedReservation,
                                    HttpSession session) {

        Customer customer = (Customer) session.getAttribute("loggedInCustomer");
        if (customer == null) {
            return "redirect:/customers/login";
        }

        Reservation existingReservation = reservationService.findByIdWithTables(id);
        if (existingReservation == null || !existingReservation.getCustomer().getId().equals(customer.getId())) {
            return "error";
        }

        // اجازه فقط یک‌بار ویرایش
        if (existingReservation.getEditCount() >= 1) {
        	 return "redirect:/customers/reservations";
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

        

        // بروزرسانی اطلاعات
        existingReservation.setDate(updatedReservation.getDate());
        existingReservation.setTimeSlot(updatedReservation.getTimeSlot());
        existingReservation.setNumberOfPeople(updatedReservation.getNumberOfPeople());
        existingReservation.setEditCount(existingReservation.getEditCount() + 1); // افزایش شمارنده

        reservationService.save(existingReservation);

        return "redirect:/customers/reservations";
    }


    }
    

