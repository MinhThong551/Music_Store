package com.example.musicweb.service;

import com.example.musicweb.entity.Purchase;
import com.example.musicweb.repository.PurchaseRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class PurchaseService {
    private final PurchaseRepository purchaseRepository;

    public PurchaseService(PurchaseRepository purchaseRepository) {
        this.purchaseRepository = purchaseRepository;
    }

    public List<Purchase> getAll() {
        return purchaseRepository.findAll();
    }

    public Purchase getById(Long id) {
        return purchaseRepository.findById(id).orElseThrow(() -> new RuntimeException("Purchase not found"));
    }

    public Purchase create(Purchase purchase) {
        purchase.setPurchasedAt(Instant.now());
        return purchaseRepository.save(purchase);
    }

    public Purchase update(Long id, Purchase newPurchase) {
        Purchase existing = getById(id);
        existing.setAmount(newPurchase.getAmount());
        existing.setTrack(newPurchase.getTrack());
        existing.setUser(newPurchase.getUser());
        return purchaseRepository.save(existing);
    }

    public void delete(Long id) {
        purchaseRepository.deleteById(id);
    }
}
