package com.example.warehouse.count;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CountController {

    private final CountService counts;

    public CountController(CountService counts) {
        this.counts = counts;
    }

    @GetMapping("/stock/{sku}/counts")
    public List<CountService.Count> history(@PathVariable String sku) {
        return counts.history(sku);
    }
}
