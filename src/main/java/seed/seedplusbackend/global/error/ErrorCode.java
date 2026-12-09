package seed.seedplusbackend.global.error;

import lombok.Getter;
import lombok.ToString;
import org.springframework.http.HttpStatus;

@Getter
@ToString
public enum ErrorCode {

  // 1000: Success
  SUCCESS(HttpStatus.OK, 1000, "정상적인 요청입니다."),
  CREATED(HttpStatus.CREATED, 1001, "정상적으로 생성되었습니다."),

  // 2000: Common
  INVALID_REQUEST(HttpStatus.BAD_REQUEST, 2000, "잘못된 요청입니다."),
  INVALID_PARAMETER(HttpStatus.BAD_REQUEST, 2001, "잘못된 파라미터입니다."),
  INVALID_SIZE(HttpStatus.BAD_REQUEST, 2002, "size 파라미터가 올바르지 않습니다."),
  INVALID_SORT(HttpStatus.BAD_REQUEST, 2003, "sort 파라미터가 올바르지 않습니다."),
  INVALID_LAST_ID(HttpStatus.BAD_REQUEST, 2004, "lastId 파라미터가 올바르지 않습니다."),
  INVALID_LAST_PRICE(HttpStatus.BAD_REQUEST, 2005, "lastPrice 파라미터가 올바르지 않습니다."),
  INVALID_LAST_ORDER_COUNT(HttpStatus.BAD_REQUEST, 2006, "lastOrderCount 파라미터가 올바르지 않습니다."),
  INVALID_LAST_SELLING_STATUS(HttpStatus.BAD_REQUEST, 2007, "lastSellingStatus 파라미터가 올바르지 않습니다."),
  MISSING_REQUIRED_PARAMETER(HttpStatus.BAD_REQUEST, 2008, "필수 요청 파라미터가 누락되었습니다."),
  MISSING_REQUIRED_HEADER(HttpStatus.BAD_REQUEST, 2009, "필수 요청 헤더가 누락되었습니다."),
  METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, 2010, "지원하지 않는 HTTP 메서드입니다."),
  UNSUPPORTED_MEDIA_TYPE(HttpStatus.UNSUPPORTED_MEDIA_TYPE, 2011, "지원하지 않는 미디어 타입입니다."),
  RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, 2012, "요청한 리소스를 찾을 수 없습니다."),
  DATA_INTEGRITY_VIOLATION(HttpStatus.CONFLICT, 2013, "데이터 무결성 제약 조건을 위반했습니다."),
  UNAUTHORIZED(HttpStatus.UNAUTHORIZED, 2100, "인증이 필요합니다."),
  FORBIDDEN(HttpStatus.FORBIDDEN, 2200, "접근 권한이 없습니다."),
  INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, 2900, "서버 내부 오류가 발생했습니다."),

  // 3000: Auth
  INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, 3000, "로그인 ID 또는 비밀번호가 올바르지 않습니다."),
  EXPIRED_TOKEN(HttpStatus.UNAUTHORIZED, 3001, "토큰이 만료되었습니다."),
  INVALID_TOKEN(HttpStatus.UNAUTHORIZED, 3002, "유효하지 않은 토큰입니다."),
  EXPIRED_REFRESH_TOKEN(HttpStatus.UNAUTHORIZED, 3003, "리프레시 토큰이 만료되었습니다."),
  MAIL_SEND_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, 3004, "메일 발송에 실패했습니다."),

  // 4000: User
  NOT_FOUND_USER(HttpStatus.NOT_FOUND, 4000, "사용자를 찾을 수 없습니다."),
  DUPLICATE_EMAIL(HttpStatus.CONFLICT, 4001, "이미 사용 중인 이메일입니다."),
  INVALID_USER_STATUS(HttpStatus.BAD_REQUEST, 4002, "유효하지 않은 사용자 상태입니다."),
  DUPLICATE_PHONE_NUMBER(HttpStatus.CONFLICT, 4003, "이미 사용 중인 휴대폰 번호입니다."),
  DUPLICATE_LOGIN_ID(HttpStatus.CONFLICT, 4004, "이미 사용 중인 로그인 ID입니다."),
  PASSWORD_CONFIRMATION_MISMATCH(HttpStatus.BAD_REQUEST, 4005, "새 비밀번호와 비밀번호 확인이 일치하지 않습니다."),

  // 4100: Customer Support
  NOT_FOUND_NOTICE(HttpStatus.NOT_FOUND, 4100, "공지사항을 찾을 수 없습니다."),

  // 4200: Payment
  INVALID_REFUND_REQUEST_STATUS(HttpStatus.CONFLICT, 4200, "환불 요청 상태가 올바르지 않습니다."),
  GMPAY_PAYMENT_REQUEST_FAILED(HttpStatus.BAD_GATEWAY, 4201, "GMPay 결제 요청에 실패했습니다."),
  NOT_FOUND_PAYMENT_PRODUCT(HttpStatus.NOT_FOUND, 4202, "결제 상품을 찾을 수 없습니다."),
  INVALID_PAYMENT_ORDER(HttpStatus.BAD_REQUEST, 4203, "결제 주문 정보가 올바르지 않습니다."),
  INVALID_GMPAY_FEEDBACK(HttpStatus.FORBIDDEN, 4204, "GMPay 결제 통지 정보가 올바르지 않습니다."),
  GMPAY_PAYMENT_INFO_REQUEST_FAILED(HttpStatus.BAD_GATEWAY, 4205, "GMPay 결제 정보 조회에 실패했습니다."),
  GMPAY_PAYMENT_VERIFICATION_FAILED(HttpStatus.BAD_REQUEST, 4206, "GMPay 결제 정보 검증에 실패했습니다."),
  NOT_FOUND_PAYMENT_ORDER(HttpStatus.NOT_FOUND, 4207, "결제 주문을 찾을 수 없습니다."),
  BILLING_KEY_ENCRYPTION_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, 4208, "빌링 키 암호화에 실패했습니다."),
  GMPAY_CARD_REGISTRATION_REQUEST_FAILED(HttpStatus.BAD_GATEWAY, 4209, "GMPay 카드 등록 요청에 실패했습니다."),
  NOT_FOUND_SUBSCRIPTION(HttpStatus.NOT_FOUND, 4210, "구독 정보를 찾을 수 없습니다."),
  INVALID_SUBSCRIPTION_STATUS(HttpStatus.CONFLICT, 4211, "구독 상태가 올바르지 않습니다."),
  GMPAY_RECURRING_PAYMENT_FAILED(HttpStatus.BAD_GATEWAY, 4212, "GMPay 등록결제에 실패했습니다."),
  INVALID_REFUNDABLE_PAYMENT(HttpStatus.CONFLICT, 4213, "환불 신청할 수 없는 결제입니다."),
  DUPLICATE_REFUND_REQUEST(HttpStatus.CONFLICT, 4214, "이미 환불 신청된 결제입니다."),
  GMPAY_PAYMENT_CANCEL_FAILED(HttpStatus.BAD_GATEWAY, 4215, "GMPay 결제 취소에 실패했습니다."),
  PRO_PLAN_REQUIRED(HttpStatus.FORBIDDEN, 4216, "PRO 요금제가 필요한 기능입니다."),

  // 5000: Region
  NOT_FOUND_REGION(HttpStatus.NOT_FOUND, 5000, "지역을 찾을 수 없습니다."),

  // 5100: Industry
  NOT_FOUND_INDUSTRY(HttpStatus.NOT_FOUND, 5100, "업종을 찾을 수 없습니다."),

  // 5200: Commercial Area
  NOT_FOUND_COMMERCIAL_AREA(HttpStatus.NOT_FOUND, 5200, "상권을 찾을 수 없습니다."),

  // 5300: Building
  NOT_FOUND_BUILDING(HttpStatus.NOT_FOUND, 5300, "건물을 찾을 수 없습니다."),

  // 6000: Store
  NOT_FOUND_STORE(HttpStatus.NOT_FOUND, 6000, "점포를 찾을 수 없습니다."),
  INVALID_STORE_STATUS(HttpStatus.BAD_REQUEST, 6001, "유효하지 않은 점포 상태입니다."),

  // 7000: Builder Store
  NOT_FOUND_BUILDER_STORE(HttpStatus.NOT_FOUND, 7000, "가상 점포를 찾을 수 없습니다."),
  NOT_OWNER_BUILDER_STORE(HttpStatus.FORBIDDEN, 7001, "가상 점포의 소유자가 아닙니다."),
  ALREADY_LIKED(HttpStatus.CONFLICT, 7002, "이미 좋아요한 점포입니다."),
  NOT_LIKED(HttpStatus.BAD_REQUEST, 7003, "좋아요하지 않은 점포입니다."),
  ALREADY_BOOKMARKED(HttpStatus.CONFLICT, 7004, "이미 북마크한 점포입니다."),
  NOT_BOOKMARKED(HttpStatus.BAD_REQUEST, 7005, "북마크하지 않은 점포입니다."),
  INVALID_BUILDER_STORE_STATUS(HttpStatus.BAD_REQUEST, 7006, "유효하지 않은 가상 점포 상태입니다."),
  INVALID_BUILDER_STORE_COMPARISON(HttpStatus.BAD_REQUEST, 7008, "비교할 가상 점포 정보가 올바르지 않습니다."),
  BOOKMARK_LIMIT_EXCEEDED(HttpStatus.FORBIDDEN, 7007, "FREE 요금제는 상가를 최대 3개까지 저장할 수 있습니다."),

  // 7100: Comment
  NOT_FOUND_COMMENT(HttpStatus.NOT_FOUND, 7100, "댓글을 찾을 수 없습니다."),
  NOT_OWNER_COMMENT(HttpStatus.FORBIDDEN, 7101, "댓글 작성자가 아닙니다."),
  INVALID_PARENT_COMMENT(HttpStatus.BAD_REQUEST, 7102, "유효하지 않은 부모 댓글입니다."),

  // 7200: Community
  NOT_FOUND_COMMUNITY_POST(HttpStatus.NOT_FOUND, 7200, "게시글을 찾을 수 없습니다."),
  NOT_OWNER_COMMUNITY_POST(HttpStatus.FORBIDDEN, 7201, "게시글 작성자가 아닙니다."),
  INVALID_COMMUNITY_TAG(HttpStatus.BAD_REQUEST, 7202, "유효하지 않은 커뮤니티 태그입니다."),
  INVALID_COMMUNITY_CONTENT(HttpStatus.BAD_REQUEST, 7203, "커뮤니티 입력값이 올바르지 않습니다."),
  INVALID_COMMUNITY_STATE(HttpStatus.CONFLICT, 7204, "커뮤니티 상태가 올바르지 않습니다."),

  // 7300: News
  NOT_FOUND_NEWS(HttpStatus.NOT_FOUND, 7300, "뉴스를 찾을 수 없습니다."),
  INVALID_NEWS_ITEM(HttpStatus.BAD_REQUEST, 7301, "뉴스 항목이 올바르지 않습니다."),
  NEWS_SOURCE_FAILED(HttpStatus.BAD_GATEWAY, 7302, "뉴스 소스를 가져올 수 없습니다."),
  NEWS_LEASE_LOST(HttpStatus.CONFLICT, 7303, "뉴스 작업의 실행 권한이 만료되었습니다."),
  NEWS_VIEWER_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, 7304, "뉴스 조회 집계 설정이 필요합니다."),

  // 8000: Score
  NOT_FOUND_SCORE(HttpStatus.NOT_FOUND, 8000, "점수 정보를 찾을 수 없습니다."),

  // 9000: Metrics
  NOT_FOUND_METRIC(HttpStatus.NOT_FOUND, 9000, "메트릭 데이터를 찾을 수 없습니다."),

  // 9100: Analysis
  ANALYSIS_FUNCTION_CALL_FAILED(
      HttpStatus.BAD_GATEWAY, 9100, "External analysis function call failed."),
  ANALYSIS_DATA_COLLECTION_FAILED(HttpStatus.BAD_GATEWAY, 9101, "분석에 필요한 공공데이터 수집에 실패했습니다."),

  // 9200: External Open API
  SEOUL_OPEN_API_REQUEST_FAILED(HttpStatus.BAD_GATEWAY, 9200, "서울시 OpenAPI 요청에 실패했습니다."),
  SEOUL_OPEN_API_INVALID_RESPONSE(HttpStatus.BAD_GATEWAY, 9201, "서울시 OpenAPI 응답 형식이 올바르지 않습니다."),
  SEOUL_ESTIMATED_SALES_QUARTER_NOT_FOUND(
      HttpStatus.BAD_GATEWAY, 9202, "서울시 추정매출 데이터의 최신 기준 분기를 찾을 수 없습니다."),

  // 9300: Small Business Store OpenAPI
  SMALL_BUSINESS_STORE_API_REQUEST_FAILED(
      HttpStatus.BAD_GATEWAY, 9300, "소상공인 상가정보 OpenAPI 요청에 실패했습니다."),
  SMALL_BUSINESS_STORE_API_INVALID_RESPONSE(
      HttpStatus.BAD_GATEWAY, 9301, "소상공인 상가정보 OpenAPI 응답 형식이 올바르지 않습니다."),
  COMMERCIAL_DATA_PROVIDER_FAILED(
      HttpStatus.INTERNAL_SERVER_ERROR, 9302, "공공데이터 Provider 실행에 실패했습니다."),

  // 9400: REB Small Retail Rent File
  REB_RENT_FILE_INVALID(HttpStatus.BAD_REQUEST, 9400, "한국부동산원 임대료 파일 형식이 올바르지 않습니다."),
  REB_RENT_FILE_IMPORT_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, 9401, "한국부동산원 임대료 파일 적재에 실패했습니다."),

  // 9500: KOSIS OpenAPI
  KOSIS_OPEN_API_REQUEST_FAILED(HttpStatus.BAD_GATEWAY, 9500, "KOSIS OpenAPI 요청에 실패했습니다."),
  KOSIS_OPEN_API_INVALID_RESPONSE(HttpStatus.BAD_GATEWAY, 9501, "KOSIS OpenAPI 응답 형식이 올바르지 않습니다."),

  // 9600: Weather Feed FastAPI
  WEATHER_FEED_API_REQUEST_FAILED(HttpStatus.BAD_GATEWAY, 9600, "상권 날씨 API 요청에 실패했습니다."),
  ;

  private final HttpStatus httpStatus;
  private final Integer code;
  private final String message;

  ErrorCode(HttpStatus httpStatus, Integer code, String message) {
    this.httpStatus = httpStatus;
    this.code = code;
    this.message = message;
  }
}
