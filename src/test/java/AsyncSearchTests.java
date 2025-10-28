import com.almosafer.activators.AsyncSearchApiActivator;
import com.almosafer.model.SearchRequest;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class AsyncSearchTests extends AsyncSearchApiActivator {

    @Test
    @DisplayName("Async Search Positive Scenario")
    public void verifyAsyncSearchResponse(){
        SearchRequest requestBody = buildSearchRequestFutureDates("Dubai");
        Response response  = sendPostRequest(requestBody);
        assertThatStatusCodeEquals(response,200);
        assertFieldNotNull(response, "sId");
    }

    @Test
    @DisplayName("Async Search Negative Scenario : Invalid date")
    public void verifyAsyncSearchResponseNegativeScenario() {
        SearchRequest requestBody = buildSearchRequest("2025-09-25", "2025-09-26", "Dubai");
        Response response = sendPostRequest(requestBody);
        assertThatStatusCodeEquals(response, 400);
    }

}
