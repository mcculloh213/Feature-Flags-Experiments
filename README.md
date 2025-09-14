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