package com.inventory.service;

import com.inventory.model.InventoryItem;
import com.inventory.model.StockChangeType;
import com.inventory.model.StockUpdateResult;
import com.inventory.repository.InventoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class InventoryServiceTest {

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private InventoryRepository inventoryRepository;

    @BeforeEach
    void setUp() {
        inventoryRepository.deleteAll();
    }

    private InventoryItem createTestItem(String sku, String name, int quantity, int minStock) {
        InventoryItem item = new InventoryItem(sku, name, quantity, minStock);
        return inventoryService.createItem(item);
    }

    @Nested
    @DisplayName("Stock Addition Tests")
    class StockAdditionTests {

        @Test
        @DisplayName("Should add stock successfully")
        void shouldAddStockSuccessfully() {
            InventoryItem item = createTestItem("SKU001", "Test Product", 100, 10);
            
            StockUpdateResult result = inventoryService.updateStock(
                item.getId(), 50, StockChangeType.ADDITION
            );
            
            assertTrue(result.isSuccess());
            assertEquals(100, result.getPreviousQuantity());
            assertEquals(150, result.getNewQuantity());
            assertEquals(150, result.getItem().getQuantity());
        }

        @Test
        @DisplayName("Should add stock by SKU successfully")
        void shouldAddStockBySkuSuccessfully() {
            createTestItem("SKU002", "Test Product 2", 50, 10);
            
            StockUpdateResult result = inventoryService.updateStockBySku(
                "SKU002", 25, StockChangeType.ADDITION
            );
            
            assertTrue(result.isSuccess());
            assertEquals(50, result.getPreviousQuantity());
            assertEquals(75, result.getNewQuantity());
        }
    }

    @Nested
    @DisplayName("Stock Removal Tests")
    class StockRemovalTests {

        @Test
        @DisplayName("Should remove stock successfully")
        void shouldRemoveStockSuccessfully() {
            InventoryItem item = createTestItem("SKU003", "Test Product 3", 100, 10);
            
            StockUpdateResult result = inventoryService.updateStock(
                item.getId(), 30, StockChangeType.REMOVAL
            );
            
            assertTrue(result.isSuccess());
            assertEquals(100, result.getPreviousQuantity());
            assertEquals(70, result.getNewQuantity());
        }

        @Test
        @DisplayName("Should fail when removing more stock than available")
        void shouldFailWhenRemovingMoreStockThanAvailable() {
            InventoryItem item = createTestItem("SKU004", "Test Product 4", 50, 10);
            
            StockUpdateResult result = inventoryService.updateStock(
                item.getId(), 100, StockChangeType.REMOVAL
            );
            
            assertFalse(result.isSuccess());
            assertTrue(result.getMessage().contains("Insufficient stock"));
            assertEquals(50, inventoryService.getItemById(item.getId()).get().getQuantity());
        }

        @Test
        @DisplayName("Should fail when removing exactly the available stock")
        void shouldFailWhenRemovingMoreThanAvailable() {
            InventoryItem item = createTestItem("SKU005", "Test Product 5", 50, 10);
            
            StockUpdateResult result = inventoryService.updateStock(
                item.getId(), 51, StockChangeType.REMOVAL
            );
            
            assertFalse(result.isSuccess());
        }
    }

    @Nested
    @DisplayName("Sale Tests")
    class SaleTests {

        @Test
        @DisplayName("Should process sale successfully")
        void shouldProcessSaleSuccessfully() {
            InventoryItem item = createTestItem("SKU006", "Product for Sale", 100, 20);
            
            StockUpdateResult result = inventoryService.updateStock(
                item.getId(), 5, StockChangeType.SALE
            );
            
            assertTrue(result.isSuccess());
            assertEquals(100, result.getPreviousQuantity());
            assertEquals(95, result.getNewQuantity());
        }

        @Test
        @DisplayName("Should fail sale when insufficient stock")
        void shouldFailSaleWhenInsufficientStock() {
            InventoryItem item = createTestItem("SKU007", "Limited Stock Product", 10, 5);
            
            StockUpdateResult result = inventoryService.updateStock(
                item.getId(), 15, StockChangeType.SALE
            );
            
            assertFalse(result.isSuccess());
            assertTrue(result.getMessage().contains("Insufficient stock"));
        }
    }

    @Nested
    @DisplayName("Return Tests")
    class ReturnTests {

        @Test
        @DisplayName("Should process return successfully")
        void shouldProcessReturnSuccessfully() {
            InventoryItem item = createTestItem("SKU008", "Returnable Product", 95, 20);
            
            StockUpdateResult result = inventoryService.updateStock(
                item.getId(), 5, StockChangeType.RETURN
            );
            
            assertTrue(result.isSuccess());
            assertEquals(95, result.getPreviousQuantity());
            assertEquals(100, result.getNewQuantity());
        }

        @Test
        @DisplayName("Should handle bulk return")
        void shouldHandleBulkReturn() {
            InventoryItem item = createTestItem("SKU009", "Bulk Return Product", 50, 10);
            
            StockUpdateResult result = inventoryService.updateStock(
                item.getId(), 100, StockChangeType.RETURN
            );
            
            assertTrue(result.isSuccess());
            assertEquals(150, result.getNewQuantity());
        }
    }

    @Nested
    @DisplayName("Adjustment Tests")
    class AdjustmentTests {

        @Test
        @DisplayName("Should adjust stock to exact quantity")
        void shouldAdjustStockToExactQuantity() {
            InventoryItem item = createTestItem("SKU010", "Adjustable Product", 100, 20);
            
            StockUpdateResult result = inventoryService.updateStock(
                item.getId(), 75, StockChangeType.ADJUSTMENT
            );
            
            assertTrue(result.isSuccess());
            assertEquals(100, result.getPreviousQuantity());
            assertEquals(75, result.getNewQuantity());
        }

        @Test
        @DisplayName("Should adjust stock to zero")
        void shouldAdjustStockToZero() {
            InventoryItem item = createTestItem("SKU011", "Zero Stock Product", 50, 10);
            
            StockUpdateResult result = inventoryService.updateStock(
                item.getId(), 0, StockChangeType.ADJUSTMENT
            );
            
            assertTrue(result.isSuccess());
            assertEquals(0, result.getNewQuantity());
        }

        @Test
        @DisplayName("Should fail negative adjustment")
        void shouldFailNegativeAdjustment() {
            InventoryItem item = createTestItem("SKU012", "Negative Adjustment Product", 50, 10);
            
            StockUpdateResult result = inventoryService.updateStock(
                item.getId(), -10, StockChangeType.ADJUSTMENT
            );
            
            assertFalse(result.isSuccess());
            assertTrue(result.getMessage().contains("negative"));
        }
    }

    @Nested
    @DisplayName("Low Stock Detection Tests")
    class LowStockDetectionTests {

        @Test
        @DisplayName("Should detect items below minimum stock level")
        void shouldDetectItemsBelowMinimumStockLevel() {
            createTestItem("SKU013", "Low Stock Item 1", 5, 10);
            createTestItem("SKU014", "Low Stock Item 2", 8, 10);
            createTestItem("SKU015", "Normal Stock Item", 50, 10);
            
            var lowStockItems = inventoryService.getLowStockItems();
            
            assertEquals(2, lowStockItems.size());
        }

        @Test
        @DisplayName("Should detect when stock drops below minimum after sale")
        void shouldDetectWhenStockDropsBelowMinimumAfterSale() {
            InventoryItem item = createTestItem("SKU016", "Monitored Product", 25, 20);
            
            assertTrue(inventoryService.getLowStockItems().isEmpty());
            
            inventoryService.updateStock(item.getId(), 10, StockChangeType.SALE);
            
            var lowStockItems = inventoryService.getLowStockItems();
            assertEquals(1, lowStockItems.size());
            assertEquals("SKU016", lowStockItems.get(0).getSku());
        }
    }

    @Nested
    @DisplayName("Error Handling Tests")
    class ErrorHandlingTests {

        @Test
        @DisplayName("Should fail when item not found by ID")
        void shouldFailWhenItemNotFoundById() {
            StockUpdateResult result = inventoryService.updateStock(
                999L, 10, StockChangeType.ADDITION
            );
            
            assertFalse(result.isSuccess());
            assertTrue(result.getMessage().contains("not found"));
        }

        @Test
        @DisplayName("Should fail when item not found by SKU")
        void shouldFailWhenItemNotFoundBySku() {
            StockUpdateResult result = inventoryService.updateStockBySku(
                "NONEXISTENT", 10, StockChangeType.ADDITION
            );
            
            assertFalse(result.isSuccess());
            assertTrue(result.getMessage().contains("not found"));
        }
    }

    @Nested
    @DisplayName("Concurrent Operations Tests")
    class ConcurrentOperationsTests {

        @Test
        @DisplayName("Should handle multiple additions correctly")
        void shouldHandleMultipleAdditionsCorrectly() {
            InventoryItem item = createTestItem("SKU017", "Multi-Add Product", 100, 10);
            
            inventoryService.updateStock(item.getId(), 20, StockChangeType.ADDITION);
            inventoryService.updateStock(item.getId(), 30, StockChangeType.ADDITION);
            StockUpdateResult result = inventoryService.updateStock(
                item.getId(), 50, StockChangeType.ADDITION
            );
            
            assertEquals(200, result.getNewQuantity());
        }

        @Test
        @DisplayName("Should handle alternating add and remove operations")
        void shouldHandleAlternatingAddAndRemoveOperations() {
            InventoryItem item = createTestItem("SKU018", "Alternating Product", 100, 10);
            
            inventoryService.updateStock(item.getId(), 50, StockChangeType.ADDITION);
            inventoryService.updateStock(item.getId(), 30, StockChangeType.REMOVAL);
            inventoryService.updateStock(item.getId(), 20, StockChangeType.ADDITION);
            
            assertEquals(140, inventoryService.getItemById(item.getId()).get().getQuantity());
        }
    }

    @Nested
    @DisplayName("Edge Case Tests")
    class EdgeCaseTests {

        @Test
        @DisplayName("Should handle zero quantity change")
        void shouldHandleZeroQuantityChange() {
            InventoryItem item = createTestItem("SKU019", "Zero Change Product", 100, 10);
            
            StockUpdateResult result = inventoryService.updateStock(
                item.getId(), 0, StockChangeType.ADDITION
            );
            
            assertTrue(result.isSuccess());
            assertEquals(100, result.getNewQuantity());
        }

        @Test
        @DisplayName("Should handle large quantity additions")
        void shouldHandleLargeQuantityAdditions() {
            InventoryItem item = createTestItem("SKU020", "Large Addition Product", 100, 10);
            
            StockUpdateResult result = inventoryService.updateStock(
                item.getId(), 1000000, StockChangeType.ADDITION
            );
            
            assertTrue(result.isSuccess());
            assertEquals(1000100, result.getNewQuantity());
        }
    }
}
