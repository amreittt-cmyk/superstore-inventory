package com.superstore.inventory.controller;

import com.superstore.inventory.dto.ProductRequest;
import com.superstore.inventory.dto.PurchaseItemRequest;
import com.superstore.inventory.dto.PurchaseRequest;
import com.superstore.inventory.dto.SaleRequest;
import com.superstore.inventory.dto.SupplierRequest;
import com.superstore.inventory.model.PaymentMethod;
import com.superstore.inventory.service.ProductService;
import com.superstore.inventory.service.PurchaseService;
import com.superstore.inventory.service.ReportService;
import com.superstore.inventory.service.SaleService;
import com.superstore.inventory.service.SupplierService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping
public class ViewController {

    private final ReportService reportService;
    private final ProductService productService;
    private final SupplierService supplierService;
    private final SaleService saleService;
    private final PurchaseService purchaseService;
    private final ObjectMapper objectMapper;

    public ViewController(ReportService reportService,
                          ProductService productService,
                          SupplierService supplierService,
                          SaleService saleService,
                          PurchaseService purchaseService,
                          ObjectMapper objectMapper) {
        this.reportService = reportService;
        this.productService = productService;
        this.supplierService = supplierService;
        this.saleService = saleService;
        this.purchaseService = purchaseService;
        this.objectMapper = objectMapper;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("summary", reportService.getDashboardSummary());
        model.addAttribute("lowStockProducts", productService.findLowStockProducts());
        model.addAttribute("urgentRestockProducts", productService.findUrgentRestockProducts());
        model.addAttribute("stockHistory", productService.getRecentStockHistory());
        return "dashboard-real";
    }

    @GetMapping("/products")
    public String products(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("products", productService.findAll(q));
        model.addAttribute("suppliers", supplierService.findAll());
        model.addAttribute("productForm", new ProductRequest("", "", "", "", "", "", BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ZERO, new BigDecimal("5.000"), new BigDecimal("24.000"), "", true, resolveDefaultSupplierId()));
        model.addAttribute("query", q == null ? "" : q);
        return "products-real";
    }

