package com.gramambuddy;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@SpringBootApplication
public class GramamBuddyApplication {
    public static void main(String[] args) {
        SpringApplication.run(GramamBuddyApplication.class, args);
    }
}

@RestController
@RequestMapping("/api")
class ApiController {

    @Value("${admin.pin:1234}")
    private String adminPin;

    private final AtomicLong ids = new AtomicLong(100);

    private final List<Map<String, Object>> notices = new CopyOnWriteArrayList<>(List.of(
        item("id", 1L, "text", "Gramam Buddy ku varaverkirom - Kalanivasal")
    ));
    private final List<Map<String, Object>> workers = new CopyOnWriteArrayList<>();
    private final List<Map<String, Object>> hospitals = new CopyOnWriteArrayList<>(List.of(
        item("id", 1L, "name", "Peravurani Government Hospital", "time", "24 hours emergency", "phone", "")
    ));
    private final List<Map<String, Object>> powercuts = new CopyOnWriteArrayList<>();
    private final List<Map<String, Object>> shop = new CopyOnWriteArrayList<>(List.of(
        item("id", 1L, "name", "Arisi 1kg", "price", 60, "updatedDate", LocalDate.now().toString()),
        item("id", 2L, "name", "Sakkarai 1kg", "price", 45, "updatedDate", LocalDate.now().toString()),
        item("id", 3L, "name", "Paal 500ml", "price", 25, "updatedDate", LocalDate.now().toString())
    ));
    private Map<String, Object> fuel = item("petrol", 108.85, "diesel", 100.68);

    private static Map<String, Object> item(Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) m.put((String) kv[i], kv[i + 1]);
        return m;
    }

    private void checkAdmin(String pin) {
        if (pin == null || !pin.equals(adminPin))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Admin PIN thappu");
    }

    @PostMapping("/admin/verify")
    public Map<String, String> verify(@RequestBody Map<String, String> body) {
        checkAdmin(body.get("pin"));
        return Map.of("status", "ok");
    }

    @GetMapping("/notices") public List<?> notices() { return notices; }

    @PostMapping("/notices")
    public Map<?, ?> addNotice(@RequestHeader(value = "X-Admin-Pin", required = false) String pin,
                               @RequestBody Map<String, String> body) {
        checkAdmin(pin);
        var n = item("id", ids.incrementAndGet(), "text", body.getOrDefault("text", ""));
        notices.add(0, n); return n;
    }

    @DeleteMapping("/notices/{id}")
    public void delNotice(@RequestHeader(value = "X-Admin-Pin", required = false) String pin,
                          @PathVariable long id) {
        checkAdmin(pin);
        notices.removeIf(x -> ((Number) x.get("id")).longValue() == id);
    }

    @GetMapping("/buses")
    public List<String> buses() {
        // Inga un oor bus time maathiko
        return List.of("Kalanivasal -> Peravurani : time add pannunga",
                       "Peravurani -> Pattukkottai : time add pannunga");
    }

    @GetMapping("/rates")
    public List<?> rates() {
        // Ippo sample, apram real Agmarknet connect pannalam
        return List.of(
            item("name", "Onion", "price", "Rs.3000"),
            item("name", "Coconut", "price", "Rs.1200"),
            item("name", "Groundnut", "price", "Rs.6500")
        );
    }

    @GetMapping("/workers") public List<?> workers() { return workers; }

    @PostMapping("/workers")
    public Map<?, ?> addWorker(@RequestHeader(value = "X-Admin-Pin", required = false) String pin,
                               @RequestBody Map<String, String> body) {
        checkAdmin(pin);
        var w = item("id", ids.incrementAndGet(), "name", body.get("name"),
                     "work", body.get("work"), "phone", body.get("phone"));
        workers.add(w); return w;
    }

    @GetMapping("/shop") public List<?> shop() { return shop; }

    @PutMapping("/shop/{id}")
    public Map<?, ?> editShop(@RequestHeader(value = "X-Admin-Pin", required = false) String pin,
                              @PathVariable long id, @RequestBody Map<String, Object> body) {
        checkAdmin(pin);
        for (var s : shop) if (((Number) s.get("id")).longValue() == id) {
            s.put("price", body.get("price"));
            s.put("updatedDate", LocalDate.now().toString());
            return s;
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    @GetMapping("/hospitals") public List<?> hospitals() { return hospitals; }

    @PostMapping("/hospitals")
    public Map<?, ?> addHospital(@RequestHeader(value = "X-Admin-Pin", required = false) String pin,
                                 @RequestBody Map<String, String> body) {
        checkAdmin(pin);
        var h = item("id", ids.incrementAndGet(), "name", body.get("name"),
                     "time", body.get("time"), "phone", body.get("phone"));
        hospitals.add(h); return h;
    }

    @GetMapping("/powercuts") public List<?> powercuts() { return powercuts; }

    @PostMapping("/powercuts")
    public Map<?, ?> addPowercut(@RequestHeader(value = "X-Admin-Pin", required = false) String pin,
                                 @RequestBody Map<String, String> body) {
        checkAdmin(pin);
        var p = item("id", ids.incrementAndGet(), "text", body.getOrDefault("text", ""));
        powercuts.add(0, p); return p;
    }

    @DeleteMapping("/powercuts/{id}")
    public void delPowercut(@RequestHeader(value = "X-Admin-Pin", required = false) String pin,
                            @PathVariable long id) {
        checkAdmin(pin);
        powercuts.removeIf(x -> ((Number) x.get("id")).longValue() == id);
    }

    @GetMapping("/fuel") public Map<?, ?> fuel() { return fuel; }

    @PutMapping("/fuel")
    public Map<?, ?> saveFuel(@RequestHeader(value = "X-Admin-Pin", required = false) String pin,
                              @RequestBody Map<String, Object> body) {
        checkAdmin(pin);
        fuel = item("petrol", body.get("petrol"), "diesel", body.get("diesel"));
        return fuel;
    }
}
