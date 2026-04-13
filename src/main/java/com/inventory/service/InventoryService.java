package com.inventory.service;

import com.inventory.model.InventoryItem;
import com.inventory.model.StockChangeType;
import com.inventory.model.StockUpdateResult;
import com.inventory.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    public List<InventoryItem> getAllItems() {
        return inventoryRepository.findAll();
    }

    public Optional<InventoryItem> getItemById(Long id) {
        return inventoryRepository.findById(id);
    }

    public Optional<InventoryItem> getItemBySku(String sku) {
        return inventoryRepository.findBySku(sku);
    }

    @Transactional
    public StockUpdateResult updateStock(Long id, int quantityChange, StockChangeType changeType) {
        Optional<InventoryItem> optionalItem = inventoryRepository.findById(id);
        
        if (optionalItem.isEmpty()) {
            return StockUpdateResult.failure("Item not found with id: " + id);
        }

        return performStockUpdate(optionalItem.get(), quantityChange, changeType);
    }

    @Transactional
    public StockUpdateResult updateStockBySku(String sku, int quantityChange, StockChangeType changeType) {
        Optional<InventoryItem> optionalItem = inventoryRepository.findBySku(sku);
        
        if (optionalItem.isEmpty()) {
            return StockUpdateResult.failure("Item not found with SKU: " + sku);
        }

        return performStockUpdate(optionalItem.get(), quantityChange, changeType);
    }

    private StockUpdateResult performStockUpdate(InventoryItem item, int quantityChange, StockChangeType changeType) {
        int previousQuantity = item.getQuantity();
        int newQuantity;

        switch (changeType) {
            case ADDITION:
                newQuantity = previousQuantity + quantityChange;
                break;
            case REMOVAL:
            case SALE:
                newQuantity = previousQuantity - quantityChange;
                if (newQuantity < 0) {
                    return StockUpdateResult.failure(
                        String.format("Insufficient stock. Current: %d, Requested: %d", previousQuantity, quantityChange)
                    );
                }
                break;
            case RETURN:
                newQuantity = previousQuantity + quantityChange;
                break;
            case ADJUSTMENT:
                newQuantity = quantityChange;
                if (newQuantity < 0) {
                    return StockUpdateResult.failure("Adjustment quantity cannot result in negative stock");
                }
                break;
            default:
                return StockUpdateResult.failure("Unknown stock change type");
        }

        item.setQuantity(newQuantity);
        InventoryItem savedItem = inventoryRepository.save(item);

        return StockUpdateResult.success(savedItem, previousQuantity);
    }

    @Transactional
    public InventoryItem createItem(InventoryItem item) {
        if (inventoryRepository.existsBySku(item.getSku())) {
            throw new IllegalArgumentException("Item with SKU already exists: " + item.getSku());
        }
        return inventoryRepository.save(item);
    }

    @Transactional
    public InventoryItem updateItem(Long id, InventoryItem updatedItem) {
        InventoryItem existingItem = inventoryRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Item not found with id: " + id));
        
        existingItem.setProductName(updatedItem.getProductName());
        existingItem.setQuantity(updatedItem.getQuantity());
        existingItem.setMinimumStockLevel(updatedItem.getMinimumStockLevel());
        existingItem.setDescription(updatedItem.getDescription());
        
        return inventoryRepository.save(existingItem);
    }

    @Transactional
    public void deleteItem(Long id) {
        if (!inventoryRepository.existsById(id)) {
            throw new IllegalArgumentException("Item not found with id: " + id);
        }
        inventoryRepository.deleteById(id);
    }

    public List<InventoryItem> getLowStockItems() {
        return inventoryRepository.findAll().stream()
            .filter(InventoryItem::isBelowMinimumStock)
            .toList();
    }
}
