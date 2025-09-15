package kopo.poly.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import kopo.poly.dto.MapDTO;
import lombok.extern.slf4j.Slf4j;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.Charset;


@Slf4j
public class GeocoderUtil {
    private static String kakaoURL = "https://dapi.kakao.com/v2/local/search/address.json?query=";

    private static String kakaoAPIKEY = "794d82388b1189153849eb3af762f3d6";

    public static MapDTO geocoder(String addr) {

        URL obj;

        MapDTO mapDTO = null;
        try {
            if (addr == null || addr.length() == 0) addr = "서울특별시 강서구 우장산로10길 112";
            log.info("addr : " + addr);
            //인코딩한 String을 넘겨야 원하는 데이터를 받을 수 있다.
            String address = URLEncoder.encode(addr, "UTF-8");

            obj = new URL(kakaoURL + address);
            log.info(obj.toString());

            HttpURLConnection con = (HttpURLConnection) obj.openConnection();

            //get으로 받아오면 된다. 자세한 사항은 카카오개발자센터에 나와있다.
            con.setRequestMethod("GET");
            log.info("kakaoAPIKEY : " + kakaoAPIKEY);
            con.setRequestProperty("Authorization", "KakaoAK " + kakaoAPIKEY);
            con.setRequestProperty("content-type", "application/json");
            con.setDoOutput(true);
            con.setUseCaches(false);
            con.setDefaultUseCaches(false);

            Charset charset = Charset.forName("UTF-8");
            BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream(), charset));

            String inputLine;
            StringBuffer response = new StringBuffer();

            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            String jsonStr = response.toString();
            //response 객체를 출력해보자
            System.out.println("jsonStr : " + jsonStr);

            JSONParser parser = new JSONParser();

            JSONObject jsonObj = (JSONObject) parser.parse(jsonStr);
            JSONArray documents = (JSONArray) jsonObj.get("documents");
            if (documents.size() != 0) {
                JSONObject addressInfo = (JSONObject) documents.get(0);
                JSONObject addressObj = (JSONObject) addressInfo.get("address");
                String x = (String) addressObj.get("x");
                String y = (String) addressObj.get("y");

                log.info(x + ", " + y);

                mapDTO = new MapDTO();
                mapDTO.setX(x);
                mapDTO.setY(y);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return mapDTO;
    }
}
