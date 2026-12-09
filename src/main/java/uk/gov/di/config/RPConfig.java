package uk.gov.di.config;

import uk.gov.di.utils.PrivateKeyReader;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public record RPConfig(
        String clientPrivateKey,
        String identitySigningKeyUrl,
        String accountManagementUrl,
        String clientId,
        String clientType,
        String idTokenSigningAlgorithm,
        String serviceName,
        String opBaseUrl,
        String tokenClientSecret,
        String inheritedIdentityJwtSigningKey,
        String alternativeBaseUrl,
        String tokenAuthPrivateKey) {

    private static final String kid = UUID.randomUUID().toString();
    private static final String tokenAuthKid = UUID.randomUUID().toString();

    public String authCallbackUrl() {
        return Configuration.getStubUrl() + "/oidc/authorization-code/callback";
    }

    public String postLogoutRedirectUrl() {
        return Configuration.getStubUrl() + "/signed-out";
    }

    public Map<String, Serializable> jwksConfiguration() {
        var config = new HashMap<String, Serializable>();
        config.put("client_id", clientId());
        config.put("public_key", new PrivateKeyReader(clientPrivateKey()).getPublicKey());
        config.put("public_key_id", kid);

        // Optional separate key for private_key_jwt token requests
        if (tokenAuthPrivateKey() != null && !tokenAuthPrivateKey().isBlank()) {
            config.put(
                    "token_auth_public_key",
                    new PrivateKeyReader(tokenAuthPrivateKey()).getPublicKey());
            config.put("token_auth_public_key_id", tokenAuthKid);
        }
        return config;
    }
}
