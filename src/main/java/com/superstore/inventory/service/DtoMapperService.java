package com.superstore.inventory.service;

import com.superstore.inventory.dto.ProductResponse;
import com.superstore.inventory.dto.PurchaseLineResponse;
import com.superstore.inventory.dto.PurchaseResponse;
import com.superstore.inventory.dto.ReturnLineResponse;
import com.superstore.inventory.dto.ReturnResponse;
import com.superstore.inventory.dto.SaleLineResponse;
import com.superstore.inventory.dto.SaleResponse;
import com.superstore.inventory.dto.StockHistoryResponse;
import com.superstore.inventory.dto.SupplierResponse;
import com.superstore.inventory.dto.CustomerResponse;
import com.superstore.inventory.dto.SuspendedCartResponse;
import com.superstore.inventory.model.Customer;
import com.superstore.inventory.model.Product;
import com.superstore.inventory.model.Purchase;
import com.superstore.inventory.model.PurchaseItem;
import com.superstore.inventory.model.ReturnItem;
import com.superstore.inventory.model.ReturnTransaction;
import com.superstore.inventory.model.Sale;
import com.superstore.inventory.model.SaleItem;
import com.superstore.inventory.model.StockHistory;
import com.superstore.inventory.model.SuspendedCart;
import com.superstore.inventory.model.Supplier;
import org.springframework.stereotype.Service;

@Service
public class DtoMapperService {

    public ProductResponse toProductResponse(Product product) {
        return new ProductResponse(
            product.getId(),
            product.getName(),
            product.getSku(),
            product.getBrand(),
            product.getCategory(),
            product.getUnit(),
            product.getAisle(),
            product.getPrice(),
            product.getCostPrice(),
            product.getQuantity(),
            product.getLowStockThreshold(),
            product.getReorderQuantity(),
            product.getBarcode(),
            product.getActive(),
            product.getSupplier().getId(),
            product.getSupplier().getName()
        );
    }

    public SupplierResponse toSupplierResponse(Supplier supplier) {
        return new SupplierResponse(
            supplier.getId(),
            supplier.getName(),
            supplier.getContact(),
            supplier.getAddress()
        );
    }

    public CustomerResponse toCustomerResponse(Customer customer) {
        return new CustomerResponse(
            customer.getId(),
            customer.getCustomerCode(),
            customer.getName(),
            customer.getPhone(),
            customer.getEmail(),
            customer.getLoyaltyPoints(),
            customer.getActive()
        );
    }

    public SuspendedCartResponse toSuspendedCartResponse(SuspendedCart cart) {
        return new SuspendedCartResponse(
            cart.getId(),
            cart.getCartCode(),
            cart.getCustomerName(),
            cart.getCashierName(),
            cart.getPayloadJson(),
            cart.getEstimatedTotal(),
            cart.getCreatedAt(),
            cart.getResumed()
        );
    }

    public SaleResponse toSaleResponse(Sale sale) {
        return new SaleResponse(
            sale.getId(),
            sale.getInvoiceNumber(),
            sale.getSaleDate(),
            sale.getCustomerName(),
            sale.getCashierName(),
            sale.getSubtotalAmount(),
            sale.getTaxAmount(),
            sale.getDiscountAmount(),
            sale.getTotalAmount(),
            sale.getAmountTendered(),
            sale.getChangeDue(),
            sale.getPaymentMethod(),
            sale.getPaymentStatus(),
            sale.getPaymentReference(),
            sale.getTerminalLabel(),
            sale.getScaleConnected(),
            sale.getScaleMode(),
            sale.getNotes(),
            sale.getItems().stream().map(this::toSaleLineResponse).toList()
        );
    }

    public PurchaseResponse toPurchaseResponse(Purchase purchase) {
        return new PurchaseResponse(
            purchase.getId(),
            purchase.getPurchaseDate(),
            purchase.getTotalAmount(),
            purchase.getItems().stream().map(this::toPurchaseLineResponse).toList()
        );
    }

    public StockHistoryResponse toStockHistoryResponse(StockHistory history) {
        return new StockHistoryResponse(
            history.getId(),
            history.getProduct().getId(),
            history.getProduct().getName(),
            history.getChangeType(),
            history.getQuantityChanged(),
            history.getQuantityAfterChange(),
            history.getReferenceNote(),
            history.getCreatedAt()
        );
    }

    public ReturnResponse toReturnResponse(ReturnTransaction transaction) {
        return new ReturnResponse(
            transaction.getId(),
            transaction.getOriginalSale().getId(),
            transaction.getOriginalSale().getInvoiceNumber(),
            transaction.getProcessedAt(),
            transaction.getCashierName(),
            transaction.getCustomerName(),
            transaction.getReason(),
            transaction.getRefundMethod(),
            transaction.getRefundTotal(),
            transaction.getItems().stream().map(this::toReturnLineResponse).toList()
        );
    }

    private SaleLineResponse toSaleLineResponse(SaleItem item) {
        return new SaleLineResponse(
            item.getId(),
            item.getProduct().getId(),
            item.getProduct().getName(),
            item.getQuantity(),
            item.getPrice(),
            item.getWeighedItem(),
            item.getMeasurementSource(),
            item.getLineTotal()
        );
    }

    private PurchaseLineResponse toPurchaseLineResponse(PurchaseItem item) {
        return new PurchaseLineResponse(
            item.getProduct().getId(),
            item.getProduct().getName(),
            item.getQuantity(),
            item.getCost()
        );
    }

    private ReturnLineResponse toReturnLineResponse(ReturnItem item) {
        return new ReturnLineResponse(
            item.getSaleItem().getId(),
            item.getSaleItem().getProduct().getName(),
            item.getQuantityReturned(),
            item.getRefundAmount()
        );
    }
}
