#!/bin/bash

# Generate RSA key pair for JWT signing
openssl genrsa -out src/main/resources/privateKey.pem 2048
openssl rsa -in src/main/resources/privateKey.pem -pubout -out src/main/resources/publicKey.pem

echo "JWT keys generated successfully!"
echo "Private key: src/main/resources/privateKey.pem"
echo "Public key: src/main/resources/publicKey.pem"

