package com.example.gymmembership.multitenancy;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class TenantRoutingFilter extends OncePerRequestFilter {

    private final TenantRegistry tenantRegistry;

    public TenantRoutingFilter(TenantRegistry tenantRegistry) {
        this.tenantRegistry = tenantRegistry;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        try {
            String tenantKey = request.getHeader("X-Tenant");
            if (tenantKey != null && !tenantKey.isBlank()) {
                TenantInfo tenant = tenantRegistry.findByKey(tenantKey)
                        .orElseThrow(() -> new UnknownTenantException(tenantKey));
                if (!tenant.active()) {
                    throw new TenantNotReadyException(tenantKey);
                }
                TenantContext.setTenant(tenant);
            }

            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}
