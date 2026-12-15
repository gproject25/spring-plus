package org.example.expert.global.client;

import org.example.expert.global.client.dto.WeatherDto;
import org.example.expert.global.exception.BusinessException;
import org.example.expert.global.exception.ErrorCode;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class WeatherClient {

    private final RestTemplate restTemplate;

    public WeatherClient(RestTemplateBuilder builder) {
        this.restTemplate = builder.build();
    }

    public String getTodayWeather() {
        ResponseEntity<WeatherDto[]> responseEntity = requestWeather();

		if (!HttpStatus.OK.equals(responseEntity.getStatusCode())) {
			log.error("날씨 API 호출 실패. 상태 코드: {}", responseEntity.getStatusCode());
			throw new BusinessException(ErrorCode.WEATHER_API_FAILED);
		}

        WeatherDto[] weatherArray = responseEntity.getBody();
        if (weatherArray == null || weatherArray.length == 0) {
			log.warn("날씨 API 응답이 비어 있습니다. body: {}", weatherArray == null ? "null" : "빈 배열");
			throw new BusinessException(ErrorCode.WEATHER_DATA_EMPTY);
        }

        String today = getCurrentDate();

        for (WeatherDto weatherDto : weatherArray) {
            if (today.equals(weatherDto.getDate())) {
                return weatherDto.getWeather();
            }
        }

		log.warn("오늘({})에 해당하는 날씨 데이터가 없습니다. 응답 데이터 수: {}", today, weatherArray.length);
        throw new BusinessException(ErrorCode.WEATHER_NOT_FOUND_TODAY);
    }

    // 4xx/5xx 응답, 연결 실패 등 RestTemplate 예외를 WEATHER_API_FAILED로 변환
    private ResponseEntity<WeatherDto[]> requestWeather() {
        try {
            return restTemplate.getForEntity(buildWeatherApiUri(), WeatherDto[].class);
        } catch (RestClientException e) {
            log.error("날씨 API 호출 실패", e);
            throw new BusinessException(ErrorCode.WEATHER_API_FAILED);
        }
    }

    private URI buildWeatherApiUri() {
        return UriComponentsBuilder
                .fromUriString("https://f-api.github.io")
                .path("/f-api/weather.json")
                .encode()
                .build()
                .toUri();
    }

    private String getCurrentDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        return LocalDate.now().format(formatter);
    }
}
