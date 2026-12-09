package seed.seedplusbackend.payment.infrastructure.gmpay;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import seed.seedplusbackend.global.error.ApplicationException;
import seed.seedplusbackend.global.error.ErrorCode;
import seed.seedplusbackend.payment.application.port.GmpayPaymentCancellationPort;

@Component
public class RestClientGmpayPaymentCancellationAdapter extends GmpayRestClientSupport
    implements GmpayPaymentCancellationPort {

  public RestClientGmpayPaymentCancellationAdapter(
      @Qualifier("externalRestClientBuilder") RestClient.Builder restClientBuilder,
      GmpayProperties properties) {
    super(restClientBuilder, properties);
  }

  @Override
  public void cancelPayment(String providerOrderNo) {
    validateCredentials();
    try {
      GmpayPaymentCancellationResponse cancellationResponse =
          restClient
              .post()
              .uri(uri("/oapi/p/payment/cancel"))
              .header("devID", properties.devId())
              .header("devToken", properties.devToken())
              .body(new GmpayPaymentCancellationRequest(properties.memberId(), providerOrderNo))
              .retrieve()
              .onStatus(
                  HttpStatusCode::isError,
                  (request, response) ->
                      throwGmpayException(ErrorCode.GMPAY_PAYMENT_CANCEL_FAILED, response))
              .body(GmpayPaymentCancellationResponse.class);
      if (cancellationResponse == null || !cancellationResponse.success()) {
        throw new ApplicationException(
            ErrorCode.GMPAY_PAYMENT_CANCEL_FAILED, "invalid response", null);
      }
    } catch (ApplicationException exception) {
      throw exception;
    } catch (RestClientException exception) {
      throw new ApplicationException(ErrorCode.GMPAY_PAYMENT_CANCEL_FAILED, exception);
    }
  }

  private void validateCredentials() {
    validateRequired(
        ErrorCode.GMPAY_PAYMENT_CANCEL_FAILED,
        properties.memberId(),
        properties.devId(),
        properties.devToken());
  }

  private record GmpayPaymentCancellationRequest(String memberId, String orderNo) {}

  private record GmpayPaymentCancellationResponse(boolean success, String message) {}
}
