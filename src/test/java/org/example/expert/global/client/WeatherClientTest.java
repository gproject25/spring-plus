package org.example.expert.global.client;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withResourceNotFound;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;

import java.io.IOException;

import org.example.expert.global.exception.BusinessException;
import org.example.expert.global.exception.ErrorCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.client.RestClientTest;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.ResponseCreator;

@RestClientTest(WeatherClient.class)
class WeatherClientTest {

	private static final String WEATHER_URL = "https://f-api.github.io/f-api/weather.json";

	@Autowired
	private WeatherClient weatherClient;

	@Autowired
	private MockRestServiceServer server;

	@Test
	@DisplayName("날씨 API가 5xx로 응답하면 WEATHER_API_FAILED 예외가 발생한다")
	void getTodayWeather_serverError() {
		assertWeatherApiFailed(withServerError());
	}

	@Test
	@DisplayName("날씨 API가 4xx로 응답하면 WEATHER_API_FAILED 예외가 발생한다")
	void getTodayWeather_clientError() {
		assertWeatherApiFailed(withResourceNotFound());
	}

	@Test
	@DisplayName("날씨 API에 연결할 수 없으면 WEATHER_API_FAILED 예외가 발생한다")
	void getTodayWeather_connectionFailure() {
		assertWeatherApiFailed(withException(new IOException("연결 실패")));
	}

	private void assertWeatherApiFailed(ResponseCreator response) {
		server.expect(requestTo(WEATHER_URL)).andRespond(response);

		assertThatThrownBy(() -> weatherClient.getTodayWeather())
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(ErrorCode.WEATHER_API_FAILED);
	}
}
