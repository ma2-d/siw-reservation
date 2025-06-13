package it.uniroma3.siw.Controller;

import it.uniroma3.siw.Model.RestaurantTable;
import it.uniroma3.siw.Service.RestaurantTableService;
import jakarta.servlet.http.HttpSession;
import it.uniroma3.siw.Service.RestaurantService;
import it.uniroma3.siw.Model.Customer;
import it.uniroma3.siw.Model.Restaurant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/restaurants/{restaurantId}/tables")
public class RestaurantTableController {

    @Autowired
    private RestaurantTableService tableService;

    @Autowired
    private RestaurantService restaurantService;
    private Customer getLoggedInCustomer(HttpSession session) {
        return (Customer) session.getAttribute("loggedInCustomer");
    }
    @GetMapping
    public String getTablesByRestaurant(@PathVariable Long restaurantId,HttpSession session, Model model) {
    	Customer customer = getLoggedInCustomer(session);
    	if (customer == null) {
    	    return "redirect:/customers/login";
    	}
    	List<RestaurantTable> tables = tableService.getTablesByRestaurantId(restaurantId);
        model.addAttribute("tables", tables);

        Optional<Restaurant> restaurant = restaurantService.getRestaurantById(restaurantId);
        if (restaurant.isPresent()) {
            model.addAttribute("restaurant", restaurant.get());
        } else {
            return "error";
        }
        model.addAttribute("restaurantId", restaurantId);
        return "tables";  // صفحه نمایش لیست میزها با امکان انتخاب چندتایی
    }

    // تغییر مسیر به /reservations/new با ارسال پارامترهای میزها به صورت کوئری
    @PostMapping("/select")
    public String postSelectedTables(@PathVariable Long restaurantId,HttpSession session,
                                     @RequestParam(name = "tableIds") List<Long> selectedTableIds) {

    	Customer customer = getLoggedInCustomer(session);
    	if (customer == null) {
    	    return "redirect:/customers/login";
    	}

    	String tableIdsParam = selectedTableIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        return "redirect:/reservations/new?tableIds=" + tableIdsParam;
    }
}
