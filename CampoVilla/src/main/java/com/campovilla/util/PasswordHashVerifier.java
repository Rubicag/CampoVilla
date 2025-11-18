package com.campovilla.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordHashVerifier {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // Hash que deberías tener en la BD para "1234"
        String hashEnBD = "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";
        
        // Contraseña que el usuario ingresa
        String passwordIngresada = "1234";
        
        System.out.println("=== VERIFICADOR DE CONTRASEÑAS BCRYPT ===");
        System.out.println();
        System.out.println("Hash en BD: " + hashEnBD);
        System.out.println("Contraseña ingresada: " + passwordIngresada);
        System.out.println();
        
        boolean matches = encoder.matches(passwordIngresada, hashEnBD);
        
        System.out.println("¿Coinciden? " + (matches ? "✅ SÍ" : "❌ NO"));
        System.out.println();
        
        if (matches) {
            System.out.println("✅ La autenticación DEBERÍA funcionar");
        } else {
            System.out.println("❌ La autenticación FALLARÁ");
            System.out.println();
            System.out.println("Generando nuevo hash para '1234':");
            String nuevoHash = encoder.encode("1234");
            System.out.println(nuevoHash);
            System.out.println();
            System.out.println("Ejecuta este SQL:");
            System.out.println("UPDATE usuario SET contrasena = '" + nuevoHash + "' WHERE correo = 'juan@example.com';");
        }
    }
}
