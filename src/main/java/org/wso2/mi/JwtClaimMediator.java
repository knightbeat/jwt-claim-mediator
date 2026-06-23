package org.wso2.mi;

import org.apache.synapse.MessageContext;
import org.apache.synapse.core.axis2.Axis2MessageContext;
import org.apache.synapse.mediators.AbstractMediator;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

public class JwtClaimMediator extends AbstractMediator {

    private static final Log log = LogFactory.getLog(JwtClaimMediator.class);
    
    private String claimName = "iss";
    private String outputProperty = "jwt.claim";

    public JwtClaimMediator() {}

    @Override
    public boolean mediate(MessageContext mc) {
        try {
            // 1. Properly fetch the Authorization header from the Axis2 Transport Headers Map
            org.apache.axis2.context.MessageContext axis2Mc = ((Axis2MessageContext) mc).getAxis2MessageContext();
            Map<String, String> headers = (Map<String, String>) axis2Mc.getProperty(org.apache.axis2.context.MessageContext.TRANSPORT_HEADERS);
            
            String authHeader = null;
            if (headers != null) {
                authHeader = headers.get("Authorization");
            }

            if (log.isDebugEnabled()) {
                log.debug("Authorization header: " + authHeader);
            }

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                log.warn("Authorization header missing or not a Bearer token");
                return true;
            }

            // 2. Extract JWT token
            String jwt = authHeader.substring(7);
            
            if (log.isDebugEnabled()) {
                log.debug("JWT token: " + jwt);
            }

            String[] parts = jwt.split("\\.");

            if (parts.length < 2) {
                log.warn("Invalid JWT token format");
                return true;
            }

            // 3. Decode payload
            byte[] decoded = Base64.getUrlDecoder().decode(parts[1]);
            String payload = new String(decoded, StandardCharsets.UTF_8);

            if (log.isDebugEnabled()) {
                log.debug("JWT payload: " + payload);
            }

            // 4. Extract claim and set Synapse property
            String value = extractClaim(payload, claimName);

            if (value != null) {
                mc.setProperty(outputProperty, value);
                log.info("Successfully extracted claim [" + claimName + "] = " + value);
            } else {
                log.warn("Claim [" + claimName + "] not found in JWT payload.");
            }

        } catch (Exception e) {
            // Corrected the class name in the error log
            log.error("Error executing JwtClaimMediator", e);
        }

        return true;
    }

    // Simple string-based extraction (no JSON libs)
    private String extractClaim(String json, String key) {
        String pattern = "\"" + key + "\":";

        int start = json.indexOf(pattern);
        if (start == -1) return null;

        int valueStart = start + pattern.length();

        // Skip spaces
        while (valueStart < json.length() &&
               (json.charAt(valueStart) == ' ' || json.charAt(valueStart) == '\"')) {
            valueStart++;
        }

        int valueEnd = valueStart;
        boolean quoted = (valueStart > 0) && (json.charAt(valueStart - 1) == '\"');

        if (quoted) {
            valueEnd = json.indexOf("\"", valueStart);
        } else {
            while (valueEnd < json.length()
                    && json.charAt(valueEnd) != ','
                    && json.charAt(valueEnd) != '}') {
                valueEnd++;
            }
        }

        if (valueEnd == -1 || valueEnd > json.length()) return null;

        return json.substring(valueStart, valueEnd).replace("\"", "").trim();
    }

    // ===== Setters/Getters for Synapse XML properties =====

    public void setClaimName(String claimName) {
        this.claimName = claimName;
    }

    public String getClaimName() {
        return claimName;
    }

    public void setOutputProperty(String outputProperty) {
        this.outputProperty = outputProperty;
    }

    public String getOutputProperty() {
        return outputProperty;
    }
}