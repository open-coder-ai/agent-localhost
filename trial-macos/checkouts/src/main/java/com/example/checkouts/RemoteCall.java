package com.example.checkouts;

import java.time.Duration;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/** Calls to other systems: a time limit, and three attempts if the system can't answer right now. */
final class RemoteCall {

    private static final Logger LOG = LoggerFactory.getLogger(RemoteCall.class);
    private static final int ATTEMPTS = 3;
    private static final long LONGEST_PAUSE_SECONDS = 10;

    private RemoteCall() {
    }

    static RestClient client(String url, Duration timeout) {
        SimpleClientHttpRequestFactory requests = new SimpleClientHttpRequestFactory();
        requests.setConnectTimeout(Duration.ofSeconds(2));
        requests.setReadTimeout(timeout);
        return RestClient.builder().baseUrl(url).requestFactory(requests).build();
    }

    static <T> T ask(String system, Supplier<T> call) {
        for (int attempt = 1; ; attempt++) {
            try {
                return call.get();
            } catch (RestClientException e) {
                if (e instanceof RestClientResponseException answer && isFinal(answer.getStatusCode().value())) {
                    throw new Refused(answer.getStatusCode().value(), system + " refuses");
                }
                LOG.warn("{}, attempt {}: {}", system, attempt, e.getMessage());
                if (attempt == ATTEMPTS || tooLate(e)) {
                    throw new Unavailable(system + " doesn't answer", e);
                }
                pause(e);
            }
        }
    }

    /** Nobody knows whether the work was done: asking again could do it twice. */
    private static boolean tooLate(Throwable e) {
        for (Throwable cause = e; cause != null; cause = cause.getCause()) {
            if (cause instanceof java.net.SocketTimeoutException) {
                return true;
            }
        }
        return false;
    }

    private static boolean isFinal(int status) {
        return status >= 400 && status < 500 && status != 429;
    }

    /** As long as the other system asks for, otherwise one second. */
    private static void pause(RestClientException e) {
        long seconds = 1;
        if (e instanceof RestClientResponseException answer && answer.getResponseHeaders() != null) {
            String wanted = answer.getResponseHeaders().getFirst("Retry-After");
            if (wanted != null && wanted.matches("\\d{1,4}")) {
                seconds = Math.min(Long.parseLong(wanted), LONGEST_PAUSE_SECONDS);
            }
        }
        try {
            Thread.sleep(Duration.ofSeconds(seconds).toMillis());
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new Unavailable("stopped while waiting", interrupted);
        }
    }
}
