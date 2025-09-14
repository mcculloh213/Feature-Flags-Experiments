package dev;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

public class TokenGen {
  static byte[] pemToDer(String pem) {
    String b64 = pem.replaceAll("-----BEGIN (.*)-----", "")
                    .replaceAll("-----END (.*)-----", "")
                    .replaceAll("\\s", "");
    return Base64.getDecoder().decode(b64);
  }

  static RSAPrivateKey loadPrivate(String path) throws Exception {
    String pem = Files.readString(Path.of(path));
    PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(pemToDer(pem));
    return (RSAPrivateKey) KeyFactory.getInstance("RSA").generatePrivate(spec);
  }

  public static void main(String[] args) throws Exception {
    String privPath = args.length > 0 ? args[0] : "private.pem";
    String scope = args.length > 1
        ? String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length))
        : "flags:read flags:write";

    RSAPrivateKey priv = loadPrivate(privPath);

    JWSSigner signer = new RSASSASigner(priv);
    Instant now = Instant.now();

    JWTClaimsSet claims = new JWTClaimsSet.Builder()
        .issuer("self")
        .issueTime(Date.from(now))
        .expirationTime(Date.from(now.plusSeconds(3600)))
        .subject("u-123")
        .claim("scope", scope) // becomes SCOPE_flags:read etc.
        .build();

    JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.RS256)
        .keyID("dev")
        .type(JOSEObjectType.JWT)
        .build();

    SignedJWT jwt = new SignedJWT(header, claims);
    jwt.sign(signer);
    System.out.println(jwt.serialize());
  }
}
