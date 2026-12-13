package fr.insa.ecommerce.inventory;

import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Gestion du stock : ajout, suppression, mise a jour des articles,
 * verification du stock, commandes en attente d'approvisionnement.
 */
@RestController
@RequestMapping("/inventory")
public class InventoryController {

    private final StockItemRepository items;
    private final PendingOrderRepository pending;

    public InventoryController(StockItemRepository items, PendingOrderRepository pending) {
        this.items = items;
        this.pending = pending;
    }

    private StockItem findItem(Long id) {
        StockItem item = items.findById(id).orElse(null);
        if (item == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Article introuvable : " + id);
        }
        return item;
    }

    private PendingOrder findPending(Long id) {
        PendingOrder order = pending.findById(id).orElse(null);
        if (order == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Demande introuvable : " + id);
        }
        return order;
    }

    // --- Gestion du stock (CRUD) ---
    @GetMapping("/items")
    public List<StockItem> listItems() {
        return items.findAll();
    }

    @GetMapping("/items/{id}")
    public StockItem getItem(@PathVariable Long id) {
        return findItem(id);
    }

    @PostMapping("/items")
    @ResponseStatus(HttpStatus.CREATED)
    public StockItem createItem(@Valid @RequestBody StockItem item) {
        item.setId(null);
        return items.save(item);
    }

    @PutMapping("/items/{id}")
    public StockItem updateItem(@PathVariable Long id, @Valid @RequestBody StockItem updated) {
        StockItem item = findItem(id);
        item.setName(updated.getName());
        item.setSku(updated.getSku());
        item.setQuantity(updated.getQuantity());
        item.setPrice(updated.getPrice());
        return items.save(item);
    }

    @DeleteMapping("/items/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteItem(@PathVariable Long id) {
        items.delete(findItem(id));
    }

    // --- Verification du stock ---
    @GetMapping("/items/{id}/check")
    public Map<String, Object> checkStock(@PathVariable Long id,
            @RequestParam(defaultValue = "1") int quantity) {
        StockItem item = findItem(id);
        boolean available = item.getQuantity() >= quantity;
        return Map.of("productId", item.getId(), "requested", quantity,
                "available", item.getQuantity(), "sufficient", available);
    }

    /** Decremente le stock apres confirmation d'une commande. */
    @PutMapping("/items/{id}/decrement")
    public StockItem decrement(@PathVariable Long id, @RequestParam int quantity) {
        StockItem item = findItem(id);
        if (item.getQuantity() < quantity) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Stock insuffisant pour l'article " + id);
        }
        item.setQuantity(item.getQuantity() - quantity);
        return items.save(item);
    }

    /** Reapprovisionnement d'un article. */
    @PutMapping("/items/{id}/restock")
    public StockItem restock(@PathVariable Long id, @RequestParam int quantity) {
        StockItem item = findItem(id);
        item.setQuantity(item.getQuantity() + quantity);
        return items.save(item);
    }

    // --- Commandes en attente d'approvisionnement ---
    @GetMapping("/pending")
    public List<PendingOrder> listPending() {
        return pending.findAll();
    }

    @PostMapping("/pending")
    @ResponseStatus(HttpStatus.CREATED)
    public PendingOrder createPending(@RequestBody PendingOrder pendingOrder) {
        pendingOrder.setId(null);
        pendingOrder.setStatus("PENDING");
        return pending.save(pendingOrder);
    }

    /** Marque une demande comme approvisionnee (apres reappro du stock). */
    @PutMapping("/pending/{id}/resolve")
    public PendingOrder resolvePending(@PathVariable Long id) {
        PendingOrder order = findPending(id);
        order.setStatus("RESOLVED");
        return pending.save(order);
    }
}
