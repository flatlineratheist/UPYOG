package org.egov.access.domain.service;

import org.egov.access.domain.model.ActionContainer;
import org.egov.access.domain.model.authorize.AuthorizationRequest;
import org.egov.access.domain.model.authorize.Role;
import org.egov.access.persistence.repository.ActionRepository;
import org.egov.access.persistence.repository.BaseRepository;
import org.egov.access.persistence.repository.MdmsRepository;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ActionServiceTenantAuthorizationTest {
    @Test
    void batchRequiresAuthorizationForEveryTenant() {
        MdmsRepository mdms = mock(MdmsRepository.class);
        ActionContainer actions = new ActionContainer();
        actions.getUris().add("/example/_update");
        when(mdms.fetchRoleActionData("pg")).thenReturn(Map.of("OPERATOR", actions));
        ActionService service = new ActionService(mock(BaseRepository.class), mock(ActionRepository.class), mdms);
        AuthorizationRequest request = new AuthorizationRequest();
        request.setUri("/example/_update");
        request.setRoles(Set.of(new Role(null, "Operator", "OPERATOR", "pg.a")));
        request.setTenantIds(Set.of("pg.a"));
        assertTrue(service.isAuthorized(request));
        request.setTenantIds(Set.of("pg.a", "pg.b"));
        assertFalse(service.isAuthorized(request));
        request.setRoles(Set.of(new Role(null, "Operator", "OPERATOR", "pg")));
        assertTrue(service.isAuthorized(request));
        request.setTenantIds(Set.of());
        assertFalse(service.isAuthorized(request));
    }
}
