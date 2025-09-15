# Feature Flags & Experiments Microservice

## Datbase Migration & Seeding

Migration is handled automatically by Flyway. Database is seeded on startup under profiles `dev` and `docker`.

To check that the data was properly seeded when using Docker, run:

```bash
docker exec -it ffk-db-1 psql -U user_springboot -d ffk -c "select flag_key, enabled, default_variant from flags;"
```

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

## cURL Testing Endpoints

```bash
# Create
curl -X POST http://localhost:8080/flags \
  -H "Authorization: Bearer $JWT" -H "Content-Type: application/json" \
  -d '{
    "key":"prod-feature-a",
    "enabled": true,
    "defaultVariant": "off",
    "salt":"v1",
    "variants":[{"name":"on","weight":50},{"name":"off","weight":50}],
    "rules":[{"id":"r1","when":{"allOf":[
      {"attr":"user.country","op":"in","value":["US","CA"]},
      {"attr":"attributes.tier","op":"equals","value":"beta"}
    ]},"rollout":{"percent":25},"variantWeights":[{"name":"on","weight":100}]}],
    "tags":["demo","seed"]
  }'

# Get
curl -H "Authorization: Bearer $JWT" http://localhost:8080/flags/prod-feature-a

# Patch (toggle enabled)
curl -X PATCH http://localhost:8080/flags/prod-feature-a \
  -H "Authorization: Bearer $JWT" -H "Content-Type: application/json" \
  -d '{"enabled": false}'
```