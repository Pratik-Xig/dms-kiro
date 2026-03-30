package com.dms.backend.dto;

/**
 * Typed result returned by {@code AuthService.refresh(...)}.
 *
 * <p>Replaces the fragile {@code "accessToken|rawRefreshToken"} pipe-delimited
 * string that was previously used as an internal return contract between
 * {@code AuthServiceImpl} and {@code AuthController}.
 *
 * <p>The {@code rawRefreshToken} is used by {@code AuthController} to set the
 * new HttpOnly cookie. It is never serialized to the client.
 */
public record RefreshResult(String accessToken, String rawRefreshToken) {}
