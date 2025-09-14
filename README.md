# Feature Flags & Experiments Microservice

## Generating RSA Keys:

```bash
# Ensure OpenSSL is installed
sudo apt-get update && sudo apt-get install -y openssl

# 1) Private key (PKCS#8), 2048-bit
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out private.pem

# 2) Public key in SubjectPublicKeyInfo format
openssl pkey -in private.pem -pubout -out public.pem

# (Optional) Inspect:
openssl pkey -in public.pem -pubin -text -noout
```

## Generate Development RSA JWT

```bash
./gradlew -q testClasses tokenGen
# Export to environment variable
export JWT=$(./gradlew -q tokenGen)
```

When using the JWT to make authenticated requests:

```bash
# Unauthenticated endpoint
curl http://localhost:8080/actuator/health

# Authenticated endpoint
curl -H "Authorization: Bearer $JWT" http://localhost:8080/flags/your-flag
```