    @PostMapping("/products")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String createProduct(@Valid @ModelAttribute("productForm") ProductRequest request,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("products", productService.findAll(null));
            model.addAttribute("suppliers", supplierService.findAll());
            model.addAttribute("query", "");
            return "products-real";
        }
        productService.create(request);
        redirectAttributes.addFlashAttribute("successMessage", "Product created successfully");
        return "redirect:/products";
    }

    @PostMapping("/products/{id}/delete")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Product deleted successfully");
        return "redirect:/products";
    }

    @GetMapping("/products/{id}/edit")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String editProduct(@PathVariable Long id, Model model) {
        var product = productService.getById(id);
        model.addAttribute("product", product);
        model.addAttribute("suppliers", supplierService.findAll());
        model.addAttribute("productForm", new ProductRequest(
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
            product.getSupplier().getId()
        ));
        return "product-edit-real";
    }

    @PostMapping("/products/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String updateProduct(@PathVariable Long id,
                                @Valid @ModelAttribute("productForm") ProductRequest request,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("product", productService.getById(id));
            model.addAttribute("suppliers", supplierService.findAll());
            return "product-edit-real";
        }
        productService.update(id, request);
        redirectAttributes.addFlashAttribute("successMessage", "Product updated successfully");
        return "redirect:/products";
    }

    @GetMapping("/suppliers")
    public String suppliers(Model model) {
        model.addAttribute("suppliers", supplierService.findAll());
        model.addAttribute("supplierForm", new SupplierRequest("", "", ""));
        return "suppliers";
    }

    @PostMapping("/suppliers")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String createSupplier(@Valid @ModelAttribute("supplierForm") SupplierRequest request,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("suppliers", supplierService.findAll());
            return "suppliers";
        }
        supplierService.create(request);
        redirectAttributes.addFlashAttribute("successMessage", "Supplier created successfully");
        return "redirect:/suppliers";
    }

    @PostMapping("/suppliers/{id}/delete")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String deleteSupplier(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        supplierService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Supplier deleted successfully");
        return "redirect:/suppliers";
    }

    @GetMapping("/suppliers/{id}/edit")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String editSupplier(@PathVariable Long id, Model model) {
        var supplier = supplierService.getById(id);
        model.addAttribute("supplier", supplier);
        model.addAttribute("supplierForm", new SupplierRequest(
            supplier.getName(),
            supplier.getContact(),
            supplier.getAddress()
        ));
        return "supplier-edit";
    }

    @PostMapping("/suppliers/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String updateSupplier(@PathVariable Long id,
                                 @Valid @ModelAttribute("supplierForm") SupplierRequest request,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("supplier", supplierService.getById(id));
            return "supplier-edit";
        }
        supplierService.update(id, request);
        redirectAttributes.addFlashAttribute("successMessage", "Supplier updated successfully");
        return "redirect:/suppliers";
    }

    @GetMapping("/sales")
    public String sales(Model model) {
        model.addAttribute("products", productService.findAll(null));
        model.addAttribute("sales", saleService.findAll());
        model.addAttribute("paymentMethods", PaymentMethod.values());
        model.addAttribute("defaultCashier", "Lane 01");
        return "sales-real";
    }

    @PostMapping("/sales")
    public String createSale(@RequestParam String checkoutPayload,
                             @RequestParam(defaultValue = "false") boolean printReceipt,
                             RedirectAttributes redirectAttributes) {
        try {
            SaleRequest request = objectMapper.readValue(checkoutPayload, SaleRequest.class);
            var sale = saleService.createSale(request);
            redirectAttributes.addFlashAttribute("successMessage", "Checkout completed successfully");
            return printReceipt ? "redirect:/sales/" + sale.getId() + "/receipt?print=true" : "redirect:/sales/" + sale.getId() + "/receipt";
        } catch (Exception ex) {
            throw new RuntimeException("Unable to process checkout payload", ex);
        }
    }

    @GetMapping("/sales/{id}/receipt")
    public String saleReceipt(@PathVariable Long id,
                              @RequestParam(defaultValue = "false") boolean print,
                              Model model) {
        model.addAttribute("sale", saleService.getById(id));
        model.addAttribute("printMode", print);
        return "sale-receipt";
    }

    @GetMapping("/purchases")
    public String purchases(Model model) {
        model.addAttribute("products", productService.findAll(null));
        model.addAttribute("purchases", purchaseService.findAll());
        return "purchases";
    }

    @PostMapping("/purchases")
    public String createPurchase(@RequestParam Long productId,
                                 @RequestParam BigDecimal quantity,
                                 @RequestParam BigDecimal cost,
                                 RedirectAttributes redirectAttributes) {
        purchaseService.createPurchase(new PurchaseRequest(List.of(new PurchaseItemRequest(productId, quantity, cost))));
        redirectAttributes.addFlashAttribute("successMessage", "Purchase recorded successfully");
        return "redirect:/purchases";
    }

    @GetMapping("/reports")
    public String reports(Model model) {
        var today = java.time.LocalDate.now();
        populateReportModel(model, today);
        return "reports-real";
    }

    @GetMapping("/reports/print")
    public String printableReport(@RequestParam(defaultValue = "false") boolean print, Model model) {
        var today = java.time.LocalDate.now();
        populateReportModel(model, today);
        model.addAttribute("printMode", print);
        return "reports-print";
    }

    private Long resolveDefaultSupplierId() {
        return supplierService.findAll().isEmpty() ? 1L : supplierService.findAll().get(0).getId();
    }

    private void populateReportModel(Model model, java.time.LocalDate today) {
        model.addAttribute("reportSummary", reportService.getReportSummary());
        model.addAttribute("inventoryStatus", reportService.getInventoryStatus());
        model.addAttribute("paymentBreakdown", reportService.getPaymentBreakdown(today.withDayOfMonth(1), today));
        model.addAttribute("refundSummary", reportService.getRefundSummary(today.withDayOfMonth(1), today));
        model.addAttribute("cashDrawerSummary", reportService.getCashDrawerSummary(today, null));
        model.addAttribute("reportStartDate", today.withDayOfMonth(1));
        model.addAttribute("reportEndDate", today);
        model.addAttribute("cashDrawerDate", today);
    }
}
