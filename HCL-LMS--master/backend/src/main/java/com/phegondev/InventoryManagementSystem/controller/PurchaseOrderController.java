package com.phegondev.InventoryManagementSystem.controller;

import com.phegondev.InventoryManagementSystem.dto.PurchaseOrderCreateRequest;
import com.phegondev.InventoryManagementSystem.dto.Response;
import com.phegondev.InventoryManagementSystem.service.PurchaseOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Purchase Order APIs
 *
 * This class handles all HTTP requests related to Purchase Orders.
 * It follows Controller → Service architecture.
 *
 * IMPORTANT:
 * - No business logic is written here
 * - All logic is handled in PurchaseOrderService
 */
@RestController
@RequestMapping("/api/purchase-orders") // Base URL for all purchase order APIs
@RequiredArgsConstructor // Lombok: generates constructor for dependency injection
public class PurchaseOrderController {

    // Service layer dependency (injected via constructor)
    private final PurchaseOrderService purchaseOrderService;


    /**
     * API to fetch all purchase orders
     *
     * @param status (optional) - filter orders by status (e.g., PENDING, APPROVED)
     * @return List of purchase orders
     *
     * Example:
     * GET /api/purchase-orders?status=APPROVED
     *
     * Security:
     * Accessible by ADMIN, PROCUREMENT_OFFICER, WAREHOUSE_MANAGER
     */
    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'PROCUREMENT_OFFICER', 'WAREHOUSE_MANAGER')")
    public ResponseEntity<Response> list(@RequestParam(required = false) String status) {
        return ResponseEntity.ok(purchaseOrderService.listPurchaseOrders(status));
    }


    /**
     * API to get summary of purchase orders
     *
     * This can include:
     * - total orders
     * - count by status
     * - other aggregated data
     *
     * Security:
     * Accessible by ADMIN, PROCUREMENT_OFFICER, WAREHOUSE_MANAGER
     */
    @GetMapping("/summary")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'PROCUREMENT_OFFICER', 'WAREHOUSE_MANAGER')")
    public ResponseEntity<Response> summary() {
        return ResponseEntity.ok(purchaseOrderService.summary());
    }


    /**
     * API to fetch a single purchase order by ID
     *
     * @param id - Purchase Order ID
     * @return Purchase order details
     *
     * Security:
     * Accessible by ADMIN, PROCUREMENT_OFFICER, WAREHOUSE_MANAGER
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'PROCUREMENT_OFFICER', 'WAREHOUSE_MANAGER')")
    public ResponseEntity<Response> get(@PathVariable Long id) {
        return ResponseEntity.ok(purchaseOrderService.getPurchaseOrder(id));
    }


    /**
     * API to create a new purchase order
     *
     * @param req - Request body containing purchase order details
     *              (validated using @Valid)
     * @return Created purchase order
     *
     * Security:
     * Only ADMIN and PROCUREMENT_OFFICER can create
     */
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'PROCUREMENT_OFFICER')")
    public ResponseEntity<Response> create(@RequestBody @Valid PurchaseOrderCreateRequest req) {
        return ResponseEntity.ok(purchaseOrderService.createPurchaseOrder(req));
    }


    /**
     * API to approve a purchase order
     *
     * @param id - Purchase Order ID
     *
     * Business Flow (handled in service):
     * - Only pending orders can be approved
     *
     * Security:
     * Only ADMIN can approve orders
     */
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Response> approve(@PathVariable Long id) {
        return ResponseEntity.ok(purchaseOrderService.approvePurchaseOrder(id));
    }


    /**
     * API to mark a purchase order as received
     *
     * @param id - Purchase Order ID
     *
     * Business Flow (handled in service):
     * - Only approved orders can be received
     *
     * Security:
     * Accessible by ADMIN and WAREHOUSE_MANAGER
     */
    @PutMapping("/{id}/receive")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'WAREHOUSE_MANAGER')")
    public ResponseEntity<Response> receive(@PathVariable Long id) {
        return ResponseEntity.ok(purchaseOrderService.receivePurchaseOrder(id));
    }
}
