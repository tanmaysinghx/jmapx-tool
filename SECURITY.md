# Security Policy

## Security Model of JMapX

JMapX processes target application binaries (`.class`, `.jar`, `.war` files) which are treated as **untrusted input**. The application incorporates:
- Safe archive stream parsing protecting against Zip Slip path traversal.
- Hardened resource bounds (file count, max uncompressed size, compression ratio ceilings) protecting against Zip Bombs.
- Zero execution of target application code.

## Reporting a Vulnerability

If you discover a security vulnerability within JMapX itself, please report it confidentially to the maintainers at `security@jmapx.io`. Please do not report security vulnerabilities through public GitHub issues.
