package com.example.canteen_backend.service;

import com.example.canteen_backend.entity.MenuItem;
import com.example.canteen_backend.repository.MenuItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MenuService {

    private final MenuItemRepository repository;

    public java.util.Map<String, Object> getAllMenuItems(Boolean available, String category, String search, int page, int limit) {
        List<MenuItem> items = repository.findAll();
        List<MenuItem> filtered = items.stream()
                .filter(item -> !Boolean.TRUE.equals(item.getArchived()))
                .filter(item -> available == null || item.getAvailable() == available)
                .filter(item -> category == null || category.equals("All") || category.equalsIgnoreCase(item.getCategory()))
                .filter(item -> search == null || search.isEmpty() || item.getName().toLowerCase().contains(search.toLowerCase()))
                .collect(java.util.stream.Collectors.toList());
                
        int totalItems = filtered.size();
        int totalPages = (int) Math.ceil((double) totalItems / limit);
        int startIndex = (page - 1) * limit;
        int endIndex = Math.min(startIndex + limit, totalItems);

        List<MenuItem> pageItems = startIndex < totalItems ? filtered.subList(startIndex, endIndex) : new java.util.ArrayList<>();

        return java.util.Map.of(
            "data", pageItems,
            "page", page,
            "totalPages", totalPages,
            "totalItems", totalItems
        );
    }

    public Optional<MenuItem> getMenuItemById(Integer id) {
        return repository.findById(id).filter(item -> !Boolean.TRUE.equals(item.getArchived()));
    }

    public MenuItem createMenuItem(MenuItem item) {
        item.setArchived(false);
        return repository.save(item);
    }

    public MenuItem updateMenuItem(Integer id, MenuItem updatedItem) {
        return repository.findById(id)
                .filter(item -> !Boolean.TRUE.equals(item.getArchived()))
                .map(existingItem -> {
            if (updatedItem.getName() != null) existingItem.setName(updatedItem.getName());
            if (updatedItem.getDescription() != null) existingItem.setDescription(updatedItem.getDescription());
            if (updatedItem.getPrice() != null) existingItem.setPrice(updatedItem.getPrice());
            if (updatedItem.getCategory() != null) existingItem.setCategory(updatedItem.getCategory());
            if (updatedItem.getImage() != null) existingItem.setImage(updatedItem.getImage());
            if (updatedItem.getAvailable() != null) existingItem.setAvailable(updatedItem.getAvailable());
            return repository.save(existingItem);
        }).orElseThrow(() -> new RuntimeException("Menu item not found"));
    }

    public void deleteMenuItem(Integer id) {
        repository.findById(id).ifPresent(item -> {
            item.setArchived(true);
            repository.save(item);
        });
    }
}
