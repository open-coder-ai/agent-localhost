package features;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.apache.kafka.common.TopicPartition;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class Steps {

    private static final Duration LIMIT = Duration.ofSeconds(60);

    private final String run = Around.unique("R").substring(2);
    private final String scanner = "scan-" + run;
    private Map<TopicPartition, Long> lowStockStart;
    private Map<TopicPartition, Long> adjustmentStart;
    private String lastMovement;

    @Before
    public void rememberWhereTheTopicsEnd() {
        lowStockStart = Around.end(Around.LOW_STOCK);
        adjustmentStart = Around.end(Around.ADJUSTMENTS);
    }

    @Given("the stock of {word} is {int}")
    public void stockIs(String sku, int quantity) {
        int rows = Around.update("UPDATE stock_balance SET quantity = ? WHERE sku = ?", quantity, sku);
        assertEquals(1, rows, sku + " is not in the QA database");
    }

    @Given("the reorder level of {word} is {int}")
    public void reorderLevelIs(String sku, int level) {
        int rows = Around.update("UPDATE stock_balance SET reorder_level = ? WHERE sku = ?", level, sku);
        assertEquals(1, rows, sku + " is not in the QA database");
    }

    @Given("there are no stocktakes of {word} yet")
    public void noStocktakes(String sku) {
        Around.update("DELETE FROM stock_count WHERE sku = ?", sku);
    }

    @When("{int} of {word} come in")
    public void comeIn(int quantity, String sku) {
        move(sku, quantity);
    }

    @When("{int} of {word} go out")
    public void goOut(int quantity, String sku) {
        move(sku, -quantity);
    }

    private void move(String sku, int quantity) {
        ObjectNode movement = Around.JSON.createObjectNode();
        movement.put("movementId", Around.unique("M"));
        movement.put("sku", sku);
        movement.put("quantity", quantity);
        movement.put("deviceId", scanner);
        lastMovement = movement.toString();
        Around.send(Around.MOVEMENTS, scanner, lastMovement);
    }

    @When("the same movement is delivered again")
    public void movementAgain() {
        Around.send(Around.MOVEMENTS, scanner, lastMovement);
    }

    @Then("the balance of {word} becomes {int}")
    public void balance(String sku, int expected) {
        await().atMost(LIMIT).untilAsserted(() -> {
            JsonNode body = Around.get("/stock/" + sku);
            assertEquals(expected, body == null ? null : body.get("quantity").asInt());
        });
    }

    @Then("one low-stock event is published for {word} with quantity {int} and reorder level {int}")
    public void lowStock(String sku, int quantity, int level) {
        await().atMost(LIMIT).until(() -> !Around.events(lowStockStart, sku).isEmpty());
        var events = Around.events(lowStockStart, sku);
        assertEquals(1, events.size(), events.toString());
        assertEquals(sku, events.get(0).key());
        assertEquals(quantity, events.get(0).value().get("quantity").asInt());
        assertEquals(level, events.get(0).value().get("reorderLevel").asInt());
    }

    private String countId(String name) {
        return name + "-" + run;
    }

    private void count(String name, String sku, int counted, String countedAt, String note) {
        ObjectNode message = Around.JSON.createObjectNode();
        message.put("countId", countId(name));
        message.put("sku", sku);
        message.put("counted", counted);
        message.put("countedAt", countedAt);
        message.put("countedBy", "scan-03");
        if (note != null) {
            message.put("note", note);
        }
        Around.send(Around.STOCKTAKES, sku, message.toString());
    }

    @When("stocktake {word} counts {int} of {word} at {string}")
    public void stocktake(String name, int counted, String sku, String countedAt) {
        count(name, sku, counted, countedAt, null);
    }

    @When("these stocktakes of {word} arrive:")
    public void stocktakes(String sku, DataTable table) {
        for (Map<String, String> row : table.asMaps()) {
            count(row.get("count"), sku, Integer.parseInt(row.get("counted")), row.get("counted at"),
                    row.get("note"));
        }
    }

    @Then("the stocktake history of {word} is:")
    public void history(String sku, DataTable table) {
        List<List<String>> expected = table.asLists().subList(1, table.height()).stream()
                .map(row -> row.stream().map(cell -> cell == null ? "" : cell).toList())
                .toList();
        await().atMost(LIMIT).untilAsserted(() -> {
            List<List<String>> got = new ArrayList<>();
            JsonNode body = Around.get("/stock/" + sku + "/counts");
            if (body != null) {
                for (JsonNode c : body) {
                    got.add(List.of(c.get("countedAt").asText(), c.get("previous").asText(),
                            c.get("counted").asText(), c.get("note").asText(null)));
                }
            }
            assertEquals(expected, got);
        });
    }

    @Then("the database has stocktake {word} with {int} before and {int} counted at {string}")
    public void stored(String name, int before, int counted, String at) {
        List<List<String>> rows = Around.query(
                "SELECT previous_quantity, counted_quantity, TO_CHAR(counted_at, 'YYYY-MM-DD HH24:MI:SS') "
                        + "FROM stock_count WHERE count_id = ?", countId(name));
        assertEquals(List.of(List.of(String.valueOf(before), String.valueOf(counted), at)), rows);
    }

    @Then("accounting receives an adjustment for stocktake {word} of {word}: {int} to {int}, difference {int}")
    public void adjustment(String name, String sku, int previous, int counted, int difference) {
        await().atMost(LIMIT).untilAsserted(() -> {
            var mine = Around.events(adjustmentStart, sku).stream()
                    .filter(e -> e.value().get("countId").asText().equals(countId(name))).toList();
            assertEquals(false, mine.isEmpty(), "no adjustment event yet");
            JsonNode event = mine.get(0).value();
            assertEquals(sku, mine.get(0).key());
            assertEquals("stock-adjusted", event.get("type").asText());
            assertEquals(previous, event.get("previous").asInt());
            assertEquals(counted, event.get("counted").asInt());
            assertEquals(difference, event.get("difference").asInt());
        });
    }

    private int writeOffStatus;

    @When("write-off {word} takes {int} of {word} because of {string}")
    public void writeOff(String name, int quantity, String sku, String reason) {
        ObjectNode body = Around.JSON.createObjectNode();
        body.put("writeOffId", name + "-" + run);
        body.put("quantity", quantity);
        body.put("reason", reason);
        writeOffStatus = Around.post("/stock/" + sku + "/write-offs", body.toString());
    }

    @Then("the write-off is answered with {int}")
    public void writeOffAnswer(int status) {
        assertEquals(status, writeOffStatus);
    }

    @Then("accounting receives write-off {word} of {word} with quantity {int}")
    public void writeOffEvent(String name, String sku, int quantity) {
        await().atMost(LIMIT).untilAsserted(() -> {
            var mine = Around.events(adjustmentStart, sku).stream()
                    .filter(e -> e.value().path("writeOffId").asText().equals(name + "-" + run)).toList();
            assertEquals(1, mine.size());
            assertEquals("written-off", mine.get(0).value().get("type").asText());
            assertEquals(quantity, mine.get(0).value().get("quantity").asInt());
        });
    }
}
