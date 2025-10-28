import com.almosafer.activators.SearchPollingApiActivator;
import com.almosafer.model.SearchRequest;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
public class SearchPollingTests extends SearchPollingApiActivator {

    @Test
    public void verifySearchPollingResponse() {
        SearchRequest body = asyncSearchApiActivator.buildSearchRequestFutureDates("Dubai");
        Response response = sendGetRequest(asyncSearchApiActivator.sendPostRequest(body).getBody().jsonPath().getString("sId"));
        assertThatStatusCodeEquals(response,200);

        // Asserting partial response value
        assertPartialValue(response , "searchStatus", "COMPLETED");

    }
    @Test
    public void verifySearchPollingResponseNoResults() {
        SearchRequest body = asyncSearchApiActivator.buildSearchRequest("2025-11-01", "2025-11-02", "Kabul");
        Response response = sendGetRequest(asyncSearchApiActivator.sendPostRequest(body).getBody().jsonPath().getString("sId"));
        assertFieldEquals(response, "totalResults", "0");
        //full text assertion
        assertFieldEquals(response, "searchStatus", "COMPLETED_SUCCESSFULLY");
    }

}
