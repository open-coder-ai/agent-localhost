package features;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Calls the deployed service, by default in QA. */
public class OrderSteps {

    private static final HttpClient HTTP = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final String URL = Env.get("CHECKOUTS_URL", "http://checkouts.qa.example.test");

    private HttpResponse<String> response;

    @When("order {word} for {string} over {int} cents to {string} comes in")
    public void comesIn(String order, String item, int cents, String address)
            throws IOException, InterruptedException {
        String body = JSON.writeValueAsString(
                Map.of("orderId", order, "item", item, "cents", cents, "address", address));
        response = send(HttpRequest.newBuilder(URI.create(URL + "/orders"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body)));
    }

    @Given("order {word} for {string} over {int} cents to {string} was taken")
    public void wasTaken(String order, String item, int cents, String address)
            throws IOException, InterruptedException {
        comesIn(order, item, cents, address);
        assertEquals(201, response.statusCode(), response.body());
    }

    @When("order {word} is looked up")
    public void lookedUp(String order) throws IOException, InterruptedException {
        response = send(HttpRequest.newBuilder(URI.create(URL + "/orders/" + order)));
    }

    @Then("it is taken with payment {word} and shipment {word}")
    public void taken(String payment, String shipment) throws IOException {
        assertEquals(201, response.statusCode(), response.body());
        JsonNode body = JSON.readTree(response.body());
        assertEquals(payment, body.get("paymentId").asText());
        assertEquals(shipment, body.get("shipmentId").asText());
    }

    @Then("the answer is {int}")
    public void answer(int status) {
        assertEquals(status, response.statusCode(), response.body());
    }

    private static HttpResponse<String> send(HttpRequest.Builder request) throws IOException, InterruptedException {
        return HTTP.send(request.timeout(Duration.ofSeconds(40)).build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }
}
