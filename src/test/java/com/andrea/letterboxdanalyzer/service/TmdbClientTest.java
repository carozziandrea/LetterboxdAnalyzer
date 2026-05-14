package com.andrea.letterboxdanalyzer.service;

import com.andrea.letterboxdanalyzer.config.TmdbProperties;
import com.andrea.letterboxdanalyzer.model.TmdbMovieDetails;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class TmdbClientTest {

    @Test
    void shouldReturnEmptyWhenTokenIsMissing() {
        TmdbProperties properties = new TmdbProperties();
        properties.setApiReadToken("");
        TmdbClient client = new TmdbClient(properties, RestClient.builder());

        assertThat(client.isConfigured()).isFalse();
        assertThat(client.findMovieDetails("Heat", 1995)).isEmpty();
    }

    @Test
    void shouldSearchAndFetchMovieDetails() {
        TmdbProperties properties = new TmdbProperties();
        properties.setApiReadToken("test-token");
        properties.setBaseUrl("https://example.test/3");

        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        TmdbClient client = new TmdbClient(
                properties,
                builder
                        .baseUrl(properties.getBaseUrl())
                        .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                        .build()
        );

        server.expect(requestTo("https://example.test/3/search/movie?query=Heat&language=en-US&year=1995"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer test-token"))
                .andRespond(withSuccess("""
                        {
                          "results": [
                            {
                              "id": 949,
                              "title": "Heat",
                              "release_date": "1995-12-15"
                            }
                          ]
                        }
                        """, MediaType.APPLICATION_JSON));

        server.expect(requestTo("https://example.test/3/movie/949?append_to_response=credits&language=en-US"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer test-token"))
                .andRespond(withSuccess("""
                        {
                          "runtime": 170,
                          "genres": [
                            { "name": "Crime" },
                            { "name": "Drama" }
                          ],
                          "credits": {
                            "crew": [
                              { "job": "Director", "name": "Michael Mann" }
                            ]
                          }
                        }
                        """, MediaType.APPLICATION_JSON));

        Optional<TmdbMovieDetails> details = client.findMovieDetails("Heat", 1995);

        assertThat(details).isPresent();
        assertThat(details.get().getRuntimeMinutes()).isEqualTo(170);
        assertThat(details.get().getGenres()).containsExactly("Crime", "Drama");
        assertThat(details.get().getDirector()).isEqualTo("Michael Mann");
        server.verify();
    }
}
