package steps;

import io.cucumber.java.ru.*;
import org.junit.jupiter.api.Assertions;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class CurrentCityApiSteps {

    private int statusCode;
    private String responseBody;

    @Когда("отправляю GET-запрос на {string} с моими куками")
    public void sendGetRequestWithMyCookies(String url) throws Exception {
        HttpClient client = HttpClient.newHttpClient();

        String cookies = "__ddg1_=42SHoOw2gvWTnKhxwd10; lktype=lkp; flocktory-uuid=0ae19647-6c7e-454a-b4d7-4e037c38e877-3; unauthorizedId=i2b824zi73f8b6c90a4049f28ec920f466b0d8c6; popmechanic_sbjs_migrations=popmechanic_1418474375998%3D1%7C%7C%7C1471519752600%3D1%7C%7C%7C1471519752605%3D1; _ct=1500000000765806927; _ct_client_global_id=9da91c2b-b870-5223-bae5-d75e5dc3b356; _ga=GA1.1.271506333.1771398480; _ym_uid=1771398480505392170; _ym_d=1771398480; uxs_uid=8ef06ec0-0c98-11f1-92db-65fca84155f2; WARNINGS[cookie]=cookie; session-cookie=1896438fa0073f947805695fbeb261f5868927ee2c3d3ac3f55bbef2fde7d865b470605199e13eb65546ec3be3938e44; IS_USER_INSTALL=1; INVITRO_LKP_COUNTRY_CODE=RU; INVITRO_RU_REGION=217; INVITRO_REGION_CODE=moscow; INVITRO_CITY_LK_GUID=f1c3c4f0-3426-4cda-8449-e5d326e02f97; INVITRO_CITY=%D0%9C%D0%BE%D1%81%D0%BA%D0%B2%D0%B0; __ddg9_=193.8.167.2; csrf-token-name=csrftoken; cted=modId%3Dqx4qnn1u%3Bclient_id%3D271506333.1771398480%3Bya_client_id%3D1771398480505392170; _ct_site_id=38931; _ym_isad=1; INVITRO_LOCALE=ru; BITRIX_CONVERSION_CONTEXT_s1=%7B%22ID%22%3A1%2C%22EXPIRE%22%3A1771793940%2C%22UNIQUE%22%3A%5B%22conversion_visit_day%22%5D%7D; _ct_ids=qx4qnn1u%3A38931%3A1209754864; _ct_session_id=1209754864; INVITRO_CART=%7B%22currency%22%3A%22RUB%22%2C%22cityId%22%3A%22f1c3c4f0-3426-4cda-8449-e5d326e02f97%22%2C%22products%22%3A%5B%7B%22article%22%3A%2217%22%2C%22price%22%3A%221015%22%7D%2C%7B%22article%22%3A%22VEN%22%2C%22price%22%3A%22310%22%7D%5D%7D; x-envoy-cluster=site1; INVITROABTEST=A; booking_gtm_2=vrachi; mindboxDeviceUUID=f2ce0e14-4663-463d-bae9-6bfd5c816a51; directCrm-session=%7B%22deviceGuid%22%3A%22f2ce0e14-4663-463d-bae9-6bfd5c816a51%22%7D; _ga_T79M031R2Q=GS2.1.s1771755877$o10$g1$t1771757954$j57$l0$h0; _ga_4LQENYMEJY=GS2.1.s1771755877$o9$g1$t1771759034$j60$l0$h0; INVITRO_ACCESS_TYPE=PATIENTS; csrf-token-value=18968e511f1f5d706ba0e142dfc9e9232da8f93dce79ce504b1d443e4ada2050b555da6991a3ec97; PHPSESSID=ZNTJRNi0ygIYe3YEh6M3CPEt3yDJXHDK; __ddg8_=qTNTJgwuhvbMlbxZ; __ddg10_=1771762293";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36")
                .header("Accept", "application/json, text/plain, */*")
                .header("Referer", "https://www.invitro.ru/")
                .header("Cookie", cookies)
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        statusCode = response.statusCode();
        responseBody = response.body();

        System.out.println("Запрос: " + url);
        System.out.println("Статус: " + statusCode);
        System.out.println("Тело ответа: " + responseBody);
    }

    @Тогда("статус-код ответа равен {int}")
    public void checkStatusCode(int expected) {
        Assertions.assertEquals(expected, statusCode,
                "Ожидался статус " + expected + ", получен " + statusCode);
    }

    @Тогда("тело ответа содержит {string}")
    public void checkResponseContains(String expectedSubstring) {
        Assertions.assertTrue(responseBody.contains(expectedSubstring),
                "Ожидалось, что тело ответа содержит '" + expectedSubstring + "',\n" +
                        "но получено:\n" + responseBody);
    }
}