package com.smart.tutor.frontend.controller;

import com.smart.tutor.frontend.assembler.AdminOverviewAssembler;
import com.smart.tutor.frontend.common.ApiResponse;
import com.smart.tutor.frontend.dto.admin.SystemOverviewDTO;
import com.smart.tutor.frontend.responses.FrontendResponseFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminFrontendControllerTest {

    @Mock
    private AdminOverviewAssembler adminOverviewAssembler;

    private final FrontendResponseFactory responseFactory = new FrontendResponseFactory();

    @Test
    void overviewReturns200WithTheAssembledSystemOverview() {
        AdminFrontendController controller = new AdminFrontendController(adminOverviewAssembler, responseFactory);
        SystemOverviewDTO overview = new SystemOverviewDTO(10L, 20L, 5L, 40L, 3L);
        when(adminOverviewAssembler.assemble()).thenReturn(overview);

        ResponseEntity<ApiResponse<SystemOverviewDTO>> response = controller.overview();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().data()).isEqualTo(overview);
        assertThat(response.getBody().success()).isTrue();
    }
}
