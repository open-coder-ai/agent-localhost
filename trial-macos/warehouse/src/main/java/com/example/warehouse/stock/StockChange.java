package com.example.warehouse.stock;

public record StockChange(String sku, long before, long after, long reorderLevel) {

    /** True only for the movement that takes the balance under the level. */
    public boolean droppedBelowReorderLevel() {
        return before >= reorderLevel && after < reorderLevel;
    }
}
