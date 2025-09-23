// package com.chat.talk.provider;

// import java.util.Date;
// import java.util.HashMap;
// import java.util.Map;
// import java.util.function.Function;

// import org.springframework.stereotype.Component;

// import com.chat.talk.model.User;

// import io.jsonwebtoken.Claims;
// import io.jsonwebtoken.Jwts;

// @Component
// public class JwtUtil {

//     private String secret = "mySecretKey";
//     private int jwtExpiration = 86400; // 24 hours

//     public String extractUsername(String token) {
//         return extractClaim(token, Claims::getSubject);
//     }

//     public Date extractExpiration(String token) {
//         return extractClaim(token, Claims::getExpiration);
//     }

//     public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
//         final Claims claims = extractAllClaims(token);
//         return claimsResolver.apply(claims);
//     }

//     private Claims extractAllClaims(String token) {
//         return Jwts.parser().setSigningKey(secret).build().parseClaimsJws(token).getBody();
//     }

//     private Boolean isTokenExpired(String token) {
//         return extractExpiration(token).before(new Date());
//     // }

//     public String generateToken(User userDetails) {
//         Map<String, Object> claims = new HashMap<>();
//         return createToken(claims, userDetails.getUsername());
//     }

//     private String createToken(Map<String, Object> claims, String subject) {
//         return Jwts.builder()
//                 .setClaims(claims)
//                 .setSubject(subject)
//                 .setIssuedAt(new Date(System.currentTimeMillis()))
//                 .setExpiration(new Date(System.currentTimeMillis() + jwtExpiration * 1000))
//                 .signWith(SignatureAlgorithm.HS512, secret)
//                 .compact();
//     }

//     public Boolean validateToken(String token, User user) {
//         final String username = extractUsername(token);
//         return (username.equals(user.getUsername()) && !isTokenExpired(token));
//     }
// }