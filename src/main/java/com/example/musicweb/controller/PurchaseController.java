package com.example.musicweb.controller;

import com.example.musicweb.entity.Purchase;
import com.example.musicweb.service.PurchaseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/purchases")
@CrossOrigin(origins = "*")
public class PurchaseController {
    private final PurchaseService purchaseService;
    public PurchaseController(PurchaseService purchaseService){this.purchaseService=purchaseService;}

    @GetMapping
    public ResponseEntity<List<Purchase>> getAll(){
        return ResponseEntity.ok(purchaseService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Purchase> getById(@PathVariable Long id){
        return ResponseEntity.ok(purchaseService.getById(id));
    }

    @PostMapping
    public ResponseEntity<Purchase> create(@RequestBody Purchase purchase){
        return ResponseEntity.ok(purchaseService.create(purchase));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Purchase> update(@PathVariable Long id, @RequestBody Purchase purchase){
        return ResponseEntity.ok(purchaseService.update(id, purchase));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        purchaseService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
