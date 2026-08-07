package com.apro.backend.security.websocket;

import com.apro.backend.security.jwt.JwtService;
import com.apro.backend.security.service.UserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class JwtChannelInterceptor implements ChannelInterceptor {

    private final JwtService jwtService;
    private final UserDetailsServiceImpl userDetailsService;

    private static final String SESSION_TOKEN_KEY = "_jwt_token";

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {

        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor == null) {
            return message;
        }

        StompCommand command = accessor.getCommand();

        if (StompCommand.CONNECT.equals(command)) {
            List<String> authorization = accessor.getNativeHeader("Authorization");

            if (authorization != null && !authorization.isEmpty()) {
                String bearer = authorization.get(0);

                if (bearer.startsWith("Bearer ")) {
                    String token = bearer.substring(7);

                    try {
                        String username = jwtService.extractUsername(token);
                        UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                        if (jwtService.isTokenValid(token, userDetails)) {
                            UsernamePasswordAuthenticationToken authentication =
                                    new UsernamePasswordAuthenticationToken(
                                            userDetails,
                                            null,
                                            userDetails.getAuthorities()
                                    );
                            accessor.setUser(authentication);

                            Map<String, Object> sessionAttributes = accessor.getSessionAttributes();
                            if (sessionAttributes != null) {
                                sessionAttributes.put(SESSION_TOKEN_KEY, token);
                            }
                        }
                    } catch (Exception ignored) {
                        // Invalid token 
                    }
                }
            }

        } else if (StompCommand.SEND.equals(command) || StompCommand.SUBSCRIBE.equals(command)) {

            Principal currentUser = accessor.getUser();

            if (!(currentUser instanceof UsernamePasswordAuthenticationToken)) {
                Map<String, Object> sessionAttributes = accessor.getSessionAttributes();

                if (sessionAttributes != null) {
                    String token = (String) sessionAttributes.get(SESSION_TOKEN_KEY);

                    if (token != null) {
                        try {
                            String username = jwtService.extractUsername(token);
                            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                            if (jwtService.isTokenValid(token, userDetails)) {
                                UsernamePasswordAuthenticationToken authentication =
                                        new UsernamePasswordAuthenticationToken(
                                                userDetails,
                                                null,
                                                userDetails.getAuthorities()
                                        );
                                accessor.setUser(authentication);
                            }
                        } catch (Exception ignored) {
                            // Could not re-authenticate 
                        }
                    }
                }
            }
        }

        return message;
    }
}
