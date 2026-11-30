package org.egov.user.domain.service;

import org.egov.common.contract.request.RequestInfo;
import org.egov.user.domain.model.User;
import org.egov.user.domain.model.enums.UserType;
import org.egov.user.security.oauth2.custom.authproviders.CustomAuthenticationProvider;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class InactiveUserAuthenticationTest {
    @Test
    void inactiveUserCannotAuthenticate() {
        UserService users = mock(UserService.class);
        User user = mock(User.class);
        when(user.getActive()).thenReturn(false);
        when(users.getUniqueUser(eq("citizen"), eq("pg"), eq(UserType.CITIZEN), any(RequestInfo.class)))
                .thenReturn(user);
        CustomAuthenticationProvider provider = new CustomAuthenticationProvider(users);
        UsernamePasswordAuthenticationToken request = new UsernamePasswordAuthenticationToken("citizen", "example");
        request.setDetails(Map.of("tenantId", "pg", "userType", "CITIZEN"));
        assertThrows(BadCredentialsException.class, () -> provider.authenticate(request));
        verify(users, never()).validateOtp(any());
    }
}
