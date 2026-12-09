package uk.gov.di.handlers;

import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import io.javalin.http.Context;

import java.io.Serializable;
import java.security.interfaces.RSAPublicKey;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class JwkHandler {
    private final JWKSet jwkSet;

    public JwkHandler(Map<String, Serializable> jwksConfig) {
        List<JWK> keys = new ArrayList<>();
        try {
            keys.add(toJwk(jwksConfig.get("public_key"), jwksConfig.get("public_key_id")));
            if (jwksConfig.containsKey("token_auth_public_key")) {
                keys.add(
                        toJwk(
                                jwksConfig.get("token_auth_public_key"),
                                jwksConfig.get("token_auth_public_key_id")));
            }
            this.jwkSet = new JWKSet(keys);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

    private static JWK toJwk(Serializable publicKey, Serializable keyId) throws ParseException {
        RSAKey key =
                new RSAKey.Builder((RSAPublicKey) publicKey)
                        .keyID(keyId.toString())
                        .keyUse(KeyUse.SIGNATURE)
                        .build();
        return JWK.parse(key.toString());
    }

    public void handle(Context ctx) {
        ctx.contentType("application/json");
        ctx.header("Cache-Control", "max-age=86400");
        ctx.json(jwkSet.toJSONObject(true));
    }
}
