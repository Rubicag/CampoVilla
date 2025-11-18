package com.campovilla.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;
import java.util.Map;

/**
 * ✅ YA EJECUTADO - Arregló la columna contrasena para BCrypt
 * La anotación @Component está comentada para que no se ejecute nuevamente
 */
//@Component  // ← COMENTADO - Ya ejecutado exitosamente
public class FixPasswordColumn implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("\n========================================");
        System.out.println("🔧 INICIANDO ARREGLO DE COLUMNA PASSWORD");
        System.out.println("========================================\n");

        try {
            // 1. Verificar tamaño actual de la columna
            System.out.println("📊 1. Verificando tamaño actual de la columna...");
            List<Map<String, Object>> columnInfo = jdbcTemplate.queryForList(
                "SHOW COLUMNS FROM usuario LIKE 'contrasena'"
            );
            
            if (!columnInfo.isEmpty()) {
                String currentType = (String) columnInfo.get(0).get("Type");
                System.out.println("   Tipo actual: " + currentType);
            }

            // 2. Ampliar la columna a VARCHAR(100)
            System.out.println("\n🔨 2. Ampliando columna a VARCHAR(100)...");
            jdbcTemplate.execute("ALTER TABLE usuario MODIFY COLUMN contrasena VARCHAR(100)");
            System.out.println("   ✅ Columna ampliada exitosamente");

            // 3. Generar hash BCrypt correcto
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            String hashBCrypt = encoder.encode("1234");
            System.out.println("\n🔐 3. Hash BCrypt generado (longitud: " + hashBCrypt.length() + ")");
            System.out.println("   Hash completo: " + hashBCrypt);

            // 4. Actualizar contraseñas
            System.out.println("\n💾 4. Actualizando contraseñas de usuarios...");
            
            String[] emails = {"juan@example.com", "maria@example.com", "pedro@example.com"};
            for (String email : emails) {
                int updated = jdbcTemplate.update(
                    "UPDATE usuario SET contrasena = ? WHERE correo = ?",
                    hashBCrypt, email
                );
                if (updated > 0) {
                    System.out.println("   ✅ " + email + " actualizado");
                } else {
                    System.out.println("   ⚠️ " + email + " no encontrado");
                }
            }

            // 5. Verificar resultados
            System.out.println("\n✨ 5. Verificando resultados finales...");
            List<Map<String, Object>> usuarios = jdbcTemplate.queryForList(
                "SELECT correo, LENGTH(contrasena) as longitud FROM usuario"
            );

            for (Map<String, Object> usuario : usuarios) {
                String correo = (String) usuario.get("correo");
                Object longitudObj = usuario.get("longitud");
                int longitud = longitudObj != null ? ((Number) longitudObj).intValue() : 0;
                String status = longitud == 60 ? "✅" : "❌";
                System.out.println("   " + status + " " + correo + " - Longitud: " + longitud);
            }

            System.out.println("\n========================================");
            System.out.println("🎉 ARREGLO COMPLETADO EXITOSAMENTE");
            System.out.println("========================================");
            System.out.println("\n⚠️ IMPORTANTE: Comenta o elimina @Component de FixPasswordColumn.java");
            System.out.println("   para que no se ejecute nuevamente en el próximo inicio.\n");

        } catch (Exception e) {
            System.err.println("\n❌ ERROR durante el arreglo:");
            e.printStackTrace();
            throw e;
        }
    }
}
