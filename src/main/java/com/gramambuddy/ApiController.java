package com.gramambuddy;

import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.time.LocalDate;
import java.net.URI;
import java.net.http.*;
import java.util.regex.*;

@RestController
@RequestMapping("/api")
@CrossOrigin("*")
public class ApiController {
    private final NoticeRepo notices;
    private final WorkerRepo workers;
    private final ShopRepo shop;

    private static final String API_KEY = "YOUR_API_KEY";
    private List<Map<String, String>> cachedRates = null;
    private LocalDate cachedDate = null;

    public ApiController(NoticeRepo n, WorkerRepo w, ShopRepo s) {
        notices = n; workers = w; shop = s;
    }

    @GetMapping("/notices")
    public List<Notice> getNotices() {
        List<Notice> list = notices.findAll();
        Collections.reverse(list);
        return list;
    }

    @PostMapping("/notices")
    public Notice addNotice(@RequestBody Map<String, String> body) {
        return notices.save(new Notice(body.get("text")));
    }

    @DeleteMapping("/notices/{id}")
    public String deleteNotice(@PathVariable Long id) {
        notices.deleteById(id);
        return "Deleted";
    }

    @GetMapping("/workers")
    public List<Worker> getWorkers() { return workers.findAll(); }

    @PostMapping("/workers")
    public Worker addWorker(@RequestBody Worker w) { return workers.save(w); }

    @GetMapping("/shop")
    public List<ShopItem> getShop() { return shop.findAll(); }

    @PutMapping("/shop/{id}")
    public ShopItem updatePrice(@PathVariable Long id,
                                @RequestBody Map<String, Integer> body) {
        ShopItem item = shop.findById(id).orElseThrow();
        item.price = body.get("price");
        item.updatedDate = LocalDate.now().toString();
        return shop.save(item);
    }

    @GetMapping("/rates")
    public List<Map<String, String>> rates() {
        if (cachedRates != null && LocalDate.now().equals(cachedDate)) {
            return cachedRates;
        }
        try {
            if (API_KEY.equals("YOUR_API_KEY")) throw new Exception("no key");
            String url = "https://api.data.gov.in/resource/9ef84268-d588-465a-a307-a864a43d0070"
                + "?api-key=" + API_KEY
                + "&format=json&limit=20"
                + "&filters%5Bstate%5D=Tamil%20Nadu";
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest req = HttpRequest.newBuilder(URI.create(url)).build();
            String json = client.send(req, HttpResponse.BodyHandlers.ofString()).body();

            Pattern p = Pattern.compile(
                "\"commodity\":\"([^\"]+)\".*?\"market\":\"([^\"]+)\".*?\"modal_price\":\"?([0-9.]+)");
            Matcher m = p.matcher(json);
            List<Map<String, String>> list = new ArrayList<>();
            while (m.find()) {
                list.add(Map.of(
                    "name", m.group(1) + " - " + m.group(2),
                    "price", "Rs." + m.group(3)
                ));
            }
            if (list.isEmpty()) throw new Exception("empty");
            cachedRates = list;
            cachedDate = LocalDate.now();
            return list;
        } catch (Exception e) {
            return List.of(
                Map.of("name", "Nel (Paddy)", "price", "Rs.2,203"),
                Map.of("name", "Verkadalai", "price", "Rs.6,377"),
                Map.of("name", "Milagai", "price", "Rs.8,500"),
                Map.of("name", "Vengayam", "price", "Rs.1,800"),
                Map.of("name", "Thakkali", "price", "Rs.1,200")
            );
        }
    }

    @GetMapping("/buses")
    public List<String> buses() {
        return List.of("06:00","07:30","09:00","11:00","13:00",
                       "15:30","17:30","19:30","21:00");
    }
}