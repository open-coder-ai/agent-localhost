package com.example.warehouse.writeoff;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WriteOffController {

    public record Request(String writeOffId, long quantity, String reason) {
    }

    private final WriteOffService writeOffs;

    public WriteOffController(WriteOffService writeOffs) {
        this.writeOffs = writeOffs;
    }

    /** 201 for a new write-off, 200 if this number was handled before. */
    @PostMapping("/stock/{sku}/write-offs")
    public ResponseEntity<Map<String, Object>> writeOff(@PathVariable String sku, @RequestBody Request request) {
        if (request.writeOffId() == null || request.writeOffId().isBlank() || request.quantity() <= 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "writeOffId and a quantity above 0 are needed"));
        }
        WriteOffService.Result result = writeOffs.writeOff(sku, request.writeOffId(), request.quantity(),
                request.reason() == null ? "" : request.reason());
        return ResponseEntity.status(result.fresh() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(Map.of("writeOffId", request.writeOffId(), "sku", sku, "quantity", result.left()));
    }
}
