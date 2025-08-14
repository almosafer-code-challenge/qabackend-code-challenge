import com.almosafer.activators.SearchPollingApiActivator;
import com.almosafer.model.SearchRequest;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

public class SearchPollingTests extends SearchPollingApiActivator {

    @Test
    public void verifySearchPollingResponse() {
        SearchRequest body = asyncSearchApiActivator.buildSearchRequest("2025-09-25", "2025-09-26", "Dubai");
        Response response = sendGetRequest(asyncSearchApiActivator.sendPostRequest(body).getBody().jsonPath().getString("sId"));
        assertThatStatusCodeEquals(response,200);
    }

}
