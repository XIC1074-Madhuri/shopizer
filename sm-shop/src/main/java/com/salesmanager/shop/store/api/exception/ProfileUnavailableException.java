package com.salesmanager.shop.store.api.exception;

/**
 * US-004 / FR-US-004-001 (US-004-ac-1): the profile read failed completely.
 * Mapped by {@link RestErrorHandler} to a sanitized 503 response.
 */
public class ProfileUnavailableException extends ServiceRuntimeException {

  private static final long serialVersionUID = 1L;

  public static final String ERROR_CODE = "503";
  public static final String PUBLIC_MESSAGE = "We are unable to load your profile details right now";

  public ProfileUnavailableException(Throwable cause) {
    super(ERROR_CODE, PUBLIC_MESSAGE, cause);
  }
}
