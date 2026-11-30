# Red Comunitaria de Intercambio y Préstamo de Material Educativo
Proyecto de Programación Orientada a Objetos (Java + Swing). ODS 4 y ODS 12.

## Ejecutar
    cd src && javac *.java && java Main
(Requiere JDK 11 o superior. Los datos se guardan en la carpeta `datos/` donde ejecutes el programa.)

## POO
- Encapsulamiento: atributos privados con getters/setters.
- Herencia: `Recurso` (abstracta) -> `Libro`, `Calculadora`, `Apunte`.
- Polimorfismo: `getTipo()`, `getDetalle()`, `getExtra()` se sobrescriben en cada subclase.

## Persistencia
CSV: usuarios.csv, recursos.csv, prestamos.csv (contraseñas con SHA-256).
