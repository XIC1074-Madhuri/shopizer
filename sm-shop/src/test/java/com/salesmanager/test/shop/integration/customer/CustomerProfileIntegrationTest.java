package com.salesmanager.test.shop.integration.customer;

import static org.hamcrest.core.Is.is;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;
import static org.springframework.http.HttpStatus.OK;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.junit4.SpringRunner;

import com.salesmanager.core.business.constants.Constants;
import com.salesmanager.core.model.customer.CustomerGender;
import com.salesmanager.shop.application.ShopApplication;
import com.salesmanager.shop.model.customer.PersistableCustomer;
import com.salesmanager.shop.model.customer.address.Address;
import com.salesmanager.shop.store.security.AuthenticationRequest;
import com.salesmanager.shop.store.security.AuthenticationResponse;
import com.salesmanager.test.shop.common.ServicesTestSupport;

/**
 * US-001: read-only customer Profile endpoint (GET /api/v1/auth/customer/profile).
 *
 * Implementation choices (spec leaves these open; no production code was changed):
 * - Shopizer is a REST backend with no server-rendered pages, so the "Profile page URL" is the
 *   existing authenticated endpoint above and "denied access" means the existing /auth/** chain
 *   rejecting the request (not a login redirect).
 * - GAP (FR-007 / US-001-AC3): the repository contains no OTP verification flow, so no OTP test exists.
 */
@SpringBootTest(classes = ShopApplication.class, webEnvironment = WebEnvironment.RANDOM_PORT)
@RunWith(SpringRunner.class)
public class CustomerProfileIntegrationTest extends ServicesTestSupport {

    private static final String PROFILE = "/api/v1/auth/customer/profile";

    private void register(String email, String password) {
        final PersistableCustomer c = new PersistableCustomer();
        c.setEmailAddress(email);
        c.setPassword(password);
        c.setGender(CustomerGender.M.name());
        c.setLanguage("en");
        final Address billing = new Address();
        billing.setFirstName("profile");
        billing.setLastName("tester");
        billing.setCountry("BE");
        c.setBilling(billing);
        c.setStoreCode(Constants.DEFAULT_STORE);
        final ResponseEntity<PersistableCustomer> r = testRestTemplate.postForEntity("/api/v1/customer/register",
                new HttpEntity<>(c, getHeader()), PersistableCustomer.class);
        assertThat(r.getStatusCode(), is(OK));
    }

    private ResponseEntity<AuthenticationResponse> login(String email, String password) {
        return testRestTemplate.postForEntity("/api/v1/customer/login",
                new HttpEntity<>(new AuthenticationRequest(email, password)), AuthenticationResponse.class);
    }

    private HttpHeaders bearer(String token) {
        final HttpHeaders h = new HttpHeaders();
        h.add("Authorization", "Bearer " + token);
        return h;
    }

    /** US-001-AC1: unauthenticated visitor is denied and no profile data is returned. */
    @Test
    public void us001Ac1_unauthenticatedAccessIsDenied() {
        final ResponseEntity<String> r = testRestTemplate.getForEntity(PROFILE, String.class);
        assertTrue(r.getStatusCode().is4xxClientError());
        assertFalse(String.valueOf(r.getBody()).contains("@"));
    }

    /** US-001-AC1: invalid/expired-style token is denied and no profile data is returned. */
    @Test
    public void us001Ac1_invalidTokenIsDenied() {
        final ResponseEntity<String> r = testRestTemplate.exchange(PROFILE, HttpMethod.GET,
                new HttpEntity<>(bearer("not-a-valid-or-expired-token")), String.class);
        assertFalse(r.getStatusCode().is2xxSuccessful());
        assertFalse(String.valueOf(r.getBody()).contains("@"));
    }

    /** US-001-AC2: authenticated customer loads own profile; endpoint is read-only. */
    @Test
    public void us001Ac2_authenticatedCustomerLoadsReadOnlyProfile() {
        final String email = "profile-ac2@test.com";
        register(email, "clear123");
        final ResponseEntity<AuthenticationResponse> auth = login(email, "clear123");
        assertThat(auth.getStatusCode(), is(OK));
        final String token = auth.getBody().getToken();
        assertNotNull(token);

        final ResponseEntity<String> profile = testRestTemplate.exchange(PROFILE, HttpMethod.GET,
                new HttpEntity<>(bearer(token)), String.class);
        assertThat(profile.getStatusCode(), is(OK));
        assertTrue(profile.getBody().contains(email));

        // read-only: no write verbs are mapped on the profile path
        final ResponseEntity<String> post = testRestTemplate.exchange(PROFILE, HttpMethod.POST,
                new HttpEntity<>("{}", bearer(token)), String.class);
        final ResponseEntity<String> put = testRestTemplate.exchange(PROFILE, HttpMethod.PUT,
                new HttpEntity<>("{}", bearer(token)), String.class);
        assertFalse(post.getStatusCode().is2xxSuccessful());
        assertFalse(put.getStatusCode().is2xxSuccessful());

        // existing login still works after viewing the profile (AC2: workflows not interrupted)
        assertThat(login(email, "clear123").getStatusCode(), is(OK));
    }

    /** US-001-AC3: registration, login (incl. bad credentials) and account deletion behave as before. */
    @Test
    public void us001Ac3_existingFlowsUnchanged() {
        final String email = "profile-ac3@test.com";
        register(email, "clear123");

        final ResponseEntity<AuthenticationResponse> bad = login(email, "wrong-password");
        assertFalse(bad.getStatusCode().is2xxSuccessful());

        final ResponseEntity<AuthenticationResponse> ok = login(email, "clear123");
        assertThat(ok.getStatusCode(), is(OK));
        final String token = ok.getBody().getToken();

        final ResponseEntity<String> del = testRestTemplate.exchange("/api/v1/auth/customer/", HttpMethod.DELETE,
                new HttpEntity<>(bearer(token)), String.class);
        assertTrue(del.getStatusCode().is2xxSuccessful());

        assertFalse(login(email, "clear123").getStatusCode().is2xxSuccessful());
    }
}
