package com.example.authservice.config;
import org.junit.jupiter.api.Test;
import java.util.Base64;
import static org.junit.jupiter.api.Assertions.*;
class PasswordAndJwtTest {
 @Test void passwordsAreHashed(){var encoder=new PasswordConfig().passwordEncoder();var encoded=encoder.encode("unit-test-password");assertNotEquals("unit-test-password",encoded);assertTrue(encoder.matches("unit-test-password",encoded));assertFalse(encoder.matches("wrong",encoded));}
 @Test void rejectsShortSigningKey(){assertThrows(IllegalStateException.class,()->new JwtConfig().jwtSecretKey(Base64.getEncoder().encodeToString(new byte[16])));}
 @Test void accepts32ByteSigningKey(){assertEquals(32,new JwtConfig().jwtSecretKey(Base64.getEncoder().encodeToString(new byte[32])).getEncoded().length);}
}
