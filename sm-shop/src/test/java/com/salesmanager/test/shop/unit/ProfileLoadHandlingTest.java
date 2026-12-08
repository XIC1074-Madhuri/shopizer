package com.salesmanager.test.shop.unit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.security.Principal;

import javax.servlet.http.HttpServletRequest;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import com.salesmanager.shop.model.customer.ReadableCustomer;
import com.salesmanager.shop.store.api.exception.ErrorEntity;
import com.salesmanager.shop.store.api.exception.ProfileUnavailableException;
import com.salesmanager.shop.store.api.exception.ResourceNotFoundException;
import com.salesmanager.shop.store.api.exception.RestErrorHandler;
import com.salesmanager.shop.store.api.v1.customer.CustomerApi;
import com.salesmanager.shop.store.controller.customer.facade.CustomerFacade;

/**
 * US-004: graceful handling of missing, partial, or failed profile data.
 * Covers FR-US-004-001..004 / US-004-ac-1..4 at the REST layer (this repo has no UI).
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class ProfileLoadHandlingTest {

  @Mock
  private CustomerFacade customerFacade;

  @InjectMocks
  private CustomerApi api;

  private HttpServletRequest request;

  @Before
  public void setUp() {
    Principal principal = mock(Principal.class);
    when(principal.getName()).thenReturn("user");
    request = mock(HttpServletRequest.class);
    when(request.getUserPrincipal()).thenReturn(principal);
  }

  /** [US-004-AC1] complete failure -> 503, sanitized message, no profile data. */
  @Test
  public void ac1_completeFailureYieldsSanitizedServiceUnavailable() {
    RuntimeException internal = new IllegalStateException("jdbc:mysql://internal-host:3306 secret");
    when(customerFacade.getCustomerByNick(any(), any(), any())).thenThrow(internal);

    try {
      api.getAuthUser(null, null, request);
      throw new AssertionError("expected ProfileUnavailableException");
    } catch (ProfileUnavailableException e) {
      assertSame(internal, e.getCause());
      ErrorEntity body = new RestErrorHandler().handleProfileUnavailable(e);
      assertEquals("503", body.getErrorCode());
      assertEquals(ProfileUnavailableException.PUBLIC_MESSAGE, body.getMessage());
      assertFalse(body.getMessage().contains("internal-host"));
      assertFalse(body.getMessage().contains("jdbc"));
    }
  }

  /** [US-004-AC1] a missing customer keeps its existing 404 semantics. */
  @Test(expected = ResourceNotFoundException.class)
  public void ac1_notFoundIsNotMaskedAsOutage() {
    when(customerFacade.getCustomerByNick(any(), any(), any()))
        .thenThrow(new ResourceNotFoundException("missing"));
    api.getAuthUser(null, null, request);
  }

  /** [US-004-AC2] successful load with missing core fields returns the response, no error. */
  @Test
  public void ac2_missingFieldsAreReturnedAsNullWithoutError() {
    ReadableCustomer partial = new ReadableCustomer();
    partial.setEmailAddress("a@b.com"); // first name etc. left absent
    when(customerFacade.getCustomerByNick(any(), any(), any())).thenReturn(partial);

    ReadableCustomer result = api.getAuthUser(null, null, request);
    assertEquals("a@b.com", result.getEmailAddress());
    assertNull(result.getFirstName());
  }

  /** [US-004-AC3] a partial subset is returned as-is; no global error is raised. */
  @Test
  public void ac3_partialSubsetReturnedWithoutGlobalError() {
    ReadableCustomer partial = new ReadableCustomer();
    partial.setFirstName("Jane");
    when(customerFacade.getCustomerByNick(any(), any(), any())).thenReturn(partial);

    ReadableCustomer result = api.getAuthUser(null, null, request);
    assertEquals("Jane", result.getFirstName());
    assertNull(result.getEmailAddress());
  }

  /** [US-004-AC4] after a failure, a retry succeeds and carries no error state. */
  @Test
  public void ac4_retryAfterFailureReturnsCurrentData() {
    ReadableCustomer ok = new ReadableCustomer();
    ok.setFirstName("Jane");
    when(customerFacade.getCustomerByNick(any(), any(), any()))
        .thenThrow(new IllegalStateException("down"))
        .thenReturn(ok);

    try {
      api.getAuthUser(null, null, request);
      throw new AssertionError("expected failure on first call");
    } catch (ProfileUnavailableException expected) {
      // first attempt fails
    }
    ReadableCustomer result = api.getAuthUser(null, null, request);
    assertSame(ok, result);
    assertTrue("Jane".equals(result.getFirstName()));
  }
}
