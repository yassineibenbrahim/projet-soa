package fr.insa.ecommerce.order;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Gestion des commandes : creation, mise a jour, suppression,
 * verification du stock (via Inventory Service).
 */
@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderRepository repository;
    private final InventoryClient inventory;

    public OrderController(OrderRepository repository, InventoryClient inventory) {
        this.repository = repository;
        this.inventory = inventory;
    }

    private Order find(Long id) {
        Order order = repository.findById(id).orElse(null);
        if (order == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande introuvable : " + id);
        }
        return order;
    }

    @GetMapping
    public List<Order> list() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Order get(@PathVariable Long id) {
        return find(id);
    }

    /**
     * Creation d'une commande : on verifie le stock de chaque article
     * aupres d'Inventory Service. Stock suffisant : CONFIRMED + stock
     * decremente. Sinon : PENDING_REPLENISHMENT + demande d'approvisionnement.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order create(@RequestBody Order order) {
        order.setId(null);
        boolean allAvailable = true;
        for (OrderItem item : order.getItems()) {
            if (!inventory.checkStock(item.getProductId(), item.getQuantity())) {
                allAvailable = false;
            }
        }
        if (allAvailable) {
            order.setStatus("CONFIRMED");
            Order saved = repository.save(order);
            for (OrderItem item : order.getItems()) {
                inventory.decrementStock(item.getProductId(), item.getQuantity());
            }
            return saved;
        }
        order.setStatus("PENDING_REPLENISHMENT");
        Order saved = repository.save(order);
        for (OrderItem item : order.getItems()) {
            if (!inventory.checkStock(item.getProductId(), item.getQuantity())) {
                inventory.createPendingOrder(saved.getId(), item.getProductId(), item.getQuantity());
            }
        }
        return saved;
    }

    @PutMapping("/{id}")
    public Order update(@PathVariable Long id, @RequestBody Order updated) {
        Order order = find(id);
        order.setCustomerId(updated.getCustomerId());
        order.setStatus(updated.getStatus());
        order.setItems(updated.getItems());
        return repository.save(order);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        repository.delete(find(id));
    }
}
