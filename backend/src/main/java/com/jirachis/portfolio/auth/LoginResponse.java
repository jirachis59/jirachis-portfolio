package com.jirachis.portfolio.auth;

import java.util.UUID;

public record LoginResponse(UUID id, String email, String displayName, String role) {
}
