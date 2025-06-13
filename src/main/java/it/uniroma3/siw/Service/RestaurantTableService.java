package it.uniroma3.siw.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import it.uniroma3.siw.Model.RestaurantTable;
import it.uniroma3.siw.Repository.TableRepository;

@Service
public class RestaurantTableService {

    @Autowired
    private TableRepository tableRepository;

    public RestaurantTable createTable(RestaurantTable table) {
        return tableRepository.save(table);
    }

    public List<RestaurantTable> getAllTables() {
        return (List<RestaurantTable>) tableRepository.findAll();
    }

    public Optional<RestaurantTable> getTableById(Long id) {
        return tableRepository.findById(id);
    }

    public RestaurantTable updateTable(Long id, RestaurantTable updatedTable) {
        Optional<RestaurantTable> tableOptional = tableRepository.findById(id);
        if (tableOptional.isPresent()) {
            RestaurantTable table = tableOptional.get();
            table.setCapacity(updatedTable.getCapacity());
            table.setTableNumber(updatedTable.getTableNumber());
            table.setRestaurant(updatedTable.getRestaurant());
            return tableRepository.save(table);
        }
        return null;
    }

    public void deleteTable(Long id) {
        tableRepository.deleteById(id);
    }

        public List<RestaurantTable> getTablesByRestaurantId(Long restaurantId) {
        
        return tableRepository.findByRestaurantId(restaurantId);
    }
        public List<RestaurantTable> getTablesByIds(List<Long> ids) {
            Iterable<RestaurantTable> iterable = tableRepository.findAllById(ids);
            List<RestaurantTable> tables = new ArrayList<>();
            iterable.forEach(tables::add);
            return tables;
        }

}